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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CreationType
import com.example.viewmodel.CineSparkViewModel

@Composable
fun OnePromptMovieScreen(viewModel: CineSparkViewModel) {
    val stages by viewModel.onePromptMovieStages.collectAsState()
    val safetyWarning by viewModel.safetyWarningMessage.collectAsState()
    var moviePrompt by remember { mutableStateOf("") }
    var assembledBanner by remember { mutableStateOf<String?>(null) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("one_prompt_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text("28. One Prompt – Complete Movie", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("11-Stage Editable Production Pipeline", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = moviePrompt,
                    onValueChange = { moviePrompt = it },
                    label = { Text("Enter One Movie Prompt") },
                    placeholder = { Text("E.g., A solo astronaut discovers an ancient signal beneath Europa's ice...") },
                    modifier = Modifier.fillMaxWidth().height(100.dp).testTag("one_prompt_input")
                )
                Button(
                    onClick = {
                        viewModel.generateOnePromptMovie(moviePrompt)
                        assembledBanner = null
                    },
                    modifier = Modifier.fillMaxWidth().height(46.dp).testTag("generate_11_stages_btn")
                ) {
                    Text("Generate 11-Stage Movie Workflow", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (stages.isNotEmpty()) {
            stages.forEach { stage ->
                Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${stage.stageNumber}. ${stage.title}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            FilterChip(
                                selected = stage.isApproved,
                                onClick = { viewModel.toggleMovieStageApproval(stage.stageNumber) },
                                label = { Text(if (stage.isApproved) "Approved" else "Approve", fontSize = 10.sp) }
                            )
                        }
                        OutlinedTextField(
                            value = stage.content,
                            onValueChange = { viewModel.updateMovieStageContent(stage.stageNumber, it) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            assembledBanner?.let {
                Text(it, fontSize = 12.sp, color = Color(0xFF10B981), fontWeight = FontWeight.SemiBold)
            }

            Button(
                onClick = {
                    viewModel.assembleMovieIntoEditor()
                    assembledBanner = "Movie timeline clips pushed to Video Editor & Projects!"
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("assemble_movie_btn")
            ) {
                Text("Assemble Timeline & Save Project", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { viewModel.navigateTo("quality_engine") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Inspect Before Export (Smart Quality Engine)")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    safetyWarning?.let { warning ->
        AlertDialog(
            onDismissRequest = { viewModel.clearSafetyWarning() },
            title = { Text("Content Safety Alert") },
            text = { Text(warning) },
            confirmButton = { Button(onClick = { viewModel.clearSafetyWarning() }) { Text("OK") } }
        )
    }
}

@Composable
fun SmartQualityEngineScreen(viewModel: CineSparkViewModel) {
    val checks by viewModel.qualityChecks.collectAsState()
    var targetResolution by remember { mutableStateOf("1080p HD") }

    LaunchedEffect(Unit) {
        viewModel.runQualityInspection(targetResolution)
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("quality_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column {
                Text("30. Smart Quality Engine", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Pre-Export Technical, Safety & Sync Audit", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("720p HD", "1080p HD", "4K UHD", "8K Cloud").forEach { res ->
                FilterChip(
                    selected = targetResolution == res,
                    onClick = {
                        targetResolution = res
                        viewModel.runQualityInspection(res)
                    },
                    label = { Text(res, fontSize = 10.sp) }
                )
            }
        }

        Button(
            onClick = { viewModel.runQualityInspection(targetResolution) },
            modifier = Modifier.fillMaxWidth().testTag("run_quality_audit_btn")
        ) {
            Text("Re-Run Pre-Export Quality Check")
        }

        checks.forEach { item ->
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.checkName, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when (item.status) {
                                "PASS" -> Color(0xFF10B981).copy(alpha = 0.2f)
                                "WARN" -> Color(0xFFF59E0B).copy(alpha = 0.2f)
                                else -> MaterialTheme.colorScheme.errorContainer
                            }
                        ) {
                            Text(item.status, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Text(item.detail, fontSize = 12.sp)
                    Text("Recommendation: ${item.recommendation}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun BrandKitAndBatchScreen(viewModel: CineSparkViewModel) {
    val brandKit by viewModel.brandKit.collectAsState()
    val proxyEnabled by viewModel.proxyEditingEnabled.collectAsState()
    val compactMode by viewModel.workspaceCompactMode.collectAsState()

    var brandName by remember(brandKit.brandName) { mutableStateOf(brandKit.brandName) }
    var primaryHex by remember(brandKit.primaryHex) { mutableStateOf(brandKit.primaryHex) }
    var brandFeedback by remember { mutableStateOf<String?>(null) }
    var batchPrompts by remember { mutableStateOf("Cyberpunk Alley Drone Shot\nGolden Hour Mountain Peak") }
    var batchFeedback by remember { mutableStateOf<String?>(null) }

    val logoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            viewModel.updateBrandKit { it.copy(logoUri = uri.toString()) }
            brandFeedback = "Updated brand logo from device media."
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Brand Kit, Batch & Workspace", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        // Brand Studio (#23)
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("23. Brand Studio & Reusable Kits", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (brandKit.logoUri.isNotBlank()) {
                        AsyncImage(
                            model = brandKit.logoUri,
                            contentDescription = "Brand Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp))
                        )
                    }
                    OutlinedButton(
                        onClick = { logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.weight(1f).testTag("pick_brand_logo_btn")
                    ) {
                        Text(if (brandKit.logoUri.isBlank()) "Pick Brand Logo (Photo Picker)" else "Change Brand Logo ✓", fontSize = 11.sp)
                    }
                }
                OutlinedTextField(value = brandName, onValueChange = { brandName = it }, label = { Text("Brand Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = primaryHex, onValueChange = { primaryHex = it }, label = { Text("Primary Color Hex") }, modifier = Modifier.fillMaxWidth())

                Text("Brand Color Palette Swatches", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("#6366F1", "#EC4899", "#10B981", "#F59E0B").forEach { hex ->
                        FilterChip(
                            selected = primaryHex == hex,
                            onClick = {
                                primaryHex = hex
                                viewModel.updateBrandKit { it.copy(primaryHex = hex) }
                            },
                            label = { Text(hex, fontSize = 10.sp) }
                        )
                    }
                }

                Text("Brand Typography", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Space Grotesk", "Plus Jakarta", "Serif").forEach { font ->
                        FilterChip(
                            selected = brandKit.fontFamilyName == font,
                            onClick = { viewModel.updateBrandKit { it.copy(fontFamilyName = font) } },
                            label = { Text(font, fontSize = 10.sp) }
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Include Brand Watermark on Exports", fontSize = 12.sp)
                    Switch(checked = brandKit.watermarkEnabled, onCheckedChange = { checked -> viewModel.updateBrandKit { it.copy(watermarkEnabled = checked) } })
                }

                brandFeedback?.let { Text(it, fontSize = 11.sp, color = Color(0xFF10B981)) }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            viewModel.updateBrandKit { it.copy(brandName = brandName, primaryHex = primaryHex) }
                            brandFeedback = "Saved Brand Kit '$brandName'."
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Save Kit", fontSize = 11.sp) }
                    OutlinedButton(
                        onClick = {
                            viewModel.updateBrandKit { it.copy(brandName = brandName, primaryHex = primaryHex) }
                            viewModel.applyBrandKitToPhotoStudio()
                            brandFeedback = "Applied Brand Kit styling to Photo Studio."
                        },
                        modifier = Modifier.weight(1f).testTag("apply_brand_kit_btn")
                    ) { Text("Apply to Studio", fontSize = 11.sp) }
                }
            }
        }

        // Batch Generation (#22)
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("22. Batch Generation Queue", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = batchPrompts,
                    onValueChange = { batchPrompts = it },
                    label = { Text("One prompt per line") },
                    modifier = Modifier.fillMaxWidth().height(100.dp)
                )
                batchFeedback?.let { Text(it, fontSize = 11.sp, color = Color(0xFF10B981)) }
                Button(
                    onClick = {
                        val queued = viewModel.submitBatchJobs(batchPrompts, CreationType.TEXT_TO_VIDEO, "1080p HD")
                        batchFeedback = "Queued $queued job(s) in Render Queue."
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Submit Batch Queue")
                }
            }
        }

        // Proxy Editing (#26) & Custom Workspace (#27)
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("26–27. Proxy Editing & Custom Workspace", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Low-Res Timeline Proxy Editing", fontSize = 12.sp)
                    Switch(checked = proxyEnabled, onCheckedChange = { viewModel.setProxyEditingEnabled(it) })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Compact Studio Panels Layout", fontSize = 12.sp)
                    Switch(checked = compactMode, onCheckedChange = { viewModel.setWorkspaceCompactMode(it) })
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun SpecializedToolWorkbenchScreen(toolId: String, viewModel: CineSparkViewModel) {
    val tool = remember(toolId) { viewModel.all30Tools.find { it.id == toolId } }
    var promptInput by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = { viewModel.navigateBack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(tool?.title ?: "Studio Tool Workbench", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tool?.description ?: "", fontSize = 12.sp)
                Text("Integration Status: ${tool?.readinessLabel ?: "Local Workflow"}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
        }

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = promptInput,
                    onValueChange = { promptInput = it },
                    label = { Text("Parameters / Scene Notes") },
                    modifier = Modifier.fillMaxWidth().height(100.dp)
                )
                statusText?.let { Text(it, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary) }
                Button(
                    onClick = {
                        viewModel.startAiGeneration(
                            title = tool?.title ?: "Workbench Task",
                            prompt = promptInput.ifBlank { tool?.description ?: "Studio preset task" },
                            type = CreationType.TEXT_TO_VIDEO,
                            resolution = "1080p HD"
                        )
                        statusText = "Saved task specification to Projects & Render Queue."
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Workflow Spec & Queue")
                }
                OutlinedButton(onClick = { viewModel.navigateTo("video_editor") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Open in Timeline Video Editor")
                }
            }
        }
    }
}
