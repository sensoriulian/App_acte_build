package ro.sensoriulian.expirari.ocr

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import ro.sensoriulian.expirari.R
import ro.sensoriulian.expirari.ui.theme.AppColors
import ro.sensoriulian.expirari.util.Dates
import java.time.LocalDate

/** Scanare offline (CameraX + ML Kit on-device) a datei de expirare. */
@Composable
fun ScanScreen(onBack: () -> Unit, onDateChosen: (Long) -> Unit, onManual: () -> Unit) {
    val ctx = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { hasPermission = it }
    LaunchedEffect(Unit) {
        if (!hasPermission) permLauncher.launch(Manifest.permission.CAMERA)
    }

    val camController = remember {
        LifecycleCameraController(ctx).apply { setEnabledUseCases(CameraController.IMAGE_CAPTURE) }
    }
    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    DisposableEffect(Unit) { onDispose { recognizer.close() } }
    DisposableEffect(lifecycleOwner, hasPermission) {
        if (hasPermission) camController.bindToLifecycle(lifecycleOwner)
        onDispose { camController.unbind() }
    }

    var busy by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<LocalDate>?>(null) }
    var selected by remember { mutableStateOf<LocalDate?>(null) }
    var failed by remember { mutableStateOf(false) }

    fun capture() {
        if (busy) return
        busy = true
        camController.takePicture(
            ContextCompat.getMainExecutor(ctx),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    val rotation = image.imageInfo.rotationDegrees
                    val bitmap = image.toBitmap()
                    image.close()
                    recognizer.process(InputImage.fromBitmap(bitmap, rotation))
                        .addOnSuccessListener { text ->
                            val dates = DateParser.findDates(text.text)
                            results = dates
                            selected = DateParser.pickBest(dates)
                            busy = false
                        }
                        .addOnFailureListener {
                            failed = true
                            busy = false
                        }
                }

                override fun onError(exception: ImageCaptureException) {
                    failed = true
                    busy = false
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (hasPermission) {
            AndroidView(
                factory = { c ->
                    PreviewView(c).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                        controller = camController
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            // Chenar de ghidare (format card ID-1)
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.88f)
                    .aspectRatio(1.586f)
                    .border(2.dp, AppColors.Cyan, RoundedCornerShape(16.dp))
            )
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(stringResource(R.string.camera_permission_needed), color = Color.White)
                Button(onClick = { permLauncher.launch(Manifest.permission.CAMERA) }) {
                    Text(stringResource(R.string.grant_permission))
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopStart)
                .background(Color.Black.copy(alpha = 0.45f))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = Color.White)
            }
            Text(
                stringResource(R.string.scan_hint),
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
        }

        if (hasPermission) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(AppColors.Cyan)
                        .clickable(enabled = !busy) { capture() },
                    contentAlignment = Alignment.Center
                ) {
                    if (busy) {
                        CircularProgressIndicator(color = AppColors.OnCyan, modifier = Modifier.size(32.dp))
                    } else {
                        Icon(Icons.Filled.CameraAlt, contentDescription = stringResource(R.string.scan), tint = AppColors.OnCyan)
                    }
                }
                TextButton(onClick = onManual) {
                    Text(stringResource(R.string.enter_manually), color = Color.White)
                }
            }
        }
    }

    results?.let { list ->
        AlertDialog(
            onDismissRequest = { results = null },
            title = { Text(stringResource(if (list.isEmpty()) R.string.scan_none_title else R.string.scan_found_title)) },
            text = {
                if (list.isEmpty()) {
                    Text(stringResource(R.string.scan_none_text))
                } else {
                    Column {
                        Text(stringResource(R.string.scan_found_text), style = MaterialTheme.typography.bodySmall)
                        list.sortedDescending().forEach { d ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selected = d },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected == d,
                                    onClick = { selected = d },
                                    colors = RadioButtonDefaults.colors(selectedColor = AppColors.Cyan)
                                )
                                Text(
                                    Dates.format(d),
                                    fontWeight = if (selected == d) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (list.isEmpty()) {
                    TextButton(onClick = { results = null }) { Text(stringResource(R.string.retry)) }
                } else {
                    Button(
                        onClick = {
                            val d = selected ?: return@Button
                            results = null
                            onDateChosen(Dates.toMillis(d))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan, contentColor = AppColors.OnCyan)
                    ) { Text(stringResource(R.string.use_date)) }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    results = null
                    if (list.isEmpty()) onManual()
                }) { Text(stringResource(if (list.isEmpty()) R.string.enter_manually else R.string.retry)) }
            }
        )
    }

    if (failed) {
        AlertDialog(
            onDismissRequest = { failed = false },
            title = { Text(stringResource(R.string.scan_error)) },
            confirmButton = { TextButton(onClick = { failed = false }) { Text(stringResource(R.string.ok)) } }
        )
    }
}
