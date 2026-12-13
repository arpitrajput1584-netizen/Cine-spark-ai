package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CreationType
import com.example.viewmodel.CineSparkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorToolsScreen(viewModel: CineSparkViewModel) {
    val workflows by viewModel.workflows.collectAsState()
    val safetyWarning by viewModel.safetyWarningMessage.collectAsState()

    var toolType by remember { mutableStateOf("YouTube Thumbnail") }
    var prompt by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    val templatePacks = remember {
        listOf(
            "Tech Review High-CTR" to "Bold 3D product render with crisp rim lighting and clean title negative space",
            "Podcast Reel Hook" to "Dynamic 9:16 framing with animated caption safe zone and warm studio bokeh",
            "Documentary Script" to "3-act visual storytelling outline with B-roll cues and narrator timestamps"
        )
    }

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
                IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("creator_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text("Creator Tools & Marketplace", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.tertiaryContainer) {
                Text("Templates", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Creator Asset Generator", fontSize = 14.sp, fontWeight = FontWeight.Bold)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("YouTube Thumbnail", "Shorts/Reels", "Script Writer").forEach { tool ->
                        FilterChip(selected = toolType == tool, onClick = { toolType = tool }, label = { Text(tool, fontSize = 10.sp) })
                    }
                }

                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = { Text("Enter video title or topic...") },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    shape = RoundedCornerShape(10.dp)
                )

                Button(
                    onClick = {
                        viewModel.startAiGeneration(
                            title = "$toolType Asset",
                            prompt = prompt.ifBlank { "Creator asset plan for $toolType." },
                            type = CreationType.AI_PHOTO,
                            resolution = "1080p HD"
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Generate $toolType Plan", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Prompt & Template Marketplace
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Creator Prompt Marketplace", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                templatePacks.forEach { (name, templatePrompt) ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text(templatePrompt, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        }
                        TextButton(onClick = { prompt = templatePrompt }) {
                            Text("Use", fontSize = 11.sp)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                }
            }
        }

        // Workflow Automation Rules
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Workflow Automations", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                workflows.forEach { rule ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rule.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("${rule.trigger} -> ${rule.action}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Last run: ${rule.lastRun}", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            Switch(checked = rule.isEnabled, onCheckedChange = { viewModel.toggleWorkflow(rule.id) })
                        }
                        OutlinedButton(
                            enabled = rule.isEnabled,
                            onClick = { viewModel.runWorkflowNow(rule.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Run Workflow Now", fontSize = 11.sp)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    }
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
