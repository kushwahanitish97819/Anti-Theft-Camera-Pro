package com.example

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OfflineSecurityLog {
  private const val PREFS_NAME = "offline_security"
  private const val KEY_ATTEMPTS = "attempts"

  fun saveAttempt(context: Context) {
    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val time = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(Date())
    val old = prefs.getString(KEY_ATTEMPTS, "") ?: ""
    val next = if (old.isBlank()) "Failed attempt: $time" else "$old\nFailed attempt: $time"
    prefs.edit().putString(KEY_ATTEMPTS, next).apply()
  }

  fun getHistory(context: Context): String =
    context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getString(KEY_ATTEMPTS, "") ?: ""

  fun clearHistory(context: Context) {
    context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .remove(KEY_ATTEMPTS)
      .apply()
  }
}
