package com.ora.health.notification

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ora.health.domain.model.PredictionResult
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

private const val WORK_TAG = "period_reminder"
private const val PILL_WORK_NAME = "pill_reminder"
private const val OVULATION_WORK = "ovulation_reminder"
private const val WATER_WORK = "water_reminder"
private const val DOCTOR_WORK = "doctor_reminder"
private const val MED_WORK_PREFIX = "med_reminder_"
private const val REMIND_DAYS_BEFORE = 2   // fire 2 days before predicted start
private const val REMIND_HOUR = 9          // 09:00

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val workManager = WorkManager.getInstance(context)

    /**
     * Cancels any existing reminder and schedules a new one based on the latest prediction.
     * No-ops if reminders are disabled, prediction is insufficient, or the predicted date
     * is in the past. [discreet] controls whether the notification text reveals it's about a period.
     */
    fun reschedule(prediction: PredictionResult, enabled: Boolean, discreet: Boolean = false) {
        workManager.cancelAllWorkByTag(WORK_TAG)
        if (!enabled) return

        val available = prediction as? PredictionResult.Available ?: return
        val fireDate = available.predictedStart.minusDays(REMIND_DAYS_BEFORE.toLong())
        val daysUntilPeriod = (available.predictedStart.toEpochDay() - LocalDate.now().toEpochDay()).toInt()

        val fireDateTime = LocalDateTime.of(fireDate, LocalTime.of(REMIND_HOUR, 0))
        val fireMillis = fireDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val delayMillis = fireMillis - System.currentTimeMillis()

        if (delayMillis <= 0) return   // already past — don't fire retroactively

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(
                Data.Builder()
                    .putInt(ReminderWorker.KEY_DAYS_UNTIL, daysUntilPeriod)
                    .putBoolean(ReminderWorker.KEY_DISCREET, discreet)
                    .putString(ReminderWorker.KEY_TYPE, ReminderWorker.TYPE_PERIOD)
                    .build()
            )
            .addTag(WORK_TAG)
            .build()

        workManager.enqueueUniqueWork(WORK_TAG, ExistingWorkPolicy.REPLACE, request)
    }

    /**
     * Schedules (or cancels) a daily birth-control pill reminder at [time] ("HH:mm").
     * Repeats every 24h starting at the next occurrence of that time.
     */
    fun schedulePillReminder(enabled: Boolean, time: String, discreet: Boolean = false) {
        if (!enabled) {
            workManager.cancelUniqueWork(PILL_WORK_NAME)
            return
        }
        val parts = time.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 21
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

        val now = LocalDateTime.now()
        var fire = LocalDateTime.of(now.toLocalDate(), LocalTime.of(hour, minute))
        if (!fire.isAfter(now)) fire = fire.plusDays(1)
        val initialDelay = fire.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() -
                System.currentTimeMillis()

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setInputData(
                Data.Builder()
                    .putBoolean(ReminderWorker.KEY_DISCREET, discreet)
                    .putString(ReminderWorker.KEY_TYPE, ReminderWorker.TYPE_PILL)
                    .build()
            )
            .build()

        workManager.enqueueUniquePeriodicWork(
            PILL_WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request
        )
    }

    /** One-time reminder on the day the fertile window opens (≈ ovulation − 5d). */
    fun scheduleOvulationReminder(prediction: PredictionResult, enabled: Boolean, discreet: Boolean = false) {
        workManager.cancelUniqueWork(OVULATION_WORK)
        if (!enabled) return
        val available = prediction as? PredictionResult.Available ?: return
        val windowStart = available.predictedStart.minusDays(14 + 5)   // ovulation − 5
        val fire = LocalDateTime.of(windowStart, LocalTime.of(REMIND_HOUR, 0))
        val delay = fire.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() - System.currentTimeMillis()
        if (delay <= 0) return
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(
                Data.Builder()
                    .putString(ReminderWorker.KEY_TYPE, ReminderWorker.TYPE_OVULATION)
                    .putBoolean(ReminderWorker.KEY_DISCREET, discreet)
                    .build()
            )
            .build()
        workManager.enqueueUniqueWork(OVULATION_WORK, ExistingWorkPolicy.REPLACE, request)
    }

    /** Periodic hydration nudge roughly every 3 hours while enabled. */
    fun scheduleWaterReminder(enabled: Boolean, discreet: Boolean = false) {
        if (!enabled) { workManager.cancelUniqueWork(WATER_WORK); return }
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(3, TimeUnit.HOURS)
            .setInputData(
                Data.Builder()
                    .putString(ReminderWorker.KEY_TYPE, ReminderWorker.TYPE_WATER)
                    .putBoolean(ReminderWorker.KEY_DISCREET, discreet)
                    .build()
            )
            .build()
        workManager.enqueueUniquePeriodicWork(WATER_WORK, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    /** One-time reminder fired the morning before a saved appointment (or at the time if same day). */
    fun scheduleDoctorReminder(epochMillis: Long, label: String, discreet: Boolean = false) {
        workManager.cancelUniqueWork(DOCTOR_WORK)
        if (epochMillis <= 0L) return
        // Fire 24h before the appointment, or immediately-ish if that's already past but the appt isn't.
        var delay = epochMillis - 24 * 60 * 60 * 1000 - System.currentTimeMillis()
        if (delay <= 0) delay = epochMillis - System.currentTimeMillis()
        if (delay <= 0) return
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(
                Data.Builder()
                    .putString(ReminderWorker.KEY_TYPE, ReminderWorker.TYPE_DOCTOR)
                    .putString(ReminderWorker.KEY_LABEL, label)
                    .putBoolean(ReminderWorker.KEY_DISCREET, discreet)
                    .build()
            )
            .build()
        workManager.enqueueUniqueWork(DOCTOR_WORK, ExistingWorkPolicy.REPLACE, request)
    }

    /** Daily reminder for one medication at [time] ("HH:mm"). Unique per medication id. */
    fun scheduleMedicationReminder(
        medId: Long, name: String, time: String, enabled: Boolean, discreet: Boolean = false
    ) {
        val workName = MED_WORK_PREFIX + medId
        if (!enabled) { workManager.cancelUniqueWork(workName); return }
        val parts = time.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 9
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        val now = LocalDateTime.now()
        var fire = LocalDateTime.of(now.toLocalDate(), LocalTime.of(hour, minute))
        if (!fire.isAfter(now)) fire = fire.plusDays(1)
        val initialDelay = fire.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() -
                System.currentTimeMillis()
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setInputData(
                Data.Builder()
                    .putString(ReminderWorker.KEY_TYPE, ReminderWorker.TYPE_MED)
                    .putString(ReminderWorker.KEY_LABEL, name)
                    .putInt(ReminderWorker.KEY_NOTIF_ID, (2000 + medId).toInt())
                    .putBoolean(ReminderWorker.KEY_DISCREET, discreet)
                    .build()
            )
            .build()
        workManager.enqueueUniquePeriodicWork(workName, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    fun cancelMedicationReminder(medId: Long) {
        workManager.cancelUniqueWork(MED_WORK_PREFIX + medId)
    }
}
