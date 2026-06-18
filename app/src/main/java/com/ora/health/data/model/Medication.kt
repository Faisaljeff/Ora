package com.ora.health.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MedicationType(val label: String, val emoji: String) {
    BIRTH_CONTROL("Birth control", "💊"),
    HORMONAL("Hormonal med", "🧬"),
    PAINKILLER("Pain relief", "🩹"),
    SUPPLEMENT("Supplement", "🌿"),
    IRON("Iron", "🧲"),
    OTHER("Other", "💊")
}

/**
 * A medication or supplement the user wants to be reminded about. Kept deliberately simple:
 * a daily reminder at [timeOfDay] ("HH:mm"). Lives only on the device like everything else.
 */
@Entity(tableName = "medications")
data class Medication(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "type")
    val type: MedicationType = MedicationType.SUPPLEMENT,

    /** "HH:mm" 24h time for the daily reminder. */
    @ColumnInfo(name = "time_of_day")
    val timeOfDay: String = "09:00",

    @ColumnInfo(name = "reminder_enabled")
    val reminderEnabled: Boolean = true,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
