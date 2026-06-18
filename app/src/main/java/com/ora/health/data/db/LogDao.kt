package com.ora.health.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ora.health.data.model.DailyLog
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface LogDao {

    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    fun observeForDate(date: LocalDate): Flow<DailyLog?>

    @Query("SELECT * FROM daily_logs ORDER BY date DESC LIMIT :limit")
    fun observeRecent(limit: Int = 90): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE date BETWEEN :from AND :to ORDER BY date ASC")
    fun observeRange(from: LocalDate, to: LocalDate): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE date = :date LIMIT 1")
    suspend fun getForDate(date: LocalDate): DailyLog?

    /** Upsert: insert or replace if same date already exists */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: DailyLog): Long

    @Update
    suspend fun update(log: DailyLog)

    @Query("DELETE FROM daily_logs WHERE date = :date")
    suspend fun deleteForDate(date: LocalDate)

    @Query("DELETE FROM daily_logs")
    suspend fun deleteAll()
}
