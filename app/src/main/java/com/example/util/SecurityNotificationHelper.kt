package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object SecurityNotificationHelper {
  const val CHANNEL_ID = "security_alerts"
  const val EXTRA_OPEN_TAB = "extra_open_tab"
  const val TAB_CAMERA = "camera"
  private const val NOTIF_ID_FAILED = 1001
  private const val NOTIF_ID_TEST = 1002

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(NotificationManager::class.java) ?: return
      val channel =
        NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notif_channel_security_name),
            NotificationManager.IMPORTANCE_HIGH,
          )
          .apply {
            description = context.getString(R.string.notif_channel_security_desc)
            enableVibration(true)
          }
      manager.createNotificationChannel(channel)
    }
  }

  fun hasNotificationPermission(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

  fun showFailedAttemptAlert(context: Context, attemptCount: Int) {
    if (!hasNotificationPermission(context)) return
    ensureChannel(context)
    val intent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(EXTRA_OPEN_TAB, TAB_CAMERA)
      }
    val pendingIntent =
      PendingIntent.getActivity(
        context,
        NOTIF_ID_FAILED,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val title =
      if (attemptCount > 1) {
        "$attemptCount failed unlock attempts"
      } else {
        context.getString(R.string.notif_failed_title)
      }
    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(context.getString(R.string.notif_failed_body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .build()

    runCatching { NotificationManagerCompat.from(context).notify(NOTIF_ID_FAILED, notification) }
  }

  fun showTestAlert(context: Context): Boolean {
    if (!hasNotificationPermission(context)) return false
    ensureChannel(context)
    val intent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val pendingIntent =
      PendingIntent.getActivity(
        context,
        NOTIF_ID_TEST,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(context.getString(R.string.notif_test_title))
        .setContentText(context.getString(R.string.notif_test_body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .build()

    return runCatching {
        NotificationManagerCompat.from(context).notify(NOTIF_ID_TEST, notification)
      }
      .isSuccess
  }
}
