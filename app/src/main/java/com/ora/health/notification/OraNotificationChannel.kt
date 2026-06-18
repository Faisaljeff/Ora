package com.ora.health.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

const val CHANNEL_ID_REMINDERS = "ora_period_reminders"
const val CHANNEL_ID_PILL = "ora_pill_reminders"
const val CHANNEL_ID_OVULATION = "ora_ovulation_reminders"
const val CHANNEL_ID_WATER = "ora_water_reminders"
const val CHANNEL_ID_DOCTOR = "ora_doctor_reminders"
const val CHANNEL_ID_MEDS = "ora_medication_reminders"

fun createNotificationChannels(context: Context) {
    val manager = context.getSystemService(NotificationManager::class.java)

    fun channel(id: String, name: String, desc: String) =
        NotificationChannel(id, name, NotificationManager.IMPORTANCE_DEFAULT).apply { description = desc }

    manager.createNotificationChannel(
        channel(CHANNEL_ID_REMINDERS, "Period reminders",
            "Notifies you a couple of days before your predicted period."))
    manager.createNotificationChannel(
        channel(CHANNEL_ID_PILL, "Pill reminders", "A daily reminder to take your birth control pill."))
    manager.createNotificationChannel(
        channel(CHANNEL_ID_OVULATION, "Ovulation reminders", "A heads-up around your fertile window."))
    manager.createNotificationChannel(
        channel(CHANNEL_ID_WATER, "Hydration reminders", "Gentle nudges to drink water."))
    manager.createNotificationChannel(
        channel(CHANNEL_ID_DOCTOR, "Appointment reminders", "Reminders for appointments you set."))
    manager.createNotificationChannel(
        channel(CHANNEL_ID_MEDS, "Medication reminders", "Daily reminders for your medications and supplements."))
}
