package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CreationType
import com.example.viewmodel.CineSparkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoStudioScreen(viewModel: CineSparkViewModel) {
    val adjustment by viewModel.photoAdjustment.collectAsState()
    val isBgRemoved by viewModel.isBackgroundRemoved.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val generationProgress by viewModel.generationProgress.collectAsState()

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var photoPrompt by remember { mutableStateOf("") }
    var activeToolTab by remember { mutableStateOf(0) } // 0=Adjust, 1=Filters, 2=Layers/Text, 3=AI Tools
    var exportNotice by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            exportNotice = "Loaded photo from device gallery."
        }
    }

    // Build real ColorMatrix combining brightness, contrast, saturation, warmth, and preset filter
    val colorMatrix = remember(adjustment) {
        val matrix = ColorMatrix()
        matrix.setToSaturation(
            when (adjustment.filter) {
                "B&W Noir" -> 0f
                "Vivid" -> (adjustment.saturation * 1.35f).coerceIn(0f, 2f)
                else -> adjustment.saturation
            }
        )
        val c = adjustment.contrast
        val b = adjustment.brightness * 120f
        val rWarm = adjustment.warmth * 35f
        val bWarm = -adjustment.warmth * 35f
        val t = (1f - c) / 2f * 255f
        val filterTint = when (adjustment.filter) {
            "Teal & Orange" -> floatArrayOf(1.1f, 0f, 0f, 0f, 10f, 0f, 1.0f, 0f, 0f, 0f, 0f, 0f, 1.15f, 0f, 8f, 0f, 0f, 0f, 1f, 0f)
            "Vintage Sepia" -> floatArrayOf(1.12f, 0f, 0f, 0f, 22f, 0f, 1.02f, 0f, 0f, 10f, 0f, 0f, 0.85f, 0f, -10f, 0f, 0f, 0f, 1f, 0f)
            else -> floatArrayOf(1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f)
        }
        val toneMatrix = ColorMatrix(
            floatArrayOf(
                c * filterTint[0], 0f, 0f, 0f, t + b + rWarm + filterTint[4],
                0f, c * filterTint[6], 0f, 0f, t + b + filterTint[9],
                0f, 0f, c * filterTint[12], 0f, t + b + bWarm + filterTint[14],
                0f, 0f, 0f, 1f, 0f
            )
        )
        matrix.timesAssign(toneMatrix)
        matrix
    }

    val scrollState = rememberScrollState()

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
                        text = "AI Photo & Pro Editor",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Live ColorMatrix, Layers, Typography & AI Studio",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilledTonalIconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("pick_photo_button")
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = "Pick Photo")
                }
                FilledTonalIconButton(
                    onClick = {
                        viewModel.resetPhotoAdjustments()
                        exportNotice = "Reset all photo adjustments."
                    }
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset")
                }
            }
        }

        // Photo Canvas Preview with real ColorMatrix, Rotation, Flip, and Text Overlay
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                AsyncImage(
                    model = selectedImageUri ?: "https://images.unsplash.com/photo-1503376780353-7e6692767b70?q=80&w=1000&auto=format&fit=crop",
                    contentDescription = "Photo Canvas",
                    contentScale = ContentScale.Crop,
                    colorFilter = ColorFilter.colorMatrix(colorMatrix),
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationZ = adjustment.rotationDeg
                            scaleX = if (adjustment.flipHorizontal) -1f else 1f
                        }
                )

                if (adjustment.overlayText.isNotBlank()) {
                    Text(
                        text = adjustment.overlayText,
                        fontSize = adjustment.overlayTextSizeSp.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                if (isBgRemoved) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.72f),
                        modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                    ) {
                        Text(
                            text = "Mask Layer Active (Cloud segmentation API required for alpha cutout)",
                            color = Color(0xFF34D399),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)
                ) {
                    Text(
                        text = "${adjustment.filter} • ${adjustment.rotationDeg.toInt()}°",
                        fontSize = 10.sp,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Editor Mode Tabs
        val tabs = listOf("Adjust", "Filters", "Layers & Text", "AI Generate")
        ScrollableTabRow(
            selectedTabIndex = activeToolTab,
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 4.dp,
            divider = {}
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = activeToolTab == idx,
                    onClick = { activeToolTab = idx },
                    text = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeToolTab) {
                    0 -> { // Real-time ColorMatrix & Transform Adjustments
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.updatePhotoAdjustment { it.copy(rotationDeg = (it.rotationDeg + 90f) % 360f) }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Rotate 90°", fontSize = 11.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.updatePhotoAdjustment { it.copy(flipHorizontal = !it.flipHorizontal) }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Flip H", fontSize = 11.sp)
                            }
                        }

                        AdjustmentSlider("Brightness", adjustment.brightness, -0.8f..0.8f) { v ->
                            viewModel.updatePhotoAdjustment { it.copy(brightness = v) }
                        }
                        AdjustmentSlider("Contrast", adjustment.contrast, 0.5f..2.0f) { v ->
                            viewModel.updatePhotoAdjustment { it.copy(contrast = v) }
                        }
                        AdjustmentSlider("Saturation", adjustment.saturation, 0f..2.0f) { v ->
                            viewModel.updatePhotoAdjustment { it.copy(saturation = v) }
                        }
                        AdjustmentSlider("Warmth / Temp", adjustment.warmth, -1f..1f) { v ->
                            viewModel.updatePhotoAdjustment { it.copy(warmth = v) }
                        }
                    }

                    1 -> { // Filter Presets
                        Text("Cinematic Filter Presets", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Original", "Teal & Orange", "B&W Noir", "Vintage Sepia", "Vivid").forEach { preset ->
                                FilterChip(
                                    selected = adjustment.filter == preset,
                                    onClick = { viewModel.updatePhotoAdjustment { it.copy(filter = preset) } },
                                    label = { Text(preset, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    2 -> { // Layers, Masking & Typography
                        Text("Typography & Layer Mask", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = adjustment.overlayText,
                            onValueChange = { txt -> viewModel.updatePhotoAdjustment { it.copy(overlayText = txt) } },
                            label = { Text("Overlay Text Layer") },
                            placeholder = { Text("Enter poster title or watermark...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        AdjustmentSlider("Text Size (${adjustment.overlayTextSizeSp.toInt()}sp)", adjustment.overlayTextSizeSp, 14f..42f) { v ->
                            viewModel.updatePhotoAdjustment { it.copy(overlayTextSizeSp = v) }
                        }
                        Button(
                            onClick = { viewModel.toggleBackgroundRemoval() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isBgRemoved) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AutoFixNormal, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isBgRemoved) "Disable BG Mask Preview" else "Preview AI Background Mask")
                        }
                    }

                    3 -> { // AI Image Studio
                        if (!viewModel.isAiCloudConnected) {
                            Text(
                                text = viewModel.aiStatusNotice,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        OutlinedTextField(
                            value = photoPrompt,
                            onValueChange = { photoPrompt = it },
                            label = { Text("Text-to-Image / Inpainting Prompt") },
                            placeholder = { Text("E.g., Product photography of matte smartwatch on obsidian slate, 4K") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Button(
                            onClick = {
                                viewModel.startAiGeneration(
                                    title = photoPrompt.take(30).ifBlank { "AI Studio Photo" },
                                    prompt = photoPrompt.ifBlank { "Studio portrait lighting concept" },
                                    type = CreationType.AI_PHOTO,
                                    resolution = "4K RAW"
                                )
                            },
                            enabled = !isGenerating,
                            modifier = Modifier.fillMaxWidth().height(46.dp).testTag("photo_generate_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isGenerating) "Preparing ${(generationProgress * 100).toInt()}%..." else "Generate AI Image Plan")
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                Button(
                    onClick = {
                        viewModel.startAiGeneration(
                            title = "Edited Photo (${adjustment.filter})",
                            prompt = "Exported photo edit • Filter: ${adjustment.filter}, Brightness: ${"%.2f".format(adjustment.brightness)}, Contrast: ${"%.2f".format(adjustment.contrast)}",
                            type = CreationType.AI_PHOTO,
                            resolution = "PNG / High Res"
                        )
                        exportNotice = "Saved edited snapshot to My Projects."
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp).testTag("save_photo_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Save Edit to Projects", fontWeight = FontWeight.Bold)
                }

                exportNotice?.let { msg ->
                    Text(text = msg, fontSize = 11.sp, color = MaterialTheme.colorScheme.tertiary)
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun AdjustmentSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onValueChange: (Float) -> Unit) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = "%.2f".format(value), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = range)
    }
}
