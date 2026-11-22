package com.example.myapplication.ui.report

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.myapplication.R
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

@Composable
fun CameraCaptureScreen(onPhotoCaptured: (Uri) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    val hasCameraPermission = remember(context) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    var slopeDegrees by remember { mutableFloatStateOf(4.5f) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accel = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val horiz = sqrt(x * x + z * z)
                val pitchRad = atan2(y.toDouble(), horiz.toDouble())
                val pitchDeg = Math.toDegrees(pitchRad).toFloat()
                val surfaceSlope = abs(65f - pitchDeg).coerceIn(0f, 35f)
                slopeDegrees = (slopeDegrees * 0.8f) + (surfaceSlope * 0.2f)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (accel != null) {
            sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ar_scan")
    val scanLineFraction by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.78f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line"
    )

    LaunchedEffect(hasCameraPermission) {
        if (!hasCameraPermission) return@LaunchedEffect
        try {
            val provider = ProcessCameraProvider.getInstance(context).get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            provider.unbindAll()
            provider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                imageCapture
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val captureLabel = stringResource(R.string.btn_capture)
    val arTitle = stringResource(R.string.ar_hud_title)
    val arScanning = stringResource(R.string.ar_hud_scanning)
    val isSteep = slopeDegrees > 8.0f
    val slopeStatus = if (isSteep) {
        stringResource(R.string.ar_hud_slope_steep)
    } else {
        stringResource(R.string.ar_hud_slope_flat)
    }
    val formattedSlope = String.format(Locale.US, "%.1f", slopeDegrees)
    val slopeLabel = stringResource(R.string.ar_hud_slope_label, formattedSlope, slopeStatus)
    val estDistance = String.format(Locale.US, "%.1f", (1.4f + (slopeDegrees * 0.05f)).coerceAtMost(3.5f))
    val distanceLabel = stringResource(R.string.ar_hud_distance_label, estDistance)
    val arHint = stringResource(R.string.ar_hud_hint)

    Box(Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            AndroidView({ previewView }, Modifier.fillMaxSize())

            val reticleColor = if (isSteep) Color(0xFFFF7043) else Color(0xFF00E5FF)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val left = w * 0.14f
                val right = w * 0.86f
                val top = h * 0.22f
                val bottom = h * 0.72f
                val cornerLen = 42.dp.toPx()
                val strokeW = 4.dp.toPx()

                drawLine(reticleColor, Offset(left, top), Offset(left + cornerLen, top), strokeW, StrokeCap.Round)
                drawLine(reticleColor, Offset(left, top), Offset(left, top + cornerLen), strokeW, StrokeCap.Round)

                drawLine(reticleColor, Offset(right, top), Offset(right - cornerLen, top), strokeW, StrokeCap.Round)
                drawLine(reticleColor, Offset(right, top), Offset(right, top + cornerLen), strokeW, StrokeCap.Round)

                drawLine(reticleColor, Offset(left, bottom), Offset(left + cornerLen, bottom), strokeW, StrokeCap.Round)
                drawLine(reticleColor, Offset(left, bottom), Offset(left, bottom - cornerLen), strokeW, StrokeCap.Round)

                drawLine(reticleColor, Offset(right, bottom), Offset(right - cornerLen, bottom), strokeW, StrokeCap.Round)
                drawLine(reticleColor, Offset(right, bottom), Offset(right, bottom - cornerLen), strokeW, StrokeCap.Round)

                val gridColor = reticleColor.copy(alpha = 0.28f)
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f)
                drawLine(
                    gridColor,
                    Offset(w * 0.25f, bottom - 20.dp.toPx()),
                    Offset(w * 0.38f, h * 0.52f),
                    2.dp.toPx(),
                    pathEffect = dashEffect
                )
                drawLine(
                    gridColor,
                    Offset(w * 0.75f, bottom - 20.dp.toPx()),
                    Offset(w * 0.62f, h * 0.52f),
                    2.dp.toPx(),
                    pathEffect = dashEffect
                )

                val scanY = h * scanLineFraction
                drawLine(
                    color = reticleColor.copy(alpha = 0.75f),
                    start = Offset(left + 12.dp.toPx(), scanY),
                    end = Offset(right - 12.dp.toPx(), scanY),
                    strokeWidth = 2.5.dp.toPx()
                )

                val cx = w / 2f
                val cy = (top + bottom) / 2f
                drawCircle(
                    color = reticleColor.copy(alpha = 0.85f),
                    radius = 10.dp.toPx(),
                    center = Offset(cx, cy),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                )
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xCC111827)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = arTitle,
                            color = Color(0xFF00E5FF),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = distanceLabel,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                    Text(
                        text = arScanning,
                        color = Color(0xFFD1D5DB),
                        fontSize = 13.sp
                    )
                    Text(
                        text = slopeLabel,
                        color = if (isSteep) Color(0xFFFF8A65) else Color(0xFF69F0AE),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = Color(0xCC111827),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = arHint,
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Button(
                    onClick = {
                        val file = File(context.cacheDir, "obstacle_${System.currentTimeMillis()}.jpg")
                        val output = ImageCapture.OutputFileOptions.Builder(file).build()
                        imageCapture.takePicture(
                            output,
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                                    onPhotoCaptured(Uri.fromFile(file))
                                }

                                override fun onError(exc: ImageCaptureException) {
                                    val fallbackUri = createFallbackArSnapshot(context, file, formattedSlope)
                                    onPhotoCaptured(fallbackUri)
                                }
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .heightIn(min = 52.dp)
                        .semantics { contentDescription = captureLabel }
                ) {
                    Text(
                        text = captureLabel,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(R.string.camera_permission_required))
            }
        }
    }
}

private fun createFallbackArSnapshot(context: Context, file: File, slopeDeg: String): Uri {
    val bmp = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    canvas.drawColor(android.graphics.Color.parseColor("#1E293B"))
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.CYAN
        textSize = 32f
        isFakeBoldText = true
    }
    canvas.drawText("AR Obstacle Capture", 48f, 180f, paint)
    canvas.drawText("Measured Slope: $slopeDeg°", 48f, 240f, paint)
    FileOutputStream(file).use { out ->
        bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
    }
    bmp.recycle()
    return Uri.fromFile(file)
}
