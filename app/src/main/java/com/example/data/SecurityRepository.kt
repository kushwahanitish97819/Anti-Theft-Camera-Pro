package com.example.data

import android.content.Context
import com.example.OfflineSecurityLog
import com.example.PrivatePhotoStore
import com.example.util.TimeFormatters
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SecurityRepository(
  private val context: Context,
  private val dao: SecurityEventDao,
  val preferences: SecurityPreferences,
) {
  val allEvents: Flow<List<SecurityEvent>> = dao.observeAllEvents()
  val captures: Flow<List<SecurityEvent>> = dao.observeCaptures()

  suspend fun recordEvent(event: SecurityEvent): Long = dao.insertEvent(event)

  suspend fun deleteEvent(event: SecurityEvent) {
    withContext(Dispatchers.IO) {
      event.photoPath?.let { path -> PrivatePhotoStore.deletePhoto(File(path)) }
      dao.deleteEventById(event.id)
    }
  }

  suspend fun clearAllHistory() {
    withContext(Dispatchers.IO) {
      dao.getAllPhotoPaths().forEach { path -> PrivatePhotoStore.deletePhoto(File(path)) }
      PrivatePhotoStore.getPhotos(context).forEach { file -> PrivatePhotoStore.deletePhoto(file) }
      dao.clearAllEvents()
      OfflineSecurityLog.clearHistory(context)
      preferences.resetConsecutiveFailures()
    }
  }

  fun getCapturesDirectory(): File = PrivatePhotoStore.getPhotosDir(context)

  fun createPhotoFile(): File = PrivatePhotoStore.createAttemptPhotoFile(context)

  fun getOfflineLogHistory(): String = OfflineSecurityLog.getHistory(context)

  fun formatExportText(events: List<SecurityEvent>): String {
    if (events.isEmpty()) {
      val offline = OfflineSecurityLog.getHistory(context)
      return if (offline.isNotBlank()) {
        "Anti Theft Camera Pro — Offline Security Log\n$offline"
      } else {
        "Anti Theft Camera Pro — Security Log\nNo events recorded."
      }
    }
    val sb = StringBuilder()
    sb.appendLine("Anti Theft Camera Pro — Security Log Export")
    sb.appendLine("Exported: ${TimeFormatters.formatExact(System.currentTimeMillis())}")
    sb.appendLine("Total Events: ${events.size}")
    sb.appendLine("----------------------------------------")
    events.forEach { event ->
      val stamp = TimeFormatters.formatExact(event.timestampMillis)
      sb.appendLine("[$stamp] ${event.type.label}: ${event.detail}")
    }
    return sb.toString()
  }

  companion object {
    @Volatile private var instance: SecurityRepository? = null

    fun getInstance(context: Context): SecurityRepository =
      instance
        ?: synchronized(this) {
          instance
            ?: run {
              val appCtx = context.applicationContext
              SecurityRepository(
                context = appCtx,
                dao = SecurityDatabase.getInstance(appCtx).securityEventDao(),
                preferences = SecurityPreferences(appCtx),
              )
            }.also { instance = it }
        }
  }
}
