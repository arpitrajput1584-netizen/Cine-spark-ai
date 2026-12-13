package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreationType
import com.example.viewmodel.CineSparkViewModel
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreeDStudioScreen(viewModel: CineSparkViewModel) {
    var prompt by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("3D Character") }
    var lightingMode by remember { mutableStateOf("Cinematic Studio") }
    var materialMode by remember { mutableStateOf("PBR Metallic") }
    var exportFormat by remember { mutableStateOf("GLB / glTF") }
    var yaw by remember { mutableFloatStateOf(0.55f) }
    var pitch by remember { mutableFloatStateOf(0.45f) }
    var meshScale by remember { mutableFloatStateOf(1.0f) }

    val safetyWarning by viewModel.safetyWarningMessage.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("threed_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text("3D & Animation Studio", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Text("Touch Orbit", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }

        // Interactive Touch-Orbit 3D Wireframe Viewport
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A0F1E)),
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        yaw += dragAmount.x * 0.01f
                        pitch += dragAmount.y * 0.01f
                    }
                }
                .testTag("threed_viewport_canvas")
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val wireColor = when (lightingMode) {
                    "Neon Cyber" -> Color(0xFF06B6D4)
                    "Golden Sunset" -> Color(0xFFF59E0B)
                    else -> Color(0xFF818CF8)
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val baseRadius = minOf(size.width, size.height) * 0.25f * meshScale

                    // Floor perspective grid
                    for (g in -3..3) {
                        val offset = g * 34f
                        drawLine(
                            color = Color.White.copy(alpha = 0.08f),
                            start = Offset(cx - 140f, cy + 75f + offset * 0.18f),
                            end = Offset(cx + 140f, cy + 75f + offset * 0.18f),
                            strokeWidth = 1f
                        )
                    }

                    val vertices = listOf(
                        floatArrayOf(-1f, -1f, -1f),
                        floatArrayOf(1f, -1f, -1f),
                        floatArrayOf(1f, 1f, -1f),
                        floatArrayOf(-1f, 1f, -1f),
                        floatArrayOf(-1f, -1f, 1f),
                        floatArrayOf(1f, -1f, 1f),
                        floatArrayOf(1f, 1f, 1f),
                        floatArrayOf(-1f, 1f, 1f)
                    )

                    val cyCos = cos(yaw)
                    val cySin = sin(yaw)
                    val cpCos = cos(pitch)
                    val cpSin = sin(pitch)

                    val projected = vertices.map { v ->
                        val x1 = v[0] * cyCos - v[2] * cySin
                        val z1 = v[0] * cySin + v[2] * cyCos
                        val y2 = v[1] * cpCos - z1 * cpSin
                        val z2 = v[1] * cpSin + z1 * cpCos
                        val perspective = 3.2f / (3.2f - z2)
                        Offset(cx + x1 * baseRadius * perspective, cy + y2 * baseRadius * perspective)
                    }

                    val edges = listOf(
                        0 to 1, 1 to 2, 2 to 3, 3 to 0,
                        4 to 5, 5 to 6, 6 to 7, 7 to 4,
                        0 to 4, 1 to 5, 2 to 6, 3 to 7,
                        0 to 2, 4 to 6
                    )
                    edges.forEach { (a, b) ->
                        drawLine(
                            color = wireColor,
                            start = projected[a],
                            end = projected[b],
                            strokeWidth = 4f
                        )
                    }
                    projected.forEach { pt ->
                        drawCircle(color = Color.White, radius = 5f, center = pt)
                    }
                }

                Text(
                    text = "Drag to orbit • $selectedType • $materialMode",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(10.dp)
                )
            }
        }

        // Zoom Slider
        Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Viewport Scale (${String.format("%.1f", meshScale)}x)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Slider(value = meshScale, onValueChange = { meshScale = it }, valueRange = 0.6f..1.5f)
            }
        }

        // Configuration Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("3D Asset Specification & Pipeline", fontSize = 14.sp, fontWeight = FontWeight.Bold)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("3D Character", "3D Environment", "3D Product").forEach { type ->
                        FilterChip(selected = selectedType == type, onClick = { selectedType = type }, label = { Text(type, fontSize = 10.sp) })
                    }
                }

                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = { Text("Describe 3D mesh, rig, and textures...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                Text("Lighting & PBR Material", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Cinematic Studio", "Neon Cyber", "Golden Sunset").forEach { light ->
                        FilterChip(selected = lightingMode == light, onClick = { lightingMode = light }, label = { Text(light, fontSize = 10.sp) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("PBR Metallic", "Clay Sculpt", "Wireframe Rig").forEach { mat ->
                        FilterChip(selected = materialMode == mat, onClick = { materialMode = mat }, label = { Text(mat, fontSize = 10.sp) })
                    }
                }

                Text("Target 3D Format", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("GLB / glTF", "OBJ", "FBX").forEach { fmt ->
                        FilterChip(selected = exportFormat == fmt, onClick = { exportFormat = fmt }, label = { Text(fmt, fontSize = 10.sp) })
                    }
                }

                Text(viewModel.aiStatusNotice, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Button(
                    onClick = {
                        viewModel.startAiGeneration(
                            title = prompt.take(30).ifBlank { "$selectedType ($exportFormat)" },
                            prompt = prompt.ifBlank { "3D $selectedType with $materialMode and $lightingMode targeting $exportFormat." },
                            type = CreationType.THREE_D_ASSET,
                            resolution = exportFormat
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("generate_3d_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Create 3D Production Spec", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(modifier = Modifier.height(36.dp))
    }

    safetyWarning?.let { warning ->
        AlertDialog(
            onDismissRequest = { viewModel.clearSafetyWarning() },
            title = { Text("Content Safety Alert") },
            text = { Text(warning) },
            confirmButton = {
                Button(onClick = { viewModel.clearSafetyWarning() }) { Text("OK") }
            }
        )
    }
}
