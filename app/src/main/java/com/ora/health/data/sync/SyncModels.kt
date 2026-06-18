package com.ora.health.data.sync

import kotlinx.serialization.Serializable

/**
 * These DTOs are what gets serialized → encrypted → uploaded to Supabase.
 * The server NEVER sees these in plaintext — only an AES-256-GCM ciphertext blob.
 */

@Serializable
data class SyncPayload(
    val cycles: List<CycleEntryDto>,
    val logs: List<DailyLogDto>,
    val exportedAt: Long,          // epoch millis
    val appVersion: String
)

@Serializable
data class CycleEntryDto(
    val id: Long,
    val startDate: String,         // ISO-8601 "yyyy-MM-dd"
    val endDate: String?,
    val correctionReason: String?,
    val excludedFromPredictions: Boolean = false,
    val exclusionReason: String? = null,
    val notes: String?,
    val createdAt: Long
)

@Serializable
data class DailyLogDto(
    val id: Long,
    val date: String,
    val flow: String,
    val symptoms: String,
    val symptomSeverities: String = "",
    val moods: String,
    val energyLevel: Int?,
    val bbt: Float?,
    val weightKg: Float?,
    val sleepHours: Float?,
    val cervicalMucus: String?,
    val lhTest: String,
    val intimacyLogged: Boolean,
    val painLevel: Int?,
    val productCount: Int?,
    val passedClots: Boolean,
    val clotSize: String = "",
    val flooding: Boolean,
    val ironTaken: Boolean,
    val ferritin: Float?,
    val painLocations: String,
    val painTriggers: String,
    val treatments: String,
    val hotFlashCount: Int?,
    val nightSweats: Boolean,
    val restDay: Boolean,
    val notes: String?,
    val updatedAt: Long
)

/** Row stored in Supabase — contains only encrypted blobs, never plaintext health data. */
@Serializable
data class HealthDataRow(
    val user_id: String,
    val data_type: String,          // "cycles" | "logs"
    val encrypted_data: String,     // base64 AES-256-GCM ciphertext
    val iv: String                  // base64 GCM initialization vector
)

enum class SyncDataType(val key: String) {
    CYCLES("cycles"),
    LOGS("logs")
}
