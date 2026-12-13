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
fun SuperAssistantScreen(viewModel: CineSparkViewModel) {
    val lastAiResult by viewModel.lastAiResult.collectAsState()
    val safetyWarning by viewModel.safetyWarningMessage.collectAsState()

    var commandText by remember { mutableStateOf("") }
    var chatLog by remember {
        mutableStateOf(
            listOf(
                "AI Super Assistant ready. Describe your creative task or pick a studio workflow shortcut below."
            )
        )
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("assistant_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text("Master AI Creative Agent", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    text = if (viewModel.isAiCloudConnected) "Cloud AI" else "Preview Plan",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Transparent AI Provider Notice
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(viewModel.aiStatusNotice, fontSize = 11.sp, modifier = Modifier.padding(12.dp))
        }

        // Chat Log Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 260.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(14.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                chatLog.forEach { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = msg, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }

        // Structured AI Result + Clickable Tool Navigation
        lastAiResult?.let { result ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(result.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(result.summary, fontSize = 12.sp)
                    result.storyboardSteps.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // AI Creative Advisor & Troubleshooter
        val activePrompt = commandText.ifBlank { chatLog.lastOrNull() ?: "" }
        val advice = remember(activePrompt, lastAiResult) {
            viewModel.analyzePromptAndRecommend(activePrompt)
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("AI Creative Advisor & Troubleshooter", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Recommended Tools for Your Task:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    advice.recommendedTools.take(3).forEach { (label, route) ->
                        AssistChip(
                            onClick = { viewModel.navigateTo(route) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
                Text("Project Improvement Suggestions:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                advice.projectImprovements.forEach { tip ->
                    Text("• $tip", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Text(advice.troubleshootingTip, fontSize = 11.sp, modifier = Modifier.padding(10.dp))
                }
                OutlinedButton(
                    onClick = {
                        chatLog = chatLog + "Troubleshooter: ${viewModel.analyzePromptAndRecommend("cloud error failed").troubleshootingTip}"
                    },
                    modifier = Modifier.fillMaxWidth().testTag("troubleshoot_btn")
                ) {
                    Text("Troubleshoot Failed Cloud / Render Job", fontSize = 11.sp)
                }
            }
        }

        // Clickable Workflow Launchers
        Text("Launch Studio Tools Directly", fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { viewModel.navigateTo("video_studio") }, modifier = Modifier.weight(1f)) { Text("Video Studio", fontSize = 11.sp) }
            OutlinedButton(onClick = { viewModel.navigateTo("photo_studio") }, modifier = Modifier.weight(1f)) { Text("Photo Studio", fontSize = 11.sp) }
            OutlinedButton(onClick = { viewModel.navigateTo("movie_maker") }, modifier = Modifier.weight(1f)) { Text("Movie Maker", fontSize = 11.sp) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { viewModel.navigateTo("camera_studio") }, modifier = Modifier.weight(1f)) { Text("Camera", fontSize = 11.sp) }
            OutlinedButton(onClick = { viewModel.navigateTo("audio_studio") }, modifier = Modifier.weight(1f)) { Text("Audio TTS", fontSize = 11.sp) }
            OutlinedButton(onClick = { viewModel.navigateTo("threed_studio") }, modifier = Modifier.weight(1f)) { Text("3D Studio", fontSize = 11.sp) }
        }

        // Prompt Input
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = commandText,
                    onValueChange = { commandText = it },
                    placeholder = { Text("Describe your scene, edit, or production plan...") },
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("assistant_prompt_input"),
                    shape = RoundedCornerShape(10.dp)
                )

                Button(
                    onClick = {
                        if (commandText.isNotBlank()) {
                            val promptCopy = commandText
                            if (viewModel.checkContentSafety(promptCopy)) {
                                chatLog = chatLog + "You: $promptCopy" + "Assistant: Creating structured production plan for '$promptCopy'..."
                                viewModel.startAiGeneration(promptCopy.take(30), promptCopy, CreationType.TEXT_TO_VIDEO, "4K Preview")
                                commandText = ""
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("execute_ai_command_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Execute Creative Plan", fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
