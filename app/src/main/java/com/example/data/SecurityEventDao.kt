package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SecurityEventDao {
  @Query("SELECT * FROM security_events ORDER BY timestampMillis DESC")
  fun observeAllEvents(): Flow<List<SecurityEvent>>

  @Query("SELECT * FROM security_events WHERE photoPath IS NOT NULL ORDER BY timestampMillis DESC")
  fun observeCaptures(): Flow<List<SecurityEvent>>

  @Query("SELECT photoPath FROM security_events WHERE photoPath IS NOT NULL")
  suspend fun getAllPhotoPaths(): List<String>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEvent(event: SecurityEvent): Long

  @Query("DELETE FROM security_events WHERE id = :id")
  suspend fun deleteEventById(id: Long)

  @Query("DELETE FROM security_events")
  suspend fun clearAllEvents()
}
