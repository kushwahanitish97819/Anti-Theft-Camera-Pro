package com.example

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.SecurityEvent
import com.example.ui.AppTab
import com.example.ui.SecurityViewModel
import com.example.ui.components.ConfirmationDialog
import com.example.ui.components.EventDetailSheet
import com.example.ui.screens.CameraScreen
import com.example.ui.screens.MonitorScreen
import com.example.ui.screens.ProtectionScreen
import com.example.ui.theme.AntiTheftTheme
import com.example.ui.theme.SentinelTheme
import com.example.util.SecurityNotificationHelper
import java.io.File

class MainActivity : ComponentActivity() {
  private val viewModel: SecurityViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
    )
    val initialTab =
      if (intent?.getStringExtra(SecurityNotificationHelper.EXTRA_OPEN_TAB) ==
        SecurityNotificationHelper.TAB_CAMERA
      ) {
        AppTab.CAMERA
      } else {
        AppTab.MONITOR
      }

    setContent {
      AntiTheftTheme(darkTheme = true) {
        AntiTheftApp(viewModel = viewModel, initialTab = initialTab)
      }
    }
  }
}

private data class NavDestination(
  val tab: AppTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val Destinations =
  listOf(
    NavDestination(
      tab = AppTab.MONITOR,
      labelRes = R.string.nav_monitor,
      selectedIcon = Icons.Filled.Dashboard,
      unselectedIcon = Icons.Outlined.Dashboard,
      testTag = "nav_monitor_tab",
    ),
    NavDestination(
      tab = AppTab.CAMERA,
      labelRes = R.string.nav_camera,
      selectedIcon = Icons.Filled.CameraAlt,
      unselectedIcon = Icons.Outlined.CameraAlt,
      testTag = "nav_camera_tab",
    ),
    NavDestination(
      tab = AppTab.PROTECTION,
      labelRes = R.string.nav_protection,
      selectedIcon = Icons.Filled.Security,
      unselectedIcon = Icons.Outlined.Security,
      testTag = "nav_protection_tab",
    ),
  )

@Composable
private fun AntiTheftApp(viewModel: SecurityViewModel, initialTab: AppTab) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  var currentTab by rememberSaveable { mutableStateOf(initialTab) }
  var selectedEvent by remember { mutableStateOf<SecurityEvent?>(null) }
  var showClearDialog by remember { mutableStateOf(false) }
  var showDisableAdminDialog by remember { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }

  // Refresh Device Admin and permission statuses whenever returning from system settings
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshStatus()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(Unit) {
    viewModel.snackbarMessages.collect { msg -> snackbarHostState.showSnackbar(msg) }
  }

  // Secondary tabs return to Monitor on system Back press
  BackHandler(enabled = currentTab != AppTab.MONITOR) { currentTab = AppTab.MONITOR }

  val adminLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      viewModel.refreshStatus()
    }

  val cameraPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      viewModel.refreshStatus()
      if (granted) {
        currentTab = AppTab.CAMERA
      } else {
        viewModel.notifyMessage("Camera permission denied")
      }
    }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      viewModel.refreshStatus()
      viewModel.notifyMessage(
        if (granted) "Security alert notifications enabled" else "Notification permission denied"
      )
    }

  val launchDeviceAdmin: () -> Unit = {
    val intent =
      Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
        putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, viewModel.adminComponent)
        putExtra(
          DevicePolicyManager.EXTRA_ADD_EXPLANATION,
          context.getString(R.string.device_admin_explanation),
        )
      }
    runCatching { adminLauncher.launch(intent) }
      .onFailure { viewModel.notifyMessage("Unable to open Device Admin settings") }
  }

  val requestNotifications: () -> Unit = {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
      viewModel.notifyMessage("Check app notification settings on your device")
    }
  }

  val exportLog: () -> Unit = {
    val sendIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Anti Theft Camera Security Log")
        putExtra(Intent.EXTRA_TEXT, viewModel.buildExportText())
      }
    context.startActivity(Intent.createChooser(sendIntent, "Export Security Log"))
  }

  val sharePhoto: (File) -> Unit = { file -> shareLocalSnapshot(context, file) }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!useRail) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
          ) {
            Destinations.forEach { dest ->
              val selected = currentTab == dest.tab
              NavigationBarItem(
                selected = selected,
                onClick = { currentTab = dest.tab },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = { Text(stringResource(dest.labelRes)) },
                colors =
                  NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = SentinelTheme.colors.navIndicator,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                modifier = Modifier.testTag(dest.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
            Spacer(Modifier.weight(0.15f))
            Destinations.forEach { dest ->
              val selected = currentTab == dest.tab
              NavigationRailItem(
                selected = selected,
                onClick = { currentTab = dest.tab },
                icon = {
                  Icon(
                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                    contentDescription = stringResource(dest.labelRes),
                  )
                },
                label = { Text(stringResource(dest.labelRes)) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = SentinelTheme.colors.navIndicator,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  ),
                modifier = Modifier.testTag(dest.testTag),
              )
            }
            Spacer(Modifier.weight(1f))
          }
          Spacer(Modifier.width(4.dp))
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          Crossfade(
            targetState = currentTab,
            animationSpec = tween(durationMillis = 200),
            label = "tab_crossfade",
          ) { tab ->
            when (tab) {
              AppTab.MONITOR ->
                MonitorScreen(
                  state = state,
                  onEnableDeviceAdmin = launchDeviceAdmin,
                  onRequestCameraPermission = {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                  },
                  onRequestNotificationPermission = requestNotifications,
                  onOpenCameraTab = { currentTab = AppTab.CAMERA },
                  onOpenProtectionTab = { currentTab = AppTab.PROTECTION },
                  onSelectFilter = viewModel::setFilter,
                  onEventClick = { selectedEvent = it },
                  onExportLog = exportLog,
                  onClearHistoryClick = { showClearDialog = true },
                )
              AppTab.CAMERA ->
                CameraScreen(
                  state = state,
                  onRequestCameraPermission = {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                  },
                  getCapturesDir = viewModel::getCapturesDirectory,
                  onPhotoCaptured = viewModel::recordCapturedPhoto,
                  onCameraError = viewModel::notifyMessage,
                  onCaptureClick = { selectedEvent = it },
                )
              AppTab.PROTECTION ->
                ProtectionScreen(
                  state = state,
                  onEnableDeviceAdmin = launchDeviceAdmin,
                  onDisableDeviceAdminClick = { showDisableAdminDialog = true },
                  onSelectThreshold = viewModel::setAlertThreshold,
                  onToggleLogSuccess = viewModel::setLogUnlockSuccess,
                  onToggleAlerts = viewModel::setAlertsEnabled,
                  onRequestNotificationPermission = requestNotifications,
                  onSendTestAlert = viewModel::sendTestAlert,
                  onExportLog = exportLog,
                  onClearHistoryClick = { showClearDialog = true },
                )
            }
          }
        }
      }
    }
  }

  selectedEvent?.let { event ->
    EventDetailSheet(
      event = event,
      onDismiss = { selectedEvent = null },
      onDelete = {
        viewModel.deleteEvent(event)
        selectedEvent = null
      },
      onSharePhoto = sharePhoto,
    )
  }

  if (showClearDialog) {
    ConfirmationDialog(
      title = stringResource(R.string.dialog_clear_title),
      body = stringResource(R.string.dialog_clear_body),
      confirmLabel = stringResource(R.string.action_confirm_clear),
      destructive = true,
      onConfirm = {
        viewModel.clearAllHistory()
        showClearDialog = false
      },
      onDismiss = { showClearDialog = false },
    )
  }

  if (showDisableAdminDialog) {
    ConfirmationDialog(
      title = stringResource(R.string.dialog_disable_admin_title),
      body = stringResource(R.string.dialog_disable_admin_body),
      confirmLabel = stringResource(R.string.action_disable_admin),
      destructive = false,
      onConfirm = {
        viewModel.deactivateDeviceAdmin()
        showDisableAdminDialog = false
      },
      onDismiss = { showDisableAdminDialog = false },
    )
  }
}

private fun shareLocalSnapshot(context: Context, file: File) {
  runCatching {
    val uri =
      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "image/jpeg"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    context.startActivity(Intent.createChooser(intent, "Share Security Snapshot"))
  }
}
