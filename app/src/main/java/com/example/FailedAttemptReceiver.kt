package com.example

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.UserHandle
import android.util.Log
import com.example.data.SecurityEvent
import com.example.data.SecurityEventType
import com.example.data.SecurityRepository
import com.example.util.SecurityNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FailedAttemptReceiver : DeviceAdminReceiver() {

  override fun onEnabled(context: Context, intent: Intent) {
    super.onEnabled(context, intent)
    Log.d(TAG, "Device Admin enabled")
    persistEvent(
      context = context,
      type = SecurityEventType.ADMIN_ENABLED,
      detail = "Device Admin watch-login policy activated.",
    )
  }

  override fun onDisabled(context: Context, intent: Intent) {
    super.onDisabled(context, intent)
    Log.d(TAG, "Device Admin disabled")
    persistEvent(
      context = context,
      type = SecurityEventType.ADMIN_DISABLED,
      detail = "Device Admin watch-login policy deactivated.",
    )
  }

  override fun onPasswordFailed(context: Context, intent: Intent, user: UserHandle) {
    super.onPasswordFailed(context, intent, user)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      handlePasswordFailed(context)
    }
  }

  @Deprecated("Deprecated in Java")
  override fun onPasswordFailed(context: Context, intent: Intent) {
    super.onPasswordFailed(context, intent)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
      handlePasswordFailed(context)
    }
  }

  override fun onPasswordSucceeded(context: Context, intent: Intent, user: UserHandle) {
    super.onPasswordSucceeded(context, intent, user)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      handlePasswordSucceeded(context)
    }
  }

  @Deprecated("Deprecated in Java")
  override fun onPasswordSucceeded(context: Context, intent: Intent) {
    super.onPasswordSucceeded(context, intent)
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
      handlePasswordSucceeded(context)
    }
  }

  private fun handlePasswordFailed(context: Context) {
    val pendingResult = goAsync()
    val appCtx = context.applicationContext
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repo = SecurityRepository.getInstance(appCtx)
        OfflineSecurityLog.saveAttempt(appCtx)
        val count = repo.preferences.incrementConsecutiveFailures()
        val settings = repo.preferences.settings.value
        val detail =
          if (count > 1) {
            "Incorrect lock-screen credential (attempt #$count in streak)."
          } else {
            "Incorrect lock-screen credential detected."
          }
        repo.recordEvent(
          SecurityEvent(
            type = SecurityEventType.FAILED_ATTEMPT,
            timestampMillis = System.currentTimeMillis(),
            detail = detail,
            consecutiveCount = count,
          )
        )
        if (settings.alertsEnabled && count >= settings.alertThreshold) {
          SecurityNotificationHelper.showFailedAttemptAlert(appCtx, count)
        }
        Log.d(TAG, "Failed unlock attempt recorded (#$count)")
      } finally {
        pendingResult.finish()
      }
    }
  }

  private fun handlePasswordSucceeded(context: Context) {
    val pendingResult = goAsync()
    val appCtx = context.applicationContext
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repo = SecurityRepository.getInstance(appCtx)
        val previousStreak = repo.preferences.settings.value.consecutiveFailures
        val logUnlock = repo.preferences.settings.value.logUnlockSuccess
        repo.preferences.resetConsecutiveFailures()
        if (logUnlock || previousStreak > 0) {
          val detail =
            if (previousStreak > 0) {
              "Device unlocked after $previousStreak failed attempt(s)."
            } else {
              "Authorized device unlock recorded."
            }
          repo.recordEvent(
            SecurityEvent(
              type = SecurityEventType.UNLOCK_SUCCEEDED,
              timestampMillis = System.currentTimeMillis(),
              detail = detail,
              consecutiveCount = 0,
            )
          )
        }
      } finally {
        pendingResult.finish()
      }
    }
  }

  private fun persistEvent(context: Context, type: SecurityEventType, detail: String) {
    val pendingResult = goAsync()
    val appCtx = context.applicationContext
    CoroutineScope(Dispatchers.IO).launch {
      try {
        val repo = SecurityRepository.getInstance(appCtx)
        repo.recordEvent(
          SecurityEvent(
            type = type,
            timestampMillis = System.currentTimeMillis(),
            detail = detail,
          )
        )
      } finally {
        pendingResult.finish()
      }
    }
  }

  companion object {
    private const val TAG = "AntiTheftReceiver"
  }
}
