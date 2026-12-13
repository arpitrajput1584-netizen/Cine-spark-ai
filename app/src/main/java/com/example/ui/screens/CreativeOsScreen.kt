package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
fun CreativeOsScreen(viewModel: CineSparkViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val pipelines by viewModel.customPipelines.collectAsState()
    val references by viewModel.styleReferences.collectAsState()
    val aiModels by viewModel.aiModels.collectAsState()
    val snapshots by viewModel.projectSnapshots.collectAsState()
    val exportHistory by viewModel.exportHistory.collectAsState()
    val licenses by viewModel.licenseRecords.collectAsState()
    val reviews by viewModel.clientReviews.collectAsState()
    val plugins by viewModel.studioPlugins.collectAsState()
    val provenance by viewModel.provenanceHistory.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Workflows", "References", "Model Lab", "Snapshots & Export",
        "Rights & Review", "Plugins & Provenance"
    )

    val isExporting by viewModel.isExporting.collectAsState()
    val exportProgress by viewModel.exportProgress.collectAsState()
    val lastExportMessage by viewModel.lastExportMessage.collectAsState()

    var wfName by remember { mutableStateOf("") }
    var refTitle by remember { mutableStateOf("") }
    var refCategory by remember { mutableStateOf("Lighting") }
    var refUri by remember { mutableStateOf("") }
    var refRights by remember { mutableStateOf(false) }

    val refPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) refUri = uri.toString()
    }

    var snapNote by remember { mutableStateOf("") }
    var snapshotFeedback by remember { mutableStateOf<String?>(null) }
    var exportTitle by remember { mutableStateOf("") }
    var exportRes by remember { mutableStateOf("1080p HD") }
    var exportFormat by remember { mutableStateOf("MP4") }
    var exportFps by remember { mutableStateOf("30 FPS") }
    var exportAspect by remember { mutableStateOf("16:9") }

    var licenseAsset by remember { mutableStateOf("") }
    var reviewProject by remember { mutableStateOf("") }
    var reviewComment by remember { mutableStateOf("") }

    var pluginName by remember { mutableStateOf("") }
    var pluginScope by remember { mutableStateOf("read_presets") }
    var pluginNotice by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("creative_os_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text("CineSpark Creative OS (10 Pro Systems)", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("Non-destructive pipelines, model lab, rights, review & provenance", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        ScrollableTabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface, edgePadding = 0.dp, divider = {}) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    modifier = Modifier.testTag("os_tab_$idx"),
                    text = { Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (selectedTab) {
                    0 -> { // 1. Smart AI Workflow Node Editor
                        Text("1. Smart AI Workflow Node Builder", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Chain compatible AI tools, reorder steps, and run automated pipelines.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(value = wfName, onValueChange = { wfName = it }, label = { Text("Pipeline Name") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                viewModel.createCustomPipeline(wfName, "AI Photo Studio", "AI Video Studio", "Chained Output", "On Demand")
                                wfName = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("create_pipeline_btn")
                        ) { Text("Create Pipeline (With Auto-Retry)") }

                        pipelines.forEach { p ->
                            Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(p.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    p.steps.forEachIndexed { i, st ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Node ${i + 1}: ${st.toolName} (${st.condition})", fontSize = 11.sp, modifier = Modifier.weight(1f))
                                            Row {
                                                IconButton(
                                                    onClick = { viewModel.reorderWorkflowStep(p.id, i, true) },
                                                    enabled = i > 0,
                                                    modifier = Modifier.size(32.dp)
                                                ) { Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Move Up", modifier = Modifier.size(16.dp)) }
                                                IconButton(
                                                    onClick = { viewModel.reorderWorkflowStep(p.id, i, false) },
                                                    enabled = i < p.steps.lastIndex,
                                                    modifier = Modifier.size(32.dp)
                                                ) { Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Move Down", modifier = Modifier.size(16.dp)) }
                                                IconButton(
                                                    onClick = { viewModel.removeStepFromPipeline(p.id, i) },
                                                    enabled = p.steps.size > 1,
                                                    modifier = Modifier.size(32.dp)
                                                ) { Icon(Icons.Default.Close, contentDescription = "Remove Step", modifier = Modifier.size(14.dp)) }
                                            }
                                        }
                                        if (i < p.steps.lastIndex) {
                                            Text("   ↓ connects into", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("+ Voiceover", "+ Music", "+ VFX").forEach { toolLabel ->
                                            AssistChip(
                                                onClick = { viewModel.addStepToPipeline(p.id, toolLabel.removePrefix("+ ") + " Studio") },
                                                label = { Text(toolLabel, fontSize = 10.sp) }
                                            )
                                        }
                                    }

                                    Text("Status: ${p.lastStatus} • Retry: ${p.retryOnFailure}", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                                    LinearProgressIndicator(progress = { p.lastProgress }, modifier = Modifier.fillMaxWidth())
                                    OutlinedButton(onClick = { viewModel.runCustomPipeline(p.id) }, modifier = Modifier.fillMaxWidth()) {
                                        Text("Run Pipeline", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    1 -> { // 2. Advanced Reference & Style Studio
                        Text("2. Reference & Style Studio", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = refTitle, onValueChange = { refTitle = it }, label = { Text("Reference Name") }, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Lighting", "Color LUT", "Camera Move", "Character Ref").forEach { cat ->
                                FilterChip(selected = refCategory == cat, onClick = { refCategory = cat }, label = { Text(cat, fontSize = 10.sp) })
                            }
                        }
                        OutlinedButton(onClick = { refPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (refUri.isBlank()) "Pick Reference Image (Photo Picker)" else "Reference Image Selected ✓")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = refRights, onCheckedChange = { refRights = it })
                            Text("I hold rights/permission to use this reference image", fontSize = 11.sp)
                        }
                        Button(
                            enabled = refTitle.isNotBlank() && refRights,
                            onClick = {
                                viewModel.addStyleReference(refTitle, refCategory, "Saved from Style Studio", refUri, refRights)
                                refTitle = ""
                                refUri = ""
                                refRights = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Save Reference to Library") }

                        HorizontalDivider()
                        references.forEach { r ->
                            Text("• [${r.category}] ${r.title} — ${r.notes}", fontSize = 11.sp)
                        }
                    }

                    2 -> { // 3. AI Model Comparison Lab
                        Text("3. AI Model Comparison Lab (Verified Capabilities)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Shows genuinely active on-device engines separately from unconfigured cloud endpoints.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        aiModels.forEach { m ->
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(m.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text("Capabilities: ${m.capability}", fontSize = 11.sp)
                                        Text("Status: ${m.status}", fontSize = 10.sp, color = if (m.status.contains("Live")) Color(0xFF10B981) else MaterialTheme.colorScheme.primary)
                                    }
                                    RadioButton(selected = m.isSelected, onClick = { viewModel.selectAiModel(m.id) })
                                }
                            }
                        }
                    }

                    3 -> { // 4. AI Version History & 5. Professional Export Manager
                        Text("4. AI Version History (Non-Destructive)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Original user files are never overwritten without explicit action.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(value = snapNote, onValueChange = { snapNote = it }, label = { Text("Snapshot Note") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                viewModel.saveProjectSnapshot("active_timeline", "Active Timeline", snapNote)
                                snapNote = ""
                                snapshotFeedback = "Saved non-destructive timeline snapshot."
                            },
                            modifier = Modifier.fillMaxWidth().testTag("save_snapshot_btn")
                        ) { Text("Save Non-Destructive Snapshot") }

                        snapshotFeedback?.let {
                            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                                Text(it, fontSize = 11.sp, modifier = Modifier.padding(8.dp))
                            }
                        }

                        snapshots.forEach { s ->
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("${s.projectTitle} (${s.clipCount} clips) — ${s.note}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Saved: ${s.savedAt}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(onClick = { snapshotFeedback = viewModel.compareSnapshotSummary(s.id) }) {
                                            Text("Compare", fontSize = 10.sp)
                                        }
                                        Button(onClick = {
                                            val ok = viewModel.restoreProjectSnapshot(s.id)
                                            snapshotFeedback = if (ok) "Restored timeline to '${s.note}'." else "Unable to restore snapshot."
                                        }) {
                                            Text("Restore", fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider()
                        Text("5. Professional Export Manager", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("720p–4K local specs; 8K cloud GPU requires configured external render backend.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(value = exportTitle, onValueChange = { exportTitle = it }, label = { Text("Delivery Package Title") }, modifier = Modifier.fillMaxWidth())

                        Text("Resolution", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("720p HD", "1080p HD", "2K QHD", "4K UHD", "8K Cloud").forEach { res ->
                                FilterChip(selected = exportRes == res, onClick = { exportRes = res }, label = { Text(res.substringBefore(" "), fontSize = 10.sp) })
                            }
                        }

                        Text("Format", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("MP4", "MOV", "PNG", "JPG", "PDF").forEach { fmt ->
                                FilterChip(selected = exportFormat == fmt, onClick = { exportFormat = fmt }, label = { Text(fmt, fontSize = 10.sp) })
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("24 FPS", "30 FPS", "60 FPS").forEach { fps ->
                                FilterChip(selected = exportFps == fps, onClick = { exportFps = fps }, label = { Text(fps, fontSize = 10.sp) })
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("16:9", "9:16", "1:1", "21:9").forEach { ar ->
                                FilterChip(selected = exportAspect == ar, onClick = { exportAspect = ar }, label = { Text(ar, fontSize = 10.sp) })
                            }
                        }

                        if (isExporting) {
                            LinearProgressIndicator(progress = { exportProgress }, modifier = Modifier.fillMaxWidth())
                            Text("Exporting ${(exportProgress * 100).toInt()}%...", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        lastExportMessage?.let { msg ->
                            Text(msg, fontSize = 11.sp, color = Color(0xFF10B981))
                        }

                        Button(
                            onClick = {
                                viewModel.recordAdvancedExport(exportTitle, exportRes, exportFps, exportFormat, exportAspect)
                                exportTitle = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("queue_pro_export_btn")
                        ) { Text("Start Export ($exportRes • $exportFormat • $exportFps)") }

                        exportHistory.forEach { e ->
                            Text("• ${e.title}: ${e.resolution} • ${e.codec} • ${e.frameRate} • ${e.aspectRatio} (${e.status})", fontSize = 11.sp)
                        }
                    }

                    4 -> { // 6. Commercial Rights & 7. Client Review Studio & 8. Quality Pro Link
                        Text("6. Commercial License & Rights Ledger", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Informational ledger only — obtain legal verification for commercial clearance.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(value = licenseAsset, onValueChange = { licenseAsset = it }, label = { Text("Asset / Project Name") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                viewModel.addLicenseRecord(licenseAsset, "User Original + AI Preview", true, "Owner asset disclosure logged")
                                licenseAsset = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Record License Disclosure") }
                        licenses.forEach { lic ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("• ${lic.assetOrProjectName} (${lic.disputeStatus})", fontSize = 11.sp, modifier = Modifier.weight(1f))
                                TextButton(onClick = { viewModel.fileCopyrightDispute(lic.id) }) { Text("Flag Review", fontSize = 10.sp) }
                            }
                        }

                        HorizontalDivider()
                        Text("7. Client Review & Timestamped Approval", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(value = reviewProject, onValueChange = { reviewProject = it }, label = { Text("Project for Client Review") }, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                viewModel.createClientReview(reviewProject, true)
                                reviewProject = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Create Protected Review Session") }
                        reviews.forEach { rev ->
                            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("${rev.projectTitle} • Code: ${rev.shareCode} • ${rev.status}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("Expires: ${rev.expiresOn} • Passcode Protected: ${rev.isPasswordProtected}", fontSize = 10.sp)
                                    rev.comments.forEach { c ->
                                        Text("[${c.timestampLabel}] ${c.author}: ${c.comment}", fontSize = 11.sp)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(value = reviewComment, onValueChange = { reviewComment = it }, placeholder = { Text("00:12 note...", fontSize = 10.sp) }, modifier = Modifier.weight(1f))
                                        Button(onClick = {
                                            viewModel.addTimestampComment(rev.id, "00:12", reviewComment)
                                            reviewComment = ""
                                        }) { Text("Post", fontSize = 10.sp) }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(onClick = { viewModel.setClientReviewStatus(rev.id, "Approved") }) { Text("Approve", fontSize = 10.sp) }
                                        OutlinedButton(onClick = { viewModel.setClientReviewStatus(rev.id, "Revision Requested") }) { Text("Request Revision", fontSize = 10.sp) }
                                    }
                                }
                            }
                        }

                        OutlinedButton(onClick = { viewModel.navigateTo("quality_engine") }, modifier = Modifier.fillMaxWidth()) {
                            Text("Open 8. Smart Quality Inspector Pro")
                        }
                    }

                    else -> { // 9. Sandboxed Plugins & 10. Creative Provenance History
                        Text("9. Sandboxed Plugin & Extension Ecosystem", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Plugins run isolated without access to private API keys or user credentials.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(value = pluginName, onValueChange = { pluginName = it }, label = { Text("Plugin Name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = pluginScope, onValueChange = { pluginScope = it }, label = { Text("Requested Scope (e.g., read_timeline)") }, modifier = Modifier.fillMaxWidth())
                        pluginNotice?.let { Text(it, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary) }
                        Button(
                            onClick = {
                                val ok = viewModel.registerPlugin(pluginName, "1.0.0", pluginScope)
                                pluginNotice = if (ok) "Plugin registered for Admin approval." else "Blocked: Plugins cannot request private credentials or empty names."
                                if (ok) pluginName = ""
                            },
                            modifier = Modifier.fillMaxWidth().testTag("register_plugin_btn")
                        ) { Text("Register Sandboxed Plugin") }

                        plugins.forEach { plg ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${plg.name} v${plg.version}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Scope: ${plg.permissionScope} • Approved: ${plg.isAdminApproved}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (profile.role == UserRole.ADMIN_MASTER && !plg.isAdminApproved) {
                                    TextButton(onClick = { viewModel.togglePluginApproval(plg.id) }) { Text("Approve", fontSize = 10.sp) }
                                }
                                Switch(checked = plg.isEnabled, enabled = plg.isAdminApproved, onCheckedChange = { viewModel.togglePluginEnabled(plg.id) })
                            }
                        }

                        HorizontalDivider()
                        Text("10. AI Creative Provenance & History (${provenance.size})", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        provenance.take(8).forEach { prov ->
                            Text("• ${prov.assetTitle} | Model: ${prov.modelUsed} | ${prov.settingsSummary} (${prov.timestamp})", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}
