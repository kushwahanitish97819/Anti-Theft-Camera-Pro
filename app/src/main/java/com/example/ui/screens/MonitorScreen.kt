package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.IosShare
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SecurityEvent
import com.example.ui.EventFilter
import com.example.ui.SecurityUiState
import com.example.ui.components.EmptyStateIllustratedCard
import com.example.ui.components.EventBadge
import com.example.ui.components.StatusPulseDot
import com.example.ui.components.eventVisuals
import com.example.ui.theme.SentinelTheme
import com.example.util.TimeFormatters
import java.io.File
import kotlinx.coroutines.launch

@Composable
fun MonitorScreen(
  state: SecurityUiState,
  onEnableDeviceAdmin: () -> Unit,
  onRequestCameraPermission: () -> Unit,
  onRequestNotificationPermission: () -> Unit,
  onOpenCameraTab: () -> Unit,
  onOpenProtectionTab: () -> Unit,
  onSelectFilter: (EventFilter) -> Unit,
  onEventClick: (SecurityEvent) -> Unit,
  onExportLog: () -> Unit,
  onClearHistoryClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val sentinel = SentinelTheme.colors
  val listState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()
  val isArmed = state.systemStatus.isDeviceAdminActive

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Header ("ANTI THEFT" eyebrow + "Security Dashboard")
      item(key = "header") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "ANTI THEFT",
              style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.4.sp),
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = "Security Dashboard",
              style = MaterialTheme.typography.displaySmall.copy(fontSize = 27.sp),
              color = MaterialTheme.colorScheme.onBackground,
            )
          }
          IconButton(
            onClick = onExportLog,
            modifier = Modifier.testTag("export_log_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.IosShare,
              contentDescription = stringResource(R.string.cd_export_log),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          IconButton(
            onClick = onClearHistoryClick,
            enabled = state.events.isNotEmpty(),
            modifier = Modifier.testTag("clear_history_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.DeleteSweep,
              contentDescription = stringResource(R.string.cd_clear_log),
              tint =
                if (state.events.isNotEmpty()) {
                  MaterialTheme.colorScheme.onSurface
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                },
            )
          }
        }
      }

      // Hero Protection Card (gradient #123C64 -> #30215E -> #111B35)
      item(key = "hero_protection") {
        HeroProtectionCard(
          isArmed = isArmed,
          onPrimaryAction = {
            if (isArmed) onOpenCameraTab() else onEnableDeviceAdmin()
          },
        )
      }

      // Security Overview 2x2 StatCard grid
      item(key = "overview_header") {
        Spacer(Modifier.height(4.dp))
        Text(
          text = "Security Overview",
          style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      item(key = "stat_grid") {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            DashboardStatCard(
              title = "Failed Attempts",
              value = state.failedCount.toString(),
              icon = Icons.Default.Lock,
              accent = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f).testTag("stat_failed_attempts"),
            )
            DashboardStatCard(
              title = "Private Photos",
              value = state.captureCount.toString(),
              icon = Icons.Default.PhotoCamera,
              accent = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.weight(1f).testTag("stat_private_photos"),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            DashboardStatCard(
              title = "Protection",
              value = if (isArmed) "Active" else "Setup",
              icon = Icons.Default.Security,
              accent = if (isArmed) sentinel.armed else sentinel.warning,
              modifier = Modifier.weight(1f).testTag("stat_protection"),
            )
            DashboardStatCard(
              title = "Internet",
              value = "Offline",
              icon = Icons.Default.WifiOff,
              accent = MaterialTheme.colorScheme.primary,
              modifier = Modifier.weight(1f).testTag("stat_internet"),
            )
          }
        }
      }

      // Quick Actions
      item(key = "quick_actions_header") {
        Spacer(Modifier.height(6.dp))
        Text(
          text = "Quick Actions",
          style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      item(key = "quick_actions") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          QuickActionCard(
            title = "View Security History",
            icon = Icons.Outlined.History,
            onClick = { coroutineScope.launch { listState.animateScrollToItem(index = 7) } },
            testTag = "quick_action_history",
          )
          QuickActionCard(
            title = "Open Private Gallery",
            icon = Icons.Outlined.PhotoLibrary,
            onClick = onOpenCameraTab,
            testTag = "quick_action_gallery",
          )
          QuickActionCard(
            title = "Protection Settings",
            icon = Icons.Outlined.Tune,
            onClick = onOpenProtectionTab,
            testTag = "quick_action_settings",
          )
        }
      }

      // Protection Readiness checklist
      item(key = "readiness") {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, sentinel.borderSubtle),
        ) {
          Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
              text = stringResource(R.string.section_readiness),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
            ReadinessRow(
              icon = Icons.Outlined.AdminPanelSettings,
              title = "Device Admin (watch-login)",
              subtitle =
                if (isArmed) "Monitoring failed unlock attempts"
                else "Tap to activate system permission",
              ready = isArmed,
              onClick = { if (!isArmed) onEnableDeviceAdmin() },
              testTag = "readiness_admin_row",
            )
            ReadinessRow(
              icon = Icons.Outlined.PhotoCamera,
              title = "Front Camera Access",
              subtitle =
                if (state.systemStatus.hasCameraPermission) "Ready for private snapshots"
                else "Tap to grant camera permission",
              ready = state.systemStatus.hasCameraPermission,
              onClick = {
                if (state.systemStatus.hasCameraPermission) onOpenCameraTab()
                else onRequestCameraPermission()
              },
              testTag = "readiness_camera_row",
            )
            ReadinessRow(
              icon = Icons.Outlined.NotificationsActive,
              title = "Security Alert Notifications",
              subtitle =
                if (state.systemStatus.hasNotificationPermission) "Instant local alerts enabled"
                else "Tap to enable unlock alerts",
              ready = state.systemStatus.hasNotificationPermission,
              onClick = {
                if (!state.systemStatus.hasNotificationPermission) onRequestNotificationPermission()
              },
              testTag = "readiness_notif_row",
            )
          }
        }
      }

      // Failed Unlock Attempts & Log section (index 6 target for View Security History)
      item(key = "log_header") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.section_activity_log),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            EventFilter.entries.forEach { filter ->
              val selected = state.selectedFilter == filter
              FilterChip(
                selected = selected,
                onClick = { onSelectFilter(filter) },
                label = { Text(filter.label) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = sentinel.navIndicator,
                    selectedLabelColor = MaterialTheme.colorScheme.primary,
                  ),
                modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}"),
              )
            }
          }
        }
      }

      if (state.filteredEvents.isEmpty()) {
        item(key = "empty_logs") {
          EmptyStateIllustratedCard(
            title = stringResource(R.string.empty_logs_title),
            body = stringResource(R.string.empty_logs_body),
            contentDescription = stringResource(R.string.cd_empty_vault),
            actionLabel =
              if (!isArmed) stringResource(R.string.action_enable_admin) else null,
            onActionClick = if (!isArmed) onEnableDeviceAdmin else null,
          )
        }
      } else {
        items(items = state.filteredEvents, key = { it.id }) { event ->
          SecurityEventRow(
            event = event,
            onClick = { onEventClick(event) },
            modifier = Modifier.testTag("event_row_${event.id}"),
          )
        }
      }

      item(key = "privacy_footer") {
        Spacer(Modifier.height(6.dp))
        Text(
          text = "Your privacy. Your protection.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
      }
    }
  }
}

@Composable
private fun HeroProtectionCard(isArmed: Boolean, onPrimaryAction: () -> Unit) {
  val sentinel = SentinelTheme.colors
  val statusColor = if (isArmed) sentinel.armed else sentinel.warning

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(25.dp))
        .background(
          Brush.linearGradient(
            listOf(sentinel.heroGradientStart, sentinel.heroGradientMid, sentinel.heroGradientEnd)
          )
        )
        .border(
          1.dp,
          MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
          RoundedCornerShape(25.dp),
        )
        .padding(22.dp)
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Default.Shield,
          contentDescription = stringResource(R.string.cd_shield_banner),
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(48.dp),
        )
        StatusPulseDot(active = isArmed)
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = if (isArmed) "YOUR DEVICE IS PROTECTED" else "DEVICE SETUP REQUIRED",
          color = statusColor,
          style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.Bold),
        )
        Text(
          text =
            if (isArmed) "Offline security monitoring is active"
            else "Enable Device Admin to monitor failed unlocks offline",
          color = Color.White.copy(alpha = 0.9f),
          style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "ANTI THEFT CAMERA PRO",
          color = MaterialTheme.colorScheme.primary,
          style = MaterialTheme.typography.labelMedium,
        )
        if (!isArmed) {
          Button(
            onClick = onPrimaryAction,
            colors =
              ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.background,
              ),
            modifier = Modifier.testTag("hero_primary_action_button"),
          ) {
            Text(stringResource(R.string.action_enable_admin), fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
private fun DashboardStatCard(
  title: String,
  value: String,
  icon: ImageVector,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(20.dp))
        .background(MaterialTheme.colorScheme.surfaceContainer)
        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
        .padding(16.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = title,
      tint = accent,
      modifier = Modifier.size(28.dp),
    )
    Spacer(Modifier.height(14.dp))
    Text(
      text = value,
      color = MaterialTheme.colorScheme.onSurface,
      style = MaterialTheme.typography.headlineSmall.copy(fontSize = 21.sp, fontWeight = FontWeight.Bold),
    )
    Text(
      text = title,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      style = MaterialTheme.typography.bodySmall,
    )
  }
}

@Composable
private fun QuickActionCard(
  title: String,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String,
) {
  Card(
    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).clickable(onClick = onClick).testTag(testTag),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    border = BorderStroke(1.dp, SentinelTheme.colors.borderSubtle),
    shape = RoundedCornerShape(15.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
      )
      Spacer(Modifier.width(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f),
      )
      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.secondary,
      )
    }
  }
}

@Composable
private fun ReadinessRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  ready: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val sentinel = SentinelTheme.colors
  val tint = if (ready) sentinel.armed else sentinel.warning
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 12.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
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
    Icon(
      imageVector = if (ready) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
      contentDescription = if (ready) "Ready" else "Setup needed",
      tint = tint,
      modifier = Modifier.size(22.dp),
    )
  }
}

@Composable
private fun SecurityEventRow(
  event: SecurityEvent,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val (_, accent, _) = eventVisuals(event.type)
  val thumbFile = event.photoPath?.let { File(it) }?.takeIf { it.exists() }

  Surface(
    modifier = modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable(onClick = onClick),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, SentinelTheme.colors.borderSubtle),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      EventBadge(event.type)
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = event.type.label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = TimeFormatters.formatRelative(event.timestampMillis),
            style = MaterialTheme.typography.labelSmall,
            color = accent,
          )
        }
        Text(
          text = event.detail,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = TimeFormatters.formatExact(event.timestampMillis),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
        )
      }
      if (thumbFile != null) {
        AsyncImage(
          model = thumbFile,
          contentDescription = stringResource(R.string.cd_captured_snapshot),
          contentScale = ContentScale.Crop,
          modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)),
        )
      }
    }
  }
}
