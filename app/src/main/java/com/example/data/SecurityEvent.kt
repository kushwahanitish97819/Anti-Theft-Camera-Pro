package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

enum class SecurityEventType(val label: String) {
  FAILED_ATTEMPT("Failed Unlock"),
  UNLOCK_SUCCEEDED("Unlock Succeeded"),
  ADMIN_ENABLED("Protection Armed"),
  ADMIN_DISABLED("Protection Paused"),
  MANUAL_CAPTURE("Camera Snapshot"),
}

class SecurityConverters {
  @TypeConverter
  fun fromEventType(type: SecurityEventType): String = type.name

  @TypeConverter
  fun toEventType(value: String): SecurityEventType =
    runCatching { SecurityEventType.valueOf(value) }.getOrDefault(SecurityEventType.FAILED_ATTEMPT)
}

@Entity(tableName = "security_events")
data class SecurityEvent(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val type: SecurityEventType,
  val timestampMillis: Long = System.currentTimeMillis(),
  val detail: String,
  val consecutiveCount: Int = 0,
  val photoPath: String? = null,
)
