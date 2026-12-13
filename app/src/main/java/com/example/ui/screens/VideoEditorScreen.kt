package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.CineSparkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoEditorScreen(viewModel: CineSparkViewModel) {
    val clips by viewModel.videoClips.collectAsState()
    val selectedClipId by viewModel.selectedClipId.collectAsState()
    val isExporting by viewModel.isExporting.collectAsState()
    val exportProgress by viewModel.exportProgress.collectAsState()
    val lastExportMessage by viewModel.lastExportMessage.collectAsState()

    var showExportDialog by remember { mutableStateOf(false) }
    var selectedExportRes by remember { mutableStateOf("1080p Full HD") }
    var selectedAspect by remember { mutableStateOf("16:9") }
    var timelineZoom by remember { mutableStateOf(1.0f) }
    var isPlaying by remember { mutableStateOf(false) }
    var autoCaptionsEnabled by remember { mutableStateOf(true) }
    var importedVideoUri by remember { mutableStateOf<Uri?>(null) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            importedVideoUri = uri
            viewModel.addClip(
                title = "Imported Clip (${uri.lastPathSegment?.takeLast(12) ?: "Video"})",
                duration = 6f,
                track = 0,
                color = Color(0xFF06B6D4)
            )
        }
    }

    val selectedClip = clips.find { it.id == selectedClipId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = { viewModel.navigateBack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text(
                        text = "Pro Video Editor",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${clips.size} clips • Aspect $selectedAspect • Zoom ${"%.1f".format(timelineZoom)}x",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.undoVideoEdit() }) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                }
                IconButton(onClick = { viewModel.redoVideoEdit() }) {
                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                }
                Button(
                    onClick = { showExportDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(38.dp).testTag("export_video_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Export", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Live Preview Monitor
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().height(175.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play/Pause",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(
                        text = selectedClip?.title ?: "Select a clip on the timeline",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = buildString {
                            append("LUT: ${selectedClip?.filterName ?: "Normal"} • ${selectedClip?.speed ?: 1f}x")
                            if (selectedClip?.isReversed == true) append(" • Reversed")
                            if (selectedClip?.hasChromaKey == true) append(" • Chroma Key")
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (autoCaptionsEnabled) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Black.copy(alpha = 0.7f),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        Text(
                            text = "[Auto Caption] Cinematic sequence synchronized",
                            fontSize = 10.sp,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Quick Toolbar (Import, Split, Speed, LUT, Reverse, Chroma, Captions, Delete)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = {
                    videoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                },
                label = { Text("Import Video", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            AssistChip(
                onClick = { viewModel.addClip("Audio Track Stem", 8f, 1, Color(0xFFF59E0B)) },
                label = { Text("+ Audio Track", fontSize = 11.sp) }
            )
            AssistChip(
                onClick = { selectedClip?.let { viewModel.splitClip(it.id) } },
                label = { Text("Split", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.ContentCut, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            AssistChip(
                onClick = {
                    selectedClip?.let {
                        val nextSpeed = when (it.speed) {
                            0.5f -> 1.0f
                            1.0f -> 2.0f
                            else -> 0.5f
                        }
                        viewModel.updateClipSpeed(it.id, nextSpeed)
                    }
                },
                label = { Text("Speed", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            AssistChip(
                onClick = {
                    selectedClip?.let {
                        val nextLut = when (it.filterName) {
                            "Normal" -> "Cinematic Teal"
                            "Cinematic Teal" -> "Moody Noir"
                            "Moody Noir" -> "Golden Hour"
                            else -> "Normal"
                        }
                        viewModel.updateClipFilter(it.id, nextLut)
                    }
                },
                label = { Text("Color LUT", fontSize = 11.sp) },
                leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            AssistChip(
                onClick = { selectedClip?.let { viewModel.toggleClipReverse(it.id) } },
                label = { Text("Reverse", fontSize = 11.sp) }
            )
            AssistChip(
                onClick = { selectedClip?.let { viewModel.toggleClipChromaKey(it.id) } },
                label = { Text("Green Screen", fontSize = 11.sp) }
            )
            AssistChip(
                onClick = { autoCaptionsEnabled = !autoCaptionsEnabled },
                label = { Text(if (autoCaptionsEnabled) "Captions ON" else "Captions OFF", fontSize = 11.sp) }
            )
            AssistChip(
                onClick = { selectedClip?.let { viewModel.removeClip(it.id) } },
                label = { Text("Delete", fontSize = 11.sp) }
            )
        }

        // Timeline Zoom & Aspect Ratio Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Zoom", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(
                value = timelineZoom,
                onValueChange = { timelineZoom = it },
                valueRange = 0.5f..2.5f,
                modifier = Modifier.weight(1f)
            )
            listOf("16:9", "9:16", "1:1").forEach { ratio ->
                FilterChip(
                    selected = selectedAspect == ratio,
                    onClick = { selectedAspect = ratio },
                    label = { Text(ratio, fontSize = 10.sp) }
                )
            }
        }

        lastExportMessage?.let { msg ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.fillMaxWidth().clickable { viewModel.clearExportMessage() }
            ) {
                Text(
                    text = msg,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        // Multi-layer Timeline Clips
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(clips, key = { it.id }) { clip ->
                    val isSelected = clip.id == selectedClipId
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) clip.color.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectClip(clip.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(clip.color)
                                )
                                Column {
                                    Text(text = clip.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text(
                                        text = "Track ${clip.trackIndex + 1} • ${clip.durationSec}s • ${clip.speed}x • ${clip.filterName}",
                                        fontSize = 10.sp,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("Export Timeline Project") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Aspect Ratio: $selectedAspect • Format: MP4", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    listOf(
                        "720p HD",
                        "1080p Full HD",
                        "2K QHD",
                        "4K Ultra HD (Device/Cloud)",
                        "8K Master (Cloud GPU Required)"
                    ).forEach { res ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { selectedExportRes = res },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(res, fontSize = 13.sp)
                            RadioButton(selected = selectedExportRes == res, onClick = { selectedExportRes = res })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    showExportDialog = false
                    viewModel.startExport(selectedExportRes, "MP4 ($selectedAspect)")
                }) {
                    Text("Start Export")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (isExporting) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Exporting $selectedExportRes") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LinearProgressIndicator(progress = { exportProgress }, modifier = Modifier.fillMaxWidth())
                    Text("Assembling ${clips.size} timeline clips (${(exportProgress * 100).toInt()}%)...", fontSize = 12.sp)
                }
            },
            confirmButton = {}
        )
    }
}
