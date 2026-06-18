package com.ora.health.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ora.health.data.model.Medication
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {

    @Query("SELECT * FROM medications ORDER BY created_at ASC")
    fun observeAll(): Flow<List<Medication>>

    @Query("SELECT * FROM medications")
    suspend fun getAll(): List<Medication>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(medication: Medication): Long

    @Delete
    suspend fun delete(medication: Medication)

    @Query("DELETE FROM medications WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM medications")
    suspend fun deleteAll()
}
