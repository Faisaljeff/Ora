package com.ora.health.data.repository

import com.ora.health.data.db.CycleDao
import com.ora.health.data.db.LogDao
import com.ora.health.data.model.CycleEntry
import com.ora.health.data.model.DailyLog
import com.ora.health.data.model.FlowIntensity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CycleRepository @Inject constructor(
    private val cycleDao: CycleDao,
    private val logDao: LogDao
) {
    val cycleHistory: Flow<List<CycleEntry>> = cycleDao.observeRecent(limit = 24)

    val recentLogs: Flow<List<DailyLog>> = logDao.observeRecent(limit = 90)

    fun observeTodayLog(): Flow<DailyLog?> = logDao.observeForDate(LocalDate.now())

    fun observeLogsInRange(from: LocalDate, to: LocalDate): Flow<List<DailyLog>> =
        logDao.observeRange(from, to)

    // ── Period logging ────────────────────────────────────────────────────────

    suspend fun startPeriod(date: LocalDate = LocalDate.now()): Long {
        // Close any open period first
        cycleDao.getOngoingPeriod()?.let { open ->
            cycleDao.setEndDate(open.id, date.minusDays(1))
        }
        // Also log flow on this day
        upsertFlowForDate(date, FlowIntensity.MEDIUM)
        return cycleDao.insert(CycleEntry(startDate = date))
    }

    suspend fun endPeriod(date: LocalDate = LocalDate.now()) {
        cycleDao.getOngoingPeriod()?.let { cycleDao.setEndDate(it.id, date) }
    }

    suspend fun correctPrediction(
        actualStartDate: LocalDate,
        reason: String?
    ): Long {
        val id = startPeriod(actualStartDate)
        if (reason != null) cycleDao.setCorrectionReason(id, reason)
        return id
    }

    // ── Daily log ─────────────────────────────────────────────────────────────

    suspend fun upsertCycleEntry(entry: CycleEntry): Long = cycleDao.insert(entry)

    suspend fun setCycleExcluded(id: Long, excluded: Boolean, reason: String?) =
        cycleDao.setExcluded(id, excluded, reason)

    /** Bulk-insert imported cycles, skipping any whose start date already exists. Returns count added. */
    suspend fun importCycles(entries: List<CycleEntry>): Int {
        var added = 0
        entries.forEach { entry ->
            if (cycleDao.getByStartDate(entry.startDate) == null) {
                cycleDao.insert(entry.copy(id = 0))
                added++
            }
        }
        return added
    }

    suspend fun upsertLog(log: DailyLog): Long = logDao.upsert(log)

    suspend fun logForDate(date: LocalDate): DailyLog? = logDao.getForDate(date)

    suspend fun upsertFlowForDate(date: LocalDate, flow: FlowIntensity) {
        val existing = logDao.getForDate(date)
        val updated = existing?.copy(flow = flow, updatedAt = System.currentTimeMillis())
            ?: DailyLog(date = date, flow = flow)
        logDao.upsert(updated)
    }

    suspend fun setIntimacyForDate(date: LocalDate, logged: Boolean) {
        val existing = logDao.getForDate(date) ?: DailyLog(date = date)
        logDao.upsert(existing.copy(intimacyLogged = logged, updatedAt = System.currentTimeMillis()))
    }

    suspend fun addSymptomForDate(date: LocalDate, symptom: String) {
        val existing = logDao.getForDate(date) ?: DailyLog(date = date)
        val current = existing.symptomSet().toMutableSet()
        current.add(symptom)
        logDao.upsert(existing.copy(symptoms = current.joinToString(","), updatedAt = System.currentTimeMillis()))
    }

    // ── Data management ───────────────────────────────────────────────────────

    suspend fun deleteAllData() {
        cycleDao.deleteAll()
        logDao.deleteAll()
    }
}
