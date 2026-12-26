package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SecuritySettings(
  val alertThreshold: Int = 1,
  val logUnlockSuccess: Boolean = true,
  val alertsEnabled: Boolean = true,
  val consecutiveFailures: Int = 0,
)

class SecurityPreferences(context: Context) {
  private val prefs =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _settings = MutableStateFlow(readSettings())
  val settings: StateFlow<SecuritySettings> = _settings.asStateFlow()

  private fun readSettings(): SecuritySettings =
    SecuritySettings(
      alertThreshold = prefs.getInt(KEY_ALERT_THRESHOLD, 1).coerceIn(1, 5),
      logUnlockSuccess = prefs.getBoolean(KEY_LOG_UNLOCK_SUCCESS, true),
      alertsEnabled = prefs.getBoolean(KEY_ALERTS_ENABLED, true),
      consecutiveFailures = prefs.getInt(KEY_CONSECUTIVE_FAILURES, 0).coerceAtLeast(0),
    )

  fun refresh() {
    _settings.value = readSettings()
  }

  fun setAlertThreshold(threshold: Int) {
    prefs.edit().putInt(KEY_ALERT_THRESHOLD, threshold.coerceIn(1, 5)).apply()
    _settings.value = readSettings()
  }

  fun setLogUnlockSuccess(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_LOG_UNLOCK_SUCCESS, enabled).apply()
    _settings.value = readSettings()
  }

  fun setAlertsEnabled(enabled: Boolean) {
    prefs.edit().putBoolean(KEY_ALERTS_ENABLED, enabled).apply()
    _settings.value = readSettings()
  }

  fun incrementConsecutiveFailures(): Int {
    val next = prefs.getInt(KEY_CONSECUTIVE_FAILURES, 0).coerceAtLeast(0) + 1
    prefs.edit().putInt(KEY_CONSECUTIVE_FAILURES, next).apply()
    _settings.value = readSettings()
    return next
  }

  fun resetConsecutiveFailures() {
    prefs.edit().putInt(KEY_CONSECUTIVE_FAILURES, 0).apply()
    _settings.value = readSettings()
  }

  companion object {
    private const val PREFS_NAME = "security_settings"
    private const val KEY_ALERT_THRESHOLD = "alert_threshold"
    private const val KEY_LOG_UNLOCK_SUCCESS = "log_unlock_success"
    private const val KEY_ALERTS_ENABLED = "alerts_enabled"
    private const val KEY_CONSECUTIVE_FAILURES = "consecutive_failures"
  }
}
