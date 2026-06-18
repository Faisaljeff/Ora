package com.ora.health.data.sync

import com.ora.health.data.model.CycleEntry
import com.ora.health.data.model.CervicalMucus
import com.ora.health.data.model.DailyLog
import com.ora.health.data.model.FlowIntensity
import com.ora.health.data.model.LhTestResult
import com.ora.health.data.repository.CycleRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

sealed class SyncResult {
    object Success : SyncResult()
    object NoAccount : SyncResult()
    data class Error(val message: String) : SyncResult()
}

@Singleton
class SyncRepository @Inject constructor(
    private val supabase: SupabaseClient,
    private val cycleRepository: CycleRepository,
    private val encryptionManager: OraEncryptionManager
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    // ── Upload ──────────────────────────────────────────────────────────────────

    /**
     * Encrypt all local health data and upload to Supabase.
     *
     * What happens:
     *   1. Serialize cycles + logs to JSON
     *   2. Encrypt with AES-256-GCM (key in Android Keystore — never leaves device)
     *   3. Upload ciphertext + IV only → server cannot read it
     *
     * What the server stores: an opaque encrypted blob + timestamp. Nothing else.
     */
    suspend fun pushToCloud(): SyncResult {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return SyncResult.NoAccount

        return runCatching {
            val cycles = cycleRepository.cycleHistory.first()
            val logs = cycleRepository.recentLogs.first()

            // Encrypt + upload cycles
            uploadEncrypted(userId, SyncDataType.CYCLES, serializeCycles(cycles))
            // Encrypt + upload logs
            uploadEncrypted(userId, SyncDataType.LOGS, serializeLogs(logs))

            SyncResult.Success
        }.getOrElse { SyncResult.Error(it.message ?: "Upload failed") }
    }

    // ── Download ────────────────────────────────────────────────────────────────

    /**
     * Download encrypted blobs from Supabase, decrypt on-device, and upsert into Room.
     * If the server is breached during transit: attacker gets ciphertext, useless without key.
     */
    suspend fun pullFromCloud(): SyncResult {
        supabase.auth.currentUserOrNull()?.id ?: return SyncResult.NoAccount

        return runCatching {
            val cyclesRow = fetchEncrypted(SyncDataType.CYCLES)
            val logsRow = fetchEncrypted(SyncDataType.LOGS)

            if (cyclesRow != null) {
                val plaintext = encryptionManager.decrypt(cyclesRow.encrypted_data, cyclesRow.iv)
                val cycles = json.decodeFromString<List<CycleEntryDto>>(plaintext)
                cycles.forEach { dto ->
                    cycleRepository.upsertCycleEntry(dto.toEntity())
                }
            }

            if (logsRow != null) {
                val plaintext = encryptionManager.decrypt(logsRow.encrypted_data, logsRow.iv)
                val logs = json.decodeFromString<List<DailyLogDto>>(plaintext)
                logs.forEach { dto ->
                    cycleRepository.upsertLog(dto.toEntity())
                }
            }

            SyncResult.Success
        }.getOrElse { SyncResult.Error(it.message ?: "Download failed") }
    }

    /**
     * Delete the user's encrypted blobs from the server. RLS guarantees a user can
     * only delete their own rows. Local Room data is untouched.
     */
    suspend fun deleteCloudData(): SyncResult {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return SyncResult.NoAccount
        return runCatching {
            supabase.from("health_data").delete { filter { eq("user_id", userId) } }
            SyncResult.Success
        }.getOrElse { SyncResult.Error(it.message ?: "Delete failed") }
    }

    // ── Private helpers ─────────────────────────────────────────────────────────

    private suspend fun uploadEncrypted(userId: String, type: SyncDataType, plaintext: String) {
        val encrypted = encryptionManager.encrypt(plaintext)
        val row = HealthDataRow(
            user_id = userId,
            data_type = type.key,
            encrypted_data = encrypted.ciphertext,
            iv = encrypted.iv
        )
        // Upsert: insert on first push, replace on subsequent pushes
        supabase.from("health_data").upsert(row, onConflict = "user_id,data_type")
    }

    private suspend fun fetchEncrypted(type: SyncDataType): HealthDataRow? =
        supabase.from("health_data")
            .select(Columns.ALL) { filter { eq("data_type", type.key) } }
            .decodeSingleOrNull<HealthDataRow>()

    // ── Serialization helpers ───────────────────────────────────────────────────

    private fun serializeCycles(cycles: List<CycleEntry>): String =
        json.encodeToString(cycles.map { it.toDto() })

    private fun serializeLogs(logs: List<DailyLog>): String =
        json.encodeToString(logs.map { it.toDto() })
}

// ── Extension: Room entity → DTO ─────────────────────────────────────────────

fun CycleEntry.toDto() = CycleEntryDto(
    id = id,
    startDate = startDate.toString(),
    endDate = endDate?.toString(),
    correctionReason = correctionReason,
    excludedFromPredictions = excludedFromPredictions,
    exclusionReason = exclusionReason,
    notes = notes,
    createdAt = createdAt
)

fun DailyLog.toDto() = DailyLogDto(
    id = id,
    date = date.toString(),
    flow = flow.name,
    symptoms = symptoms,
    symptomSeverities = symptomSeverities,
    moods = moods,
    energyLevel = energyLevel,
    bbt = bbt,
    weightKg = weightKg,
    sleepHours = sleepHours,
    cervicalMucus = cervicalMucus?.name,
    lhTest = lhTest.name,
    intimacyLogged = intimacyLogged,
    painLevel = painLevel,
    productCount = productCount,
    passedClots = passedClots,
    clotSize = clotSize,
    flooding = flooding,
    ironTaken = ironTaken,
    ferritin = ferritin,
    painLocations = painLocations,
    painTriggers = painTriggers,
    treatments = treatments,
    hotFlashCount = hotFlashCount,
    nightSweats = nightSweats,
    restDay = restDay,
    notes = notes,
    updatedAt = updatedAt
)

// ── Extension: DTO → Room entity ─────────────────────────────────────────────

fun CycleEntryDto.toEntity() = CycleEntry(
    id = id,
    startDate = LocalDate.parse(startDate),
    endDate = endDate?.let { LocalDate.parse(it) },
    correctionReason = correctionReason,
    excludedFromPredictions = excludedFromPredictions,
    exclusionReason = exclusionReason,
    notes = notes,
    createdAt = createdAt
)

fun DailyLogDto.toEntity() = DailyLog(
    id = id,
    date = LocalDate.parse(date),
    flow = runCatching { FlowIntensity.valueOf(flow) }.getOrDefault(FlowIntensity.NONE),
    symptoms = symptoms,
    symptomSeverities = symptomSeverities,
    moods = moods,
    energyLevel = energyLevel,
    bbt = bbt,
    weightKg = weightKg,
    sleepHours = sleepHours,
    cervicalMucus = cervicalMucus?.let { runCatching { CervicalMucus.valueOf(it) }.getOrNull() },
    lhTest = runCatching { LhTestResult.valueOf(lhTest) }.getOrDefault(LhTestResult.NOT_TESTED),
    intimacyLogged = intimacyLogged,
    painLevel = painLevel,
    productCount = productCount,
    passedClots = passedClots,
    clotSize = clotSize,
    flooding = flooding,
    ironTaken = ironTaken,
    ferritin = ferritin,
    painLocations = painLocations,
    painTriggers = painTriggers,
    treatments = treatments,
    hotFlashCount = hotFlashCount,
    nightSweats = nightSweats,
    restDay = restDay,
    notes = notes,
    updatedAt = updatedAt
)
