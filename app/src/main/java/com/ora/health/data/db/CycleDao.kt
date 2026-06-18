package com.ora.health.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ora.health.data.model.CycleEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface CycleDao {

    @Query("SELECT * FROM cycle_entries ORDER BY start_date DESC")
    fun observeAll(): Flow<List<CycleEntry>>

    @Query("SELECT * FROM cycle_entries ORDER BY start_date DESC LIMIT :limit")
    fun observeRecent(limit: Int = 12): Flow<List<CycleEntry>>

    @Query("SELECT * FROM cycle_entries WHERE start_date = :date LIMIT 1")
    suspend fun getByStartDate(date: LocalDate): CycleEntry?

    @Query("SELECT * FROM cycle_entries WHERE end_date IS NULL ORDER BY start_date DESC LIMIT 1")
    suspend fun getOngoingPeriod(): CycleEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: CycleEntry): Long

    @Update
    suspend fun update(entry: CycleEntry)

    @Query("UPDATE cycle_entries SET end_date = :endDate WHERE id = :id")
    suspend fun setEndDate(id: Long, endDate: LocalDate)

    @Query("UPDATE cycle_entries SET correction_reason = :reason WHERE id = :id")
    suspend fun setCorrectionReason(id: Long, reason: String)

    @Query("UPDATE cycle_entries SET excluded_from_predictions = :excluded, exclusion_reason = :reason WHERE id = :id")
    suspend fun setExcluded(id: Long, excluded: Boolean, reason: String?)

    @Query("DELETE FROM cycle_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM cycle_entries")
    suspend fun deleteAll()
}
