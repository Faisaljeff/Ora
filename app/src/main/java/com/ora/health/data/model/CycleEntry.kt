package com.ora.health.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "cycle_entries")
data class CycleEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "start_date")
    val startDate: LocalDate,

    @ColumnInfo(name = "end_date")
    val endDate: LocalDate? = null,

    /** Why the prediction was off — stored when user corrects a prediction */
    @ColumnInfo(name = "correction_reason")
    val correctionReason: String? = null,

    /** When true, this cycle is ignored by the prediction engine (sick / travel / stress month). */
    @ColumnInfo(name = "excluded_from_predictions")
    val excludedFromPredictions: Boolean = false,

    /** Optional reason the user gave for excluding (Illness, Travel, Stress, Other). */
    @ColumnInfo(name = "exclusion_reason")
    val exclusionReason: String? = null,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
