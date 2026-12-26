package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.SecurityUiState
import com.example.ui.components.StatusPulseDot
import com.example.ui.theme.SentinelTheme

@Composable
fun ProtectionScreen(
  state: SecurityUiState,
  onEnableDeviceAdmin: () -> Unit,
  onDisableDeviceAdminClick: () -> Unit,
  onSelectThreshold: (Int) -> Unit,
  onToggleLogSuccess: (Boolean) -> Unit,
  onToggleAlerts: (Boolean) -> Unit,
  onRequestNotificationPermission: () -> Unit,
  onSendTestAlert: () -> Unit,
  onExportLog: () -> Unit,
  onClearHistoryClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val sentinel = SentinelTheme.colors
  val isArmed = state.systemStatus.isDeviceAdminActive

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "protection_header") {
        Column {
          Text(
            text = stringResource(R.string.nav_protection),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Device Admin policy, alert rules & local privacy",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Device Admin Policy Card
      item(key = "admin_policy") {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surfaceContainer,
          border =
            BorderStroke(
              1.dp,
              if (isArmed) sentinel.armed.copy(alpha = 0.35f) else sentinel.warning.copy(alpha = 0.4f),
            ),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.AdminPanelSettings,
                contentDescription = null,
                tint = if (isArmed) sentinel.armed else sentinel.warning,
                modifier = Modifier.size(24.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.section_device_admin_policy),
                  style = MaterialTheme.typography.titleLarge,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = "Policy: watch-login",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              StatusPulseDot(active = isArmed)
            }

            Text(
              text =
                if (isArmed) {
                  "Active. Android delivers lock-screen password failure and success events directly to FailedAttemptReceiver."
                } else {
                  "Inactive. Enable Device Admin so Android can notify this app whenever a wrong lock-screen PIN, pattern, or password is entered."
                },
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (isArmed) {
              OutlinedButton(
                onClick = onDisableDeviceAdminClick,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = sentinel.warning),
                border = BorderStroke(1.dp, sentinel.warning.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().testTag("disable_admin_button"),
              ) {
                Text(stringResource(R.string.action_disable_admin))
              }
            } else {
              Button(
                onClick = onEnableDeviceAdmin,
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = sentinel.armed,
                    contentColor = MaterialTheme.colorScheme.background,
                  ),
                modifier = Modifier.fillMaxWidth().testTag("enable_admin_button"),
              ) {
                Text(stringResource(R.string.action_enable_admin), fontWeight = FontWeight.SemiBold)
              }
            }
          }
        }
      }

      // Alert rules card
      item(key = "alert_rules") {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, sentinel.borderSubtle),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Text(
              text = stringResource(R.string.section_alert_rules),
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "Alert after failed attempts",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = "Notify when consecutive failed unlocks reach this threshold.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 3, 5).forEach { threshold ->
                  val selected = state.settings.alertThreshold == threshold
                  FilterChip(
                    selected = selected,
                    onClick = { onSelectThreshold(threshold) },
                    label = { Text("${threshold}x") },
                    colors =
                      FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                      ),
                    modifier = Modifier.testTag("threshold_chip_$threshold"),
                  )
                }
              }
            }

            ToggleRow(
              title = "Security alert notifications",
              subtitle =
                if (state.systemStatus.hasNotificationPermission) {
                  "Show high-priority local alert on failed unlock"
                } else {
                  "Requires notification permission on Android 13+"
                },
              checked = state.settings.alertsEnabled && state.systemStatus.hasNotificationPermission,
              onCheckedChange = { checked ->
                if (checked && !state.systemStatus.hasNotificationPermission) {
                  onRequestNotificationPermission()
                }
                onToggleAlerts(checked)
              },
              testTag = "toggle_alerts_switch",
            )

            ToggleRow(
              title = "Log successful unlocks",
              subtitle = "Record ACTION_PASSWORD_SUCCEEDED events in timeline",
              checked = state.settings.logUnlockSuccess,
              onCheckedChange = onToggleLogSuccess,
              testTag = "toggle_log_success_switch",
            )

            OutlinedButton(
              onClick = {
                if (state.systemStatus.hasNotificationPermission) {
                  onSendTestAlert()
                } else {
                  onRequestNotificationPermission()
                }
              },
              modifier = Modifier.fillMaxWidth().testTag("test_alert_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.NotificationsActive,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text(
                if (state.systemStatus.hasNotificationPermission) {
                  stringResource(R.string.action_send_test_alert)
                } else {
                  stringResource(R.string.action_enable_notifications)
                }
              )
            }
          }
        }
      }

      // Privacy badge card
      item(key = "privacy_card") {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = sentinel.armedContainer.copy(alpha = 0.45f),
          border = BorderStroke(1.dp, sentinel.armed.copy(alpha = 0.3f)),
        ) {
          Row(
            modifier = Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Outlined.VerifiedUser,
              contentDescription = null,
              tint = sentinel.armed,
              modifier = Modifier.size(24.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(
                text = stringResource(R.string.privacy_badge_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = stringResource(R.string.privacy_badge_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Data Management card
      item(key = "data_card") {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, sentinel.borderSubtle),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = stringResource(R.string.section_data_privacy),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }

            OutlinedButton(
              onClick = onExportLog,
              modifier = Modifier.fillMaxWidth().testTag("settings_export_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.IosShare,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text(stringResource(R.string.action_export_log))
            }

            Button(
              onClick = onClearHistoryClick,
              enabled = state.events.isNotEmpty(),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = sentinel.danger,
                  contentColor = Color.White,
                ),
              modifier = Modifier.fillMaxWidth().testTag("settings_clear_history_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.DeleteSweep,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(8.dp))
              Text(stringResource(R.string.action_clear_history))
            }
          }
        }
      }

      item(key = "protection_bottom_spacer") { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun ToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      modifier = Modifier.testTag(testTag),
    )
  }
}
