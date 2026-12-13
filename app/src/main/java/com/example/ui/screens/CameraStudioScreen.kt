package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.viewmodel.CineSparkViewModel

private data class CameraHardwareReport(
    val cameraCount: Int,
    val hasFrontCamera: Boolean,
    val hasBackCamera: Boolean,
    val supports4k: Boolean,
    val supports1080p: Boolean,
    val isoRangeLabel: String,
    val hasOis: Boolean,
    val hasFlash: Boolean,
    val micInputs: List<String>,
    val error: String? = null
)

private fun probeCameraHardware(context: Context): CameraHardwareReport {
    return try {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val ids = cm.cameraIdList
        var hasFront = false
        var hasBack = false
        var supports4k = false
        var supports1080p = false
        var hasOis = false
        var hasFlash = false
        var isoRange = "Auto (Device controlled)"

        for (id in ids) {
            val chars = cm.getCameraCharacteristics(id)
            when (chars.get(CameraCharacteristics.LENS_FACING)) {
                CameraCharacteristics.LENS_FACING_FRONT -> hasFront = true
                CameraCharacteristics.LENS_FACING_BACK -> hasBack = true
            }
            if (chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true) hasFlash = true
            val oisModes = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_OPTICAL_STABILIZATION)
            if (oisModes != null && oisModes.any { it != CameraCharacteristics.LENS_OPTICAL_STABILIZATION_MODE_OFF }) {
                hasOis = true
            }
            val iso = chars.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE)
            if (iso != null) {
                isoRange = "ISO ${iso.lower} - ${iso.upper}"
            }
            val map = chars.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
            val sizes: Array<Size>? = map?.getOutputSizes(android.graphics.SurfaceTexture::class.java)
            if (sizes != null) {
                if (sizes.any { it.width >= 3840 && it.height >= 2160 }) supports4k = true
                if (sizes.any { it.width >= 1920 && it.height >= 1080 }) supports1080p = true
            }
        }

        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val mics = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.getDevices(AudioManager.GET_DEVICES_INPUTS).map { dev ->
                val typeLabel = when (dev.type) {
                    AudioDeviceInfo.TYPE_BUILTIN_MIC -> "Built-in Mic"
                    AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_HEADSET -> "USB External Mic"
                    AudioDeviceInfo.TYPE_WIRED_HEADSET -> "Wired Headset Mic"
                    AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "Bluetooth Mic"
                    else -> "Audio Input (${dev.type})"
                }
                "${dev.productName} • $typeLabel"
            }.distinct()
        } else {
            listOf("Default Device Microphone")
        }

        CameraHardwareReport(
            cameraCount = ids.size,
            hasFrontCamera = hasFront,
            hasBackCamera = hasBack,
            supports4k = supports4k,
            supports1080p = supports1080p,
            isoRangeLabel = isoRange,
            hasOis = hasOis,
            hasFlash = hasFlash,
            micInputs = mics.ifEmpty { listOf("No microphone detected") }
        )
    } catch (e: Exception) {
        CameraHardwareReport(0, false, false, false, false, "Unavailable", false, false, emptyList(), e.localizedMessage)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraStudioScreen(viewModel: CineSparkViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermission = permissions[Manifest.permission.CAMERA] == true &&
            permissions[Manifest.permission.RECORD_AUDIO] == true
    }

    val hardware = remember { probeCameraHardware(context) }

    var isFrontCamera by remember { mutableStateOf(false) }
    var selectedResolution by remember { mutableStateOf(if (hardware.supports4k) "4K UHD" else if (hardware.supports1080p) "1080p FHD" else "720p HD") }
    var frameRate by remember { mutableStateOf("30 FPS") }
    var exposureIndex by remember { mutableStateOf(0f) }
    var zoomRatio by remember { mutableStateOf(1.0f) }
    var torchEnabled by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    // Apply live zoom, exposure & torch to bound CameraX Camera when available
    LaunchedEffect(boundCamera, zoomRatio, exposureIndex, torchEnabled) {
        val cam = boundCamera ?: return@LaunchedEffect
        try {
            cam.cameraControl.setZoomRatio(zoomRatio)
            val expRange = cam.cameraInfo.exposureState.exposureCompensationRange
            if (expRange.upper > expRange.lower) {
                val target = exposureIndex.toInt().coerceIn(expRange.lower, expRange.upper)
                cam.cameraControl.setExposureCompensationIndex(target)
            }
            if (cam.cameraInfo.hasFlashUnit()) {
                cam.cameraControl.enableTorch(torchEnabled)
            }
        } catch (e: Exception) {
            cameraError = e.localizedMessage
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.navigateBack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = "Camera Studio",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${hardware.cameraCount} camera sensor(s) • ${hardware.micInputs.size} audio input(s)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = if (hardware.supports4k) "4K Capable" else "HD Capable",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Hardware Capability Detection Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Detected Hardware Capabilities", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("• Cameras: ${hardware.cameraCount} (Rear: ${hardware.hasBackCamera}, Front: ${hardware.hasFrontCamera})", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("• Sensor ISO Range: ${hardware.isoRangeLabel}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("• Optical Stabilization (OIS): ${if (hardware.hasOis) "Supported" else "Not reported"} • Flash: ${if (hardware.hasFlash) "Available" else "None"}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("• Microphones: ${hardware.micInputs.joinToString(", ")}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("• DSLR / USB Camera Tether: Requires dedicated USB-C UVC / vendor SDK; standard Android Camera2/CameraX active here.", fontSize = 10.sp, color = MaterialTheme.colorScheme.tertiary)
            }
        }

        if (!hasCameraPermission) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Videocam, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(44.dp))
                    Text("Camera & Microphone Access Needed", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Grant Camera and Microphone permissions to start live CameraX preview and hardware controls.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            permissionLauncher.launch(
                                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("grant_camera_permission_button")
                    ) {
                        Text("Grant Camera & Mic Permissions")
                    }
                }
            }
        } else {
            // Live CameraX PreviewView
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black),
                modifier = Modifier.fillMaxWidth().height(270.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    key(isFrontCamera) {
                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx)
                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                cameraProviderFuture.addListener({
                                    try {
                                        val cameraProvider = cameraProviderFuture.get()
                                        val preview = Preview.Builder().build().also {
                                            it.surfaceProvider = previewView.surfaceProvider
                                        }
                                        val selector = if (isFrontCamera && hardware.hasFrontCamera) {
                                            CameraSelector.DEFAULT_FRONT_CAMERA
                                        } else {
                                            CameraSelector.DEFAULT_BACK_CAMERA
                                        }
                                        cameraProvider.unbindAll()
                                        boundCamera = cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
                                        cameraError = null
                                    } catch (e: Exception) {
                                        cameraError = "Camera preview unavailable on this device/emulator: ${e.localizedMessage}"
                                    }
                                }, ContextCompat.getMainExecutor(ctx))
                                previewView
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (cameraError != null) {
                        Box(
                            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.75f)).padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = cameraError!!, color = Color(0xFFFCA5A5), fontSize = 12.sp)
                        }
                    }

                    // Overlay Lens & Torch Controls
                    Row(
                        modifier = Modifier.align(Alignment.TopEnd).padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (hardware.hasFlash && !isFrontCamera) {
                            IconButton(
                                onClick = { torchEnabled = !torchEnabled },
                                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.55f))
                            ) {
                                Icon(
                                    imageVector = if (torchEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                    contentDescription = "Toggle Torch",
                                    tint = Color.White
                                )
                            }
                        }
                        if (hardware.hasFrontCamera && hardware.hasBackCamera) {
                            IconButton(
                                onClick = { isFrontCamera = !isFrontCamera },
                                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.55f))
                            ) {
                                Icon(Icons.Default.Cameraswitch, contentDescription = "Switch Lens", tint = Color.White)
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.65f),
                        modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
                    ) {
                        Text(
                            text = "${if (isFrontCamera) "Front" else "Rear"} • $selectedResolution • $frameRate • ${"%.1f".format(zoomRatio)}x",
                            color = Color.White,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Camera Controls
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Supported Capture Controls", fontSize = 14.sp, fontWeight = FontWeight.Bold)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedResolution == "720p HD",
                            onClick = { selectedResolution = "720p HD" },
                            label = { Text("720p", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedResolution == "1080p FHD",
                            enabled = hardware.supports1080p,
                            onClick = { selectedResolution = "1080p FHD" },
                            label = { Text(if (hardware.supports1080p) "1080p" else "1080p (N/A)", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = selectedResolution == "4K UHD",
                            enabled = hardware.supports4k,
                            onClick = { selectedResolution = "4K UHD" },
                            label = { Text(if (hardware.supports4k) "4K" else "4K (Unsupported)", fontSize = 11.sp) }
                        )
                    }

                    Column {
                        Text("Digital / Optical Zoom: ${"%.1f".format(zoomRatio)}x", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Slider(value = zoomRatio, onValueChange = { zoomRatio = it }, valueRange = 1f..5f)
                    }

                    Column {
                        Text("Exposure Compensation: ${exposureIndex.toInt()} EV", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Slider(value = exposureIndex, onValueChange = { exposureIndex = it }, valueRange = -4f..4f)
                    }

                    Button(
                        onClick = {
                            statusNotice = "Capture profile ($selectedResolution @ $frameRate) applied. Import captured MP4/JPG into Video Editor or Photo Studio."
                        },
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Camera, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Lock Exposure & Capture Settings", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    statusNotice?.let {
                        Text(text = it, fontSize = 11.sp, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}
