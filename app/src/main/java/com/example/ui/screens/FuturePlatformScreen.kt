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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserRole
import com.example.viewmodel.CineSparkViewModel

@Composable
fun FuturePlatformScreen(viewModel: CineSparkViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val genProgress by viewModel.generationProgress.collectAsState()
    val genMsg by viewModel.generationStepMessage.collectAsState()
    val renderJobs by viewModel.renderJobs.collectAsState()

    val fp = viewModel.futurePlatform
    val agentRuns by fp.agentRuns.collectAsState()
    val agentSafeAuto by fp.agentAutoExecuteSafeSteps.collectAsState()
    val memoryVersion by fp.memoryVersion.collectAsState()
    val workspaces by fp.workspaces.collectAsState()
    val failedAttempts by fp.failedAttemptCount.collectAsState()
    val uploadValidation by fp.lastUploadValidationResult.collectAsState()
    val providers by fp.providers.collectAsState()

    val userMemories = remember(profile.email, memoryVersion) {
        fp.memoriesForUser(profile.email)
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Agents", "Live Jobs", "Memory", "Render Farm",
        "Workspaces", "Security", "Tech Hub"
    )

    var agentGoal by remember { mutableStateOf("") }
    var memTitle by remember { mutableStateOf("") }
    var memValue by remember { mutableStateOf("") }
    var memConsent by remember { mutableStateOf(false) }
    var orgNameInput by remember { mutableStateOf("") }
    var wsNameInput by remember { mutableStateOf("") }
    var inviteEmail by remember { mutableStateOf("") }
    var testFileName by remember { mutableStateOf("scene_render.mp4") }
    var testFileSize by remember { mutableStateOf("120") }
    var newProvName by remember { mutableStateOf("") }
    var newProvModality by remember { mutableStateOf("Video") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("future_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text("Future-Ready Enterprise Systems (7)", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Autonomous Agents, Scoped Memory, Workspaces, Security & Integration Hub", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        ScrollableTabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface, edgePadding = 0.dp, divider = {}) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    modifier = Modifier.testTag("future_tab_$idx"),
                    text = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (selectedTab) {
                    0 -> { // 1. Autonomous AI Agent System
                        Text("1. Autonomous AI Agent Planner", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Safety Rule: Agents cannot make purchases, publish, delete data, or edit security settings.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Allow safe read/plan auto-steps", fontSize = 12.sp)
                            Switch(checked = agentSafeAuto, onCheckedChange = { fp.setAgentAutoExecuteSafeSteps(it) })
                        }
                        OutlinedTextField(
                            value = agentGoal,
                            onValueChange = { agentGoal = it },
                            label = { Text("Agent Goal") },
                            placeholder = { Text("E.g., Build storyboard + timeline for Sci-Fi trailer") },
                            modifier = Modifier.fillMaxWidth().testTag("agent_goal_input")
                        )
                        Button(
                            onClick = {
                                fp.planAutonomousAgentTask(agentGoal)
                                agentGoal = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("plan_agent_btn")
                        ) { Text("Plan Multi-Step Agent Run") }

                        agentRuns.forEach { run ->
                            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("${run.goal} • ${run.status}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    run.plannedSteps.forEach { s -> Text(s, fontSize = 11.sp) }
                                    LinearProgressIndicator(progress = { run.progress }, modifier = Modifier.fillMaxWidth())
                                    if (run.status == "Awaiting Approval") {
                                        Button(
                                            onClick = { fp.approveAndCompleteAgentTask(run.id) },
                                            modifier = Modifier.fillMaxWidth().testTag("approve_agent_btn")
                                        ) { Text("Approve & Complete Plan", fontSize = 11.sp) }
                                    }
                                }
                            }
                        }
                    }

                    1 -> { // 2. Real-Time / Async Creation Studio
                        Text("2. Creation Job & Progress Tracker", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Connected providers operate asynchronously when cloud endpoints are offline/preview.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (isGenerating) {
                            Text(genMsg, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            LinearProgressIndicator(progress = { genProgress }, modifier = Modifier.fillMaxWidth())
                            OutlinedButton(onClick = { viewModel.cancelActiveGeneration() }, modifier = Modifier.fillMaxWidth()) {
                                Text("Cancel Active Generation")
                            }
                        } else {
                            Text("No generation running right now. Launch from Video, 3D, or Movie Maker.", fontSize = 12.sp)
                        }
                        HorizontalDivider()
                        Text("Recent Queue Jobs (${renderJobs.size})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        renderJobs.take(5).forEach { job ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${job.title} (${job.status})", fontSize = 11.sp, modifier = Modifier.weight(1f))
                                TextButton(onClick = { viewModel.retryRenderJob(job.id) }) { Text("Retry", fontSize = 10.sp) }
                            }
                        }
                    }

                    2 -> { // 3. Personal AI Creative Memory (Isolated per User)
                        Text("3. Personal Creative Memory (${profile.email})", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Private per-user storage: isolated strictly to ${profile.email}.", fontSize = 10.sp, color = Color(0xFF10B981))
                        OutlinedTextField(value = memTitle, onValueChange = { memTitle = it }, label = { Text("Memory Title (Style / Prompt)") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = memValue, onValueChange = { memValue = it }, label = { Text("Saved Preferences / Prompt Details") }, modifier = Modifier.fillMaxWidth())
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = memConsent, onCheckedChange = { memConsent = it })
                            Text("I consent to storing this preference in my personal memory", fontSize = 11.sp)
                        }
                        Button(
                            enabled = memTitle.isNotBlank() && memValue.isNotBlank() && memConsent,
                            onClick = {
                                fp.addPersonalMemory(profile.email, "Visual Style", memTitle, memValue, memConsent)
                                memTitle = ""
                                memValue = ""
                                memConsent = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Save to My Memory") }

                        HorizontalDivider()
                        userMemories.forEach { m ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${m.title} [${m.category}]", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(m.value, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { fp.deletePersonalMemory(profile.email, m.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Memory", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }

                    3 -> { // 4. Intelligent Cloud Render Farm (Transparent Infrastructure)
                        Text("4. Intelligent Render Queue & Cost Control", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("External GPU autoscaling is NOT connected; showing real local queue and priority controls.", fontSize = 11.sp, color = Color(0xFFF59E0B))
                        renderJobs.forEach { job ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${job.title} • ${job.resolution}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Status: ${job.status}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                OutlinedButton(onClick = { viewModel.togglePauseRenderJob(job.id) }) {
                                    Text(if (job.status == "Paused") "Resume" else "Pause", fontSize = 10.sp)
                                }
                            }
                        }
                        OutlinedButton(onClick = { viewModel.navigateTo("render_farm") }, modifier = Modifier.fillMaxWidth()) {
                            Text("Open Full Render Queue Manager")
                        }
                    }

                    4 -> { // 5. Enterprise Workspace Management
                        Text("5. Enterprise Organization & Team Workspaces", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Organization workspaces stay strictly separated from private personal projects.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(value = orgNameInput, onValueChange = { orgNameInput = it }, label = { Text("Organization Name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = wsNameInput, onValueChange = { wsNameInput = it }, label = { Text("Workspace Name") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                fp.createTeamWorkspace(orgNameInput, wsNameInput, profile.email)
                                orgNameInput = ""
                                wsNameInput = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Create Team Workspace") }

                        workspaces.forEach { ws ->
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("${ws.orgName} / ${ws.workspaceName}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("Members: ${ws.members.joinToString { "${it.email} (${it.role})" }}", fontSize = 10.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(value = inviteEmail, onValueChange = { inviteEmail = it }, placeholder = { Text("teammate@company.com", fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                        Button(onClick = {
                                            fp.inviteMemberToWorkspace(ws.id, inviteEmail, "Editor")
                                            inviteEmail = ""
                                        }) { Text("Invite", fontSize = 10.sp) }
                                    }
                                }
                            }
                        }
                    }

                    5 -> { // 6. AI Security & Privacy Guardian
                        Text("6. Security & Privacy Guardian", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Failed Access Counter: $failedAttempts • Private credentials are never stored in UI code.", fontSize = 11.sp)
                        OutlinedTextField(value = testFileName, onValueChange = { testFileName = it }, label = { Text("Validate Upload Filename") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = testFileSize, onValueChange = { testFileSize = it.filter { c -> c.isDigit() } }, label = { Text("File Size (MB)") }, modifier = Modifier.fillMaxWidth())
                        uploadValidation?.let { Text(it, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary) }
                        Button(
                            onClick = { fp.validateFileUpload(testFileName, testFileSize.toFloatOrNull() ?: 0f) },
                            modifier = Modifier.fillMaxWidth().testTag("validate_upload_btn")
                        ) { Text("Run File Upload Security Check") }
                        OutlinedButton(onClick = { fp.recordAuthAttempt(false) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Simulate Failed Auth Attempt (Brute-Force Guard)")
                        }
                    }

                    else -> { // 7. Future Technology, Fallback & Developer API Readiness Hub
                        val autoFallback by viewModel.autoModelFallbackEnabled.collectAsState()
                        val rateLimit by viewModel.rateLimitPerMin.collectAsState()
                        Text("7. AI Provider Flexibility & Developer API Hub", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Automatic Provider Fallback", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("Falls back to on-device engine if cloud AI fails or is offline", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = autoFallback, onCheckedChange = { viewModel.setAutoModelFallbackEnabled(it) })
                        }

                        val isAdmin = profile.role == UserRole.ADMIN_MASTER
                        if (!isAdmin) {
                            Text("Only Owner Admin Master can register, toggle, or roll back providers.", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                        } else {
                            OutlinedTextField(value = newProvName, onValueChange = { newProvName = it }, label = { Text("Provider Name") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Video", "Image", "Audio", "3D").forEach { mod ->
                                    FilterChip(selected = newProvModality == mod, onClick = { newProvModality = mod }, label = { Text(mod, fontSize = 10.sp) })
                                }
                            }
                            Button(
                                onClick = {
                                    fp.registerNewProvider(newProvName, newProvModality, "v1", true)
                                    newProvName = ""
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Register Provider Module") }
                            OutlinedButton(
                                onClick = { fp.rollbackProvidersToOnDeviceBaseline(true) },
                                modifier = Modifier.fillMaxWidth().testTag("rollback_providers_btn")
                            ) { Text("Rollback to Verified On-Device Baseline") }
                        }

                        HorizontalDivider()
                        providers.forEach { p ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${p.providerName} (${p.apiVersion})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text("${p.modality} • ${p.healthStatus}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = p.isEnabled,
                                    enabled = isAdmin,
                                    onCheckedChange = { fp.toggleProvider(p.id, isAdmin) }
                                )
                            }
                        }

                        HorizontalDivider()
                        Text("Developer & Versioned API v1 Readiness", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("• Endpoints (Spec): POST /api/v1/generate | POST /api/v1/exports", fontSize = 11.sp)
                                Text("• Webhooks (Spec): payment.verified | render.completed", fontSize = 11.sp)
                                Text("• Enforced Rate Limit: $rateLimit req/min | Secrets: Server-side only", fontSize = 11.sp)
                                Text("• Hosting Note: Attach live backend URL in Secrets before external webhook calls.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}
