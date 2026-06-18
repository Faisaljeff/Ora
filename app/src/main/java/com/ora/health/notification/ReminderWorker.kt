package com.ora.health.notification

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ora.health.MainActivity
import com.ora.health.R

/**
 * Fires period and pill reminders. Honours the user's "discreet" preference: when on,
 * notification text is neutral ("Ora: a quick check-in") so nothing sensitive shows on a
 * lock screen read by a partner, parent, or coworker — a recurring ask in app reviews.
 */
class ReminderWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val daysUntil = inputData.getInt(KEY_DAYS_UNTIL, 2)
        val discreet = inputData.getBoolean(KEY_DISCREET, false)
        val type = inputData.getString(KEY_TYPE) ?: TYPE_PERIOD

        // Guard: check permission at fire time (user may have revoked it)
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return Result.success()

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val label = inputData.getString(KEY_LABEL) ?: ""
        val notifIdOverride = inputData.getInt(KEY_NOTIF_ID, -1)

        val (channel, title, body, notifId) = when (type) {
            TYPE_PILL -> NotificationSpec(
                channel = CHANNEL_ID_PILL,
                title = if (discreet) "Ora" else "💊 Pill reminder",
                body = if (discreet) "A quick daily check-in." else "Time to take your pill.",
                notifId = NOTIFICATION_ID_PILL
            )
            TYPE_OVULATION -> NotificationSpec(
                channel = CHANNEL_ID_OVULATION,
                title = if (discreet) "Ora" else "🌼 Fertile window",
                body = if (discreet) "A quick check-in — open Ora when you have a moment."
                else "Your fertile window is starting around now.",
                notifId = NOTIFICATION_ID_OVULATION
            )
            TYPE_WATER -> NotificationSpec(
                channel = CHANNEL_ID_WATER,
                title = if (discreet) "Ora" else "💧 Hydration",
                body = if (discreet) "A quick check-in." else "Time for a glass of water.",
                notifId = NOTIFICATION_ID_WATER
            )
            TYPE_DOCTOR -> NotificationSpec(
                channel = CHANNEL_ID_DOCTOR,
                title = if (discreet) "Ora" else "🩺 Appointment",
                body = if (discreet) "You have something scheduled — open Ora."
                else if (label.isNotBlank()) "Reminder: $label" else "You have an appointment coming up.",
                notifId = NOTIFICATION_ID_DOCTOR
            )
            TYPE_MED -> NotificationSpec(
                channel = CHANNEL_ID_MEDS,
                title = if (discreet) "Ora" else "💊 ${label.ifBlank { "Medication" }}",
                body = if (discreet) "A quick daily check-in."
                else "Time for your ${label.ifBlank { "medication" }}.",
                notifId = if (notifIdOverride >= 0) notifIdOverride else NOTIFICATION_ID_MED
            )
            else -> NotificationSpec(
                channel = CHANNEL_ID_REMINDERS,
                title = if (discreet) "Ora" else "Period soon",
                body = when {
                    discreet -> "A quick check-in — open Ora when you have a moment. 💛"
                    daysUntil <= 0 -> "Your period may be starting around now — take care of yourself."
                    daysUntil == 1 -> "Your period is predicted to start tomorrow."
                    else -> "Your period is predicted to start in $daysUntil days."
                },
                notifId = NOTIFICATION_ID_PERIOD
            )
        }

        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
        return Result.success()
    }

    private data class NotificationSpec(
        val channel: String,
        val title: String,
        val body: String,
        val notifId: Int
    )

    companion object {
        const val KEY_DAYS_UNTIL = "days_until"
        const val KEY_DISCREET = "discreet"
        const val KEY_TYPE = "type"
        const val KEY_LABEL = "label"
        const val KEY_NOTIF_ID = "notif_id"
        const val TYPE_PERIOD = "period"
        const val TYPE_PILL = "pill"
        const val TYPE_OVULATION = "ovulation"
        const val TYPE_WATER = "water"
        const val TYPE_DOCTOR = "doctor"
        const val TYPE_MED = "med"
        private const val NOTIFICATION_ID_PERIOD = 1001
        private const val NOTIFICATION_ID_PILL = 1002
        private const val NOTIFICATION_ID_OVULATION = 1003
        private const val NOTIFICATION_ID_WATER = 1004
        private const val NOTIFICATION_ID_DOCTOR = 1005
        private const val NOTIFICATION_ID_MED = 2000   // med ids offset above this
    }
}
