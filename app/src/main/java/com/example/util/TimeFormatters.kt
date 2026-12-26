package com.example.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimeFormatters {
  private const val EXACT_PATTERN = "dd-MM-yyyy HH:mm:ss"
  private const val SHORT_PATTERN = "HH:mm"
  private const val DATE_PATTERN = "dd MMM"

  fun formatExact(timestampMillis: Long): String =
    SimpleDateFormat(EXACT_PATTERN, Locale.getDefault()).format(Date(timestampMillis))

  fun formatShortTime(timestampMillis: Long): String =
    SimpleDateFormat(SHORT_PATTERN, Locale.getDefault()).format(Date(timestampMillis))

  fun formatDate(timestampMillis: Long): String =
    SimpleDateFormat(DATE_PATTERN, Locale.getDefault()).format(Date(timestampMillis))

  fun formatRelative(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
    val diff = (nowMillis - timestampMillis).coerceAtLeast(0L)
    val seconds = diff / 1000L
    val minutes = seconds / 60L
    val hours = minutes / 60L
    val days = hours / 24L
    return when {
      seconds < 45L -> "Just now"
      minutes < 60L -> "${minutes}m ago"
      hours < 24L -> "${hours}h ago"
      days == 1L -> "Yesterday"
      days < 7L -> "${days}d ago"
      else -> formatDate(timestampMillis)
    }
  }
}
