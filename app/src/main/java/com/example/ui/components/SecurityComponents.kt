package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SecurityEvent
import com.example.data.SecurityEventType
import com.example.ui.theme.SentinelTheme
import com.example.util.TimeFormatters
import java.io.File

@Composable
fun StatusPulseDot(active: Boolean, modifier: Modifier = Modifier) {
  val colors = SentinelTheme.colors
  val dotColor = if (active) colors.armed else colors.warning

  if (active) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val progress by
      transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec =
          infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
          ),
        label = "pulse_progress",
      )
    Canvas(modifier = modifier.size(18.dp)) {
      val radius = size.minDimension / 2f
      drawCircle(
        color = dotColor.copy(alpha = (1f - progress) * 0.45f),
        radius = radius * (0.45f + progress * 0.55f),
      )
      drawCircle(color = dotColor, radius = radius * 0.36f)
    }
  } else {
    Canvas(modifier = modifier.size(18.dp)) {
      val radius = size.minDimension / 2f
      drawCircle(color = dotColor.copy(alpha = 0.25f), radius = radius * 0.65f)
      drawCircle(color = dotColor, radius = radius * 0.36f)
    }
  }
}

@Composable
fun eventVisuals(type: SecurityEventType): Triple<ImageVector, Color, Color> {
  val sentinel = SentinelTheme.colors
  return when (type) {
    SecurityEventType.FAILED_ATTEMPT ->
      Triple(Icons.Outlined.WarningAmber, sentinel.danger, sentinel.dangerContainer)
    SecurityEventType.UNLOCK_SUCCEEDED ->
      Triple(Icons.Outlined.LockOpen, sentinel.armed, sentinel.armedContainer)
    SecurityEventType.ADMIN_ENABLED ->
      Triple(Icons.Outlined.AdminPanelSettings, sentinel.armed, sentinel.armedContainer)
    SecurityEventType.ADMIN_DISABLED ->
      Triple(Icons.Outlined.Shield, sentinel.warning, sentinel.warningContainer)
    SecurityEventType.MANUAL_CAPTURE ->
      Triple(Icons.Outlined.PhotoCamera, sentinel.optical, sentinel.opticalContainer)
  }
}

@Composable
fun EventBadge(type: SecurityEventType, modifier: Modifier = Modifier) {
  val (icon, tint, container) = eventVisuals(type)
  Box(
    modifier = modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(container),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = type.label,
      tint = tint,
      modifier = Modifier.size(20.dp),
    )
  }
}

@Composable
fun MetricTile(
  label: String,
  value: String,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, SentinelTheme.colors.borderSubtle),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        color = accentColor,
      )
      Text(
        text = label.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun EmptyStateIllustratedCard(
  title: String,
  body: String,
  contentDescription: String,
  modifier: Modifier = Modifier,
  actionLabel: String? = null,
  onActionClick: (() -> Unit)? = null,
) {
  val previewPainter =
    if (LocalInspectionMode.current) painterResource(R.drawable.img_vault_empty) else null

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, SentinelTheme.colors.borderSubtle),
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      AsyncImage(
        model = R.drawable.img_vault_empty,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.fillMaxWidth(0.72f)
            .aspectRatio(4f / 3f)
            .clip(MaterialTheme.shapes.medium),
      )
      Spacer(Modifier.height(16.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )
      if (actionLabel != null && onActionClick != null) {
        Spacer(Modifier.height(16.dp))
        Button(
          onClick = onActionClick,
          modifier = Modifier.testTag("empty_state_action_button"),
        ) {
          Text(actionLabel)
        }
      }
    }
  }
}

@Composable
fun ConfirmationDialog(
  title: String,
  body: String,
  confirmLabel: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
  destructive: Boolean = true,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(text = title, style = MaterialTheme.typography.titleLarge) },
    text = {
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        colors =
          if (destructive) {
            ButtonDefaults.buttonColors(
              containerColor = SentinelTheme.colors.danger,
              contentColor = Color.White,
            )
          } else {
            ButtonDefaults.buttonColors()
          },
        modifier = Modifier.testTag("dialog_confirm_button"),
      ) {
        Text(confirmLabel)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("dialog_cancel_button")) {
        Text(stringResource(R.string.action_cancel))
      }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailSheet(
  event: SecurityEvent,
  onDismiss: () -> Unit,
  onDelete: () -> Unit,
  onSharePhoto: (File) -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val (_, accent, _) = eventVisuals(event.type)
  val photoFile = event.photoPath?.let { File(it) }?.takeIf { it.exists() }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surfaceContainer,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        EventBadge(event.type)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = event.type.label,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = TimeFormatters.formatExact(event.timestampMillis),
            style = MaterialTheme.typography.labelMedium,
            color = accent,
          )
        }
      }

      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = event.detail,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          if (event.consecutiveCount > 0) {
            Text(
              text = "Streak count at event: #${event.consecutiveCount}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      if (photoFile != null) {
        AsyncImage(
          model = photoFile,
          contentDescription = stringResource(R.string.cd_captured_snapshot),
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.fillMaxWidth()
              .aspectRatio(4f / 3f)
              .clip(MaterialTheme.shapes.medium),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (photoFile != null) {
          Button(
            onClick = { onSharePhoto(photoFile) },
            modifier = Modifier.weight(1f).testTag("sheet_share_photo_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Share,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.action_share))
          }
        }
        OutlinedButton(
          onClick = onDelete,
          colors = ButtonDefaults.outlinedButtonColors(contentColor = SentinelTheme.colors.danger),
          border = BorderStroke(1.dp, SentinelTheme.colors.danger.copy(alpha = 0.5f)),
          modifier = Modifier.weight(1f).testTag("sheet_delete_event_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(stringResource(R.string.action_delete))
        }
      }

      Spacer(Modifier.height(4.dp))
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
          modifier =
            Modifier.size(width = 36.dp, height = 4.dp)
              .clip(CircleShape)
              .background(Color.Transparent)
        )
      }
    }
  }
}
