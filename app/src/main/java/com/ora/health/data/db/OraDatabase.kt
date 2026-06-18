package com.ora.health.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ora.health.data.model.CycleEntry
import com.ora.health.data.model.DailyLog
import com.ora.health.data.model.Medication

@Database(
    entities = [CycleEntry::class, DailyLog::class, Medication::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class OraDatabase : RoomDatabase() {
    abstract fun cycleDao(): CycleDao
    abstract fun logDao(): LogDao
    abstract fun medicationDao(): MedicationDao
}
