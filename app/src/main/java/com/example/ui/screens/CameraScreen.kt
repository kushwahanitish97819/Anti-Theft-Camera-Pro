package com.example.ui.screens

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.R
import com.example.data.SecurityEvent
import com.example.ui.SecurityUiState
import com.example.ui.components.EmptyStateIllustratedCard
import com.example.ui.theme.SentinelTheme
import com.example.util.TimeFormatters
import java.io.File

@Composable
fun CameraScreen(
  state: SecurityUiState,
  onRequestCameraPermission: () -> Unit,
  getCapturesDir: () -> File,
  onPhotoCaptured: (File, String) -> Unit,
  onCameraError: (String) -> Unit,
  onCaptureClick: (SecurityEvent) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val sentinel = SentinelTheme.colors
  var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_FRONT) }
  var isCapturing by remember { mutableStateOf(false) }
  var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "camera_header") {
        Column {
          Text(
            text = "Camera Check & Vault",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "Live front-camera verification saved locally",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      item(key = "viewfinder") {
        if (!state.systemStatus.hasCameraPermission) {
          PermissionRequestCard(onRequestCameraPermission = onRequestCameraPermission)
        } else {
          LiveCameraCard(
            lensFacing = lensFacing,
            isCapturing = isCapturing,
            onToggleLens = {
              lensFacing =
                if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                  CameraSelector.LENS_FACING_BACK
                } else {
                  CameraSelector.LENS_FACING_FRONT
                }
            },
            onImageCaptureReady = { imageCaptureRef = it },
            onCameraError = onCameraError,
            onShutterClick = {
              val capture = imageCaptureRef ?: return@LiveCameraCard
              if (isCapturing) return@LiveCameraCard
              isCapturing = true
              val outputFile =
                File(getCapturesDir(), "attempt_${System.currentTimeMillis()}.jpg")
              val lensLabel =
                if (lensFacing == CameraSelector.LENS_FACING_FRONT) "Front" else "Rear"
              takeSnapshot(
                context = context,
                imageCapture = capture,
                outputFile = outputFile,
                onSuccess = {
                  isCapturing = false
                  onPhotoCaptured(outputFile, lensLabel)
                },
                onError = { message ->
                  isCapturing = false
                  onCameraError(message)
                },
              )
            },
          )
        }
      }

      // Honest Android background policy note
      item(key = "policy_note") {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.medium,
          color = sentinel.opticalContainer.copy(alpha = 0.6f),
          border = BorderStroke(1.dp, sentinel.optical.copy(alpha = 0.3f)),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Outlined.Info,
              contentDescription = null,
              tint = sentinel.optical,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.camera_policy_note),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
            )
          }
        }
      }

      item(key = "vault_header") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.section_evidence_vault),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text = "${state.captures.size} saved",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (state.captures.isEmpty()) {
        item(key = "empty_vault") {
          EmptyStateIllustratedCard(
            title = stringResource(R.string.empty_vault_title),
            body = stringResource(R.string.empty_vault_body),
            contentDescription = stringResource(R.string.cd_empty_vault),
          )
        }
      } else {
        val rows = state.captures.chunked(2)
        items(rows.size, key = { "vault_row_${rows[it].first().id}" }) { rowIndex ->
          val pair = rows[rowIndex]
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            pair.forEach { event ->
              VaultThumbnailCard(
                event = event,
                onClick = { onCaptureClick(event) },
                modifier = Modifier.weight(1f),
              )
            }
            if (pair.size == 1) {
              Spacer(Modifier.weight(1f))
            }
          }
        }
      }

      item(key = "camera_bottom_spacer") { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun PermissionRequestCard(onRequestCameraPermission: () -> Unit) {
  val sentinel = SentinelTheme.colors
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.extraLarge,
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, sentinel.borderSubtle),
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier =
          Modifier.size(64.dp).clip(CircleShape).background(sentinel.opticalContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.PhotoCamera,
          contentDescription = null,
          tint = sentinel.optical,
          modifier = Modifier.size(30.dp),
        )
      }
      Text(
        text = stringResource(R.string.camera_permission_title),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = stringResource(R.string.camera_permission_body),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Button(
        onClick = onRequestCameraPermission,
        modifier = Modifier.testTag("grant_camera_button"),
      ) {
        Icon(
          imageVector = Icons.Outlined.PhotoCamera,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.action_grant_camera))
      }
    }
  }
}

@Composable
private fun LiveCameraCard(
  lensFacing: Int,
  isCapturing: Boolean,
  onToggleLens: () -> Unit,
  onImageCaptureReady: (ImageCapture?) -> Unit,
  onCameraError: (String) -> Unit,
  onShutterClick: () -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val sentinel = SentinelTheme.colors
  val previewView = remember {
    PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
  }

  DisposableEffect(lensFacing, lifecycleOwner) {
    val providerFuture = ProcessCameraProvider.getInstance(context)
    val executor = ContextCompat.getMainExecutor(context)
    var boundProvider: ProcessCameraProvider? = null

    providerFuture.addListener(
      {
        runCatching {
            val provider = providerFuture.get()
            boundProvider = provider
            val preview =
              Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
              }
            val imageCapture =
              ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            val selector =
              CameraSelector.Builder().requireLensFacing(lensFacing).build()
            provider.unbindAll()
            provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
            onImageCaptureReady(imageCapture)
          }
          .onFailure {
            onImageCaptureReady(null)
            onCameraError("Camera unavailable on this device or lens.")
          }
      },
      executor,
    )

    onDispose {
      boundProvider?.unbindAll()
      onImageCaptureReady(null)
    }
  }

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.extraLarge,
    color = Color.Black,
    border = BorderStroke(1.dp, sentinel.optical.copy(alpha = 0.4f)),
  ) {
    Box(modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f)) {
      AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

      // Precision reticle corner overlay
      val reticleColor = sentinel.optical.copy(alpha = 0.75f)
      Canvas(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        val len = 26.dp.toPx()
        val stroke = 2.dp.toPx()
        val w = size.width
        val h = size.height
        // Top-left
        drawLine(reticleColor, Offset(0f, 0f), Offset(len, 0f), stroke)
        drawLine(reticleColor, Offset(0f, 0f), Offset(0f, len), stroke)
        // Top-right
        drawLine(reticleColor, Offset(w, 0f), Offset(w - len, 0f), stroke)
        drawLine(reticleColor, Offset(w, 0f), Offset(w, len), stroke)
        // Bottom-left
        drawLine(reticleColor, Offset(0f, h), Offset(len, h), stroke)
        drawLine(reticleColor, Offset(0f, h), Offset(0f, h - len), stroke)
        // Bottom-right
        drawLine(reticleColor, Offset(w, h), Offset(w - len, h), stroke)
        drawLine(reticleColor, Offset(w, h), Offset(w, h - len), stroke)
      }

      // Top lens pill
      Surface(
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = 0.55f),
        modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
      ) {
        Text(
          text = if (lensFacing == CameraSelector.LENS_FACING_FRONT) "FRONT LENS" else "REAR LENS",
          style = MaterialTheme.typography.labelMedium,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
      }

      // Bottom camera controls overlay
      Box(
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .fillMaxWidth()
            .background(
              Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)))
            )
            .padding(horizontal = 24.dp, vertical = 20.dp)
      ) {
        IconButton(
          onClick = onToggleLens,
          modifier =
            Modifier.align(Alignment.CenterStart)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.16f))
              .testTag("switch_camera_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Cameraswitch,
            contentDescription = stringResource(R.string.cd_flip_camera),
            tint = Color.White,
          )
        }

        // Shutter button (>= 48dp touch target)
        Box(
          modifier =
            Modifier.align(Alignment.Center)
              .size(68.dp)
              .clip(CircleShape)
              .border(3.dp, Color.White, CircleShape)
              .padding(6.dp)
              .clip(CircleShape)
              .background(if (isCapturing) sentinel.optical else Color.White)
              .clickable(enabled = !isCapturing, onClick = onShutterClick)
              .testTag("capture_shutter_button"),
          contentAlignment = Alignment.Center,
        ) {
          if (isCapturing) {
            CircularProgressIndicator(
              color = Color.Black,
              strokeWidth = 2.5.dp,
              modifier = Modifier.size(22.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun VaultThumbnailCard(
  event: SecurityEvent,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val file = event.photoPath?.let { File(it) }
  Surface(
    modifier = modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, SentinelTheme.colors.borderSubtle),
  ) {
    Column {
      if (file != null && file.exists()) {
        AsyncImage(
          model = file,
          contentDescription = stringResource(R.string.cd_captured_snapshot),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        )
      } else {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .aspectRatio(1f)
              .background(MaterialTheme.colorScheme.surfaceContainerHigh),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.PhotoCamera,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Column(modifier = Modifier.padding(10.dp)) {
        Text(
          text = TimeFormatters.formatDate(event.timestampMillis),
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = TimeFormatters.formatShortTime(event.timestampMillis),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

private fun takeSnapshot(
  context: Context,
  imageCapture: ImageCapture,
  outputFile: File,
  onSuccess: () -> Unit,
  onError: (String) -> Unit,
) {
  val options = ImageCapture.OutputFileOptions.Builder(outputFile).build()
  imageCapture.takePicture(
    options,
    ContextCompat.getMainExecutor(context),
    object : ImageCapture.OnImageSavedCallback {
      override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
        onSuccess()
      }

      override fun onError(exception: ImageCaptureException) {
        if (outputFile.exists()) outputFile.delete()
        onError(exception.message ?: "Failed to save snapshot.")
      }
    },
  )
}
