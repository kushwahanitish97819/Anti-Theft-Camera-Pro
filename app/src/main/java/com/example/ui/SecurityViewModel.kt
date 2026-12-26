package com.example.ui

import android.Manifest
import android.app.Application
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.FailedAttemptReceiver
import com.example.data.SecurityEvent
import com.example.data.SecurityEventType
import com.example.data.SecurityRepository
import com.example.data.SecuritySettings
import com.example.util.SecurityNotificationHelper
import java.io.File
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
  MONITOR,
  CAMERA,
  PROTECTION,
}

enum class EventFilter(val label: String) {
  ALL("All"),
  FAILED("Failed"),
  UNLOCKED("Unlocked"),
  SYSTEM("System"),
}

data class SystemStatus(
  val isDeviceAdminActive: Boolean = false,
  val hasCameraPermission: Boolean = false,
  val hasNotificationPermission: Boolean = false,
)

data class SecurityUiState(
  val events: List<SecurityEvent> = emptyList(),
  val filteredEvents: List<SecurityEvent> = emptyList(),
  val captures: List<SecurityEvent> = emptyList(),
  val selectedFilter: EventFilter = EventFilter.ALL,
  val failedCount: Int = 0,
  val captureCount: Int = 0,
  val settings: SecuritySettings = SecuritySettings(),
  val systemStatus: SystemStatus = SystemStatus(),
)

class SecurityViewModel(application: Application) : AndroidViewModel(application) {
  private val appContext = application.applicationContext
  private val repository = SecurityRepository.getInstance(appContext)
  private val devicePolicyManager =
    appContext.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
  val adminComponent = ComponentName(appContext, FailedAttemptReceiver::class.java)

  private val _selectedFilter = MutableStateFlow(EventFilter.ALL)
  private val _systemStatus = MutableStateFlow(readSystemStatus())
  private val _snackbarMessages = MutableSharedFlow<String>()
  val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

  val uiState: StateFlow<SecurityUiState> =
    combine(
        repository.allEvents,
        repository.captures,
        _selectedFilter,
        repository.preferences.settings,
        _systemStatus,
      ) { events, captures, filter, settings, status ->
        val filtered =
          when (filter) {
            EventFilter.ALL -> events
            EventFilter.FAILED -> events.filter { it.type == SecurityEventType.FAILED_ATTEMPT }
            EventFilter.UNLOCKED -> events.filter { it.type == SecurityEventType.UNLOCK_SUCCEEDED }
            EventFilter.SYSTEM ->
              events.filter {
                it.type == SecurityEventType.ADMIN_ENABLED ||
                  it.type == SecurityEventType.ADMIN_DISABLED ||
                  it.type == SecurityEventType.MANUAL_CAPTURE
              }
          }
        SecurityUiState(
          events = events,
          filteredEvents = filtered,
          captures = captures,
          selectedFilter = filter,
          failedCount = events.count { it.type == SecurityEventType.FAILED_ATTEMPT },
          captureCount = captures.size,
          settings = settings,
          systemStatus = status,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SecurityUiState(systemStatus = readSystemStatus()),
      )

  init {
    SecurityNotificationHelper.ensureChannel(appContext)
    refreshStatus()
  }

  private fun readSystemStatus(): SystemStatus =
    SystemStatus(
      isDeviceAdminActive = devicePolicyManager.isAdminActive(adminComponent),
      hasCameraPermission =
        ContextCompat.checkSelfPermission(appContext, Manifest.permission.CAMERA) ==
          PackageManager.PERMISSION_GRANTED,
      hasNotificationPermission = SecurityNotificationHelper.hasNotificationPermission(appContext),
    )

  fun refreshStatus() {
    _systemStatus.value = readSystemStatus()
    repository.preferences.refresh()
  }

  fun setFilter(filter: EventFilter) {
    _selectedFilter.value = filter
  }

  fun setAlertThreshold(threshold: Int) {
    repository.preferences.setAlertThreshold(threshold)
  }

  fun setLogUnlockSuccess(enabled: Boolean) {
    repository.preferences.setLogUnlockSuccess(enabled)
  }

  fun setAlertsEnabled(enabled: Boolean) {
    repository.preferences.setAlertsEnabled(enabled)
  }

  fun deactivateDeviceAdmin() {
    if (devicePolicyManager.isAdminActive(adminComponent)) {
      devicePolicyManager.removeActiveAdmin(adminComponent)
      emitMessage("Device Admin deactivated")
    }
    refreshStatus()
  }

  fun sendTestAlert() {
    val sent = SecurityNotificationHelper.showTestAlert(appContext)
    if (sent) {
      emitMessage("Test security alert sent")
    } else {
      emitMessage("Enable notification permission to receive alerts")
    }
    refreshStatus()
  }

  fun getCapturesDirectory(): File = repository.getCapturesDirectory()

  fun recordCapturedPhoto(file: File, lensLabel: String) {
    viewModelScope.launch {
      repository.recordEvent(
        SecurityEvent(
          type = SecurityEventType.MANUAL_CAPTURE,
          timestampMillis = System.currentTimeMillis(),
          detail = "$lensLabel camera verification snapshot saved locally.",
          photoPath = file.absolutePath,
        )
      )
      emitMessage("Snapshot saved to private vault")
    }
  }

  fun deleteEvent(event: SecurityEvent) {
    viewModelScope.launch {
      repository.deleteEvent(event)
      emitMessage("Entry deleted")
    }
  }

  fun clearAllHistory() {
    viewModelScope.launch {
      repository.clearAllHistory()
      emitMessage("All security logs and snapshots cleared")
    }
  }

  fun buildExportText(): String = repository.formatExportText(uiState.value.events)

  fun notifyMessage(message: String) {
    emitMessage(message)
  }

  private fun emitMessage(message: String) {
    viewModelScope.launch { _snackbarMessages.emit(message) }
  }
}
