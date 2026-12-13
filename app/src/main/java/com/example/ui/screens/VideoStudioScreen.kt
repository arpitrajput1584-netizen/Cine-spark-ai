package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.data.SubscriptionTier
import com.example.data.UserRole
import com.example.viewmodel.CineSparkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoStudioScreen(viewModel: CineSparkViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Text-to-Video", "Image-to-Video", "Script-to-Video", "Voice & Music")

    var promptText by remember { mutableStateOf("") }
    var selectedResolution by remember { mutableStateOf("1080p HD") }
    var selectedAspect by remember { mutableStateOf("16:9") }
    var selectedCameraMotion by remember { mutableStateOf("Drone Pan") }
    var selectedLanguage by remember { mutableStateOf("English") }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) pickedImageUri = uri
    }

    val isGenerating by viewModel.isGenerating.collectAsState()
    val progress by viewModel.generationProgress.collectAsState()
    val stepMessage by viewModel.generationStepMessage.collectAsState()
    val lastItem by viewModel.lastGeneratedItem.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    val free4kEnabled by viewModel.free4kEnabled.collectAsState()
    val safetyWarning by viewModel.safetyWarningMessage.collectAsState()

    val canUse4k = profile.role == UserRole.ADMIN_MASTER ||
        profile.tier == SubscriptionTier.PREMIUM ||
        profile.tier == SubscriptionTier.ULTIMATE ||
        free4kEnabled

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
                IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("video_studio_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text("AI Video Creation Studio", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    text = if (viewModel.isAiCloudConnected) "Cloud Ready" else "Preview Mode",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
            Text(viewModel.aiStatusNotice, fontSize = 11.sp, modifier = Modifier.padding(12.dp))
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            edgePadding = 0.dp,
            indicator = {},
            divider = {}
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selectedTab == index) MaterialTheme.colorScheme.primary else Color.Transparent)
                ) {
                    Text(
                        text = title,
                        color = if (selectedTab == index) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                when (selectedTab) {
                    0 -> {
                        Text("Prompt to Cinematic Video", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = promptText,
                            onValueChange = { promptText = it },
                            placeholder = { Text("Describe your scene in detail...") },
                            modifier = Modifier.fillMaxWidth().height(110.dp).testTag("video_prompt_input"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    1 -> {
                        Text("Source Image & Camera Motion", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                                .testTag("pick_source_image_box"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (pickedImageUri != null) {
                                AsyncImage(model = pickedImageUri, contentDescription = "Selected Image", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                                    Text("Tap to Pick Photo via Photo Picker", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        OutlinedTextField(
                            value = promptText,
                            onValueChange = { promptText = it },
                            placeholder = { Text("Add camera motion prompt...") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    2 -> {
                        Text("AI Script & Storyboard Generator", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = promptText,
                            onValueChange = { promptText = it },
                            placeholder = { Text("Enter concept or synopsis...") },
                            modifier = Modifier.fillMaxWidth().height(110.dp),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    else -> {
                        Text("Dialogue & Soundtrack Cue", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("English", "Hindi").forEach { lang ->
                                FilterChip(selected = selectedLanguage == lang, onClick = { selectedLanguage = lang }, label = { Text(lang) })
                            }
                        }
                        OutlinedTextField(
                            value = promptText,
                            onValueChange = { promptText = it },
                            placeholder = { Text("Enter narration dialogue or music mood...") },
                            modifier = Modifier.fillMaxWidth().height(100.dp),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                Text("Aspect Ratio & Camera Motion", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("16:9", "9:16", "1:1", "21:9").forEach { ar ->
                        FilterChip(selected = selectedAspect == ar, onClick = { selectedAspect = ar }, label = { Text(ar, fontSize = 10.sp) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Drone Pan", "Dolly Zoom", "Tracking Shot").forEach { cam ->
                        FilterChip(selected = selectedCameraMotion == cam, onClick = { selectedCameraMotion = cam }, label = { Text(cam, fontSize = 10.sp) })
                    }
                }

                Text("Target Output Tier", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("720p HD", "1080p HD", "4K 60FPS").forEach { res ->
                        val locked4k = res.startsWith("4K") && !canUse4k
                        FilterChip(
                            selected = selectedResolution == res,
                            onClick = {
                                if (locked4k) viewModel.navigateTo("pricing") else selectedResolution = res
                            },
                            label = { Text(if (locked4k) "$res 🔒" else res, fontSize = 10.sp) }
                        )
                    }
                }

                Button(
                    onClick = {
                        viewModel.startAiGeneration(
                            title = promptText.take(30).ifBlank { "Cinematic AI Generation" },
                            prompt = promptText.ifBlank { "Cinematic $selectedAspect $selectedCameraMotion shot." },
                            type = when (selectedTab) {
                                0 -> CreationType.TEXT_TO_VIDEO
                                1 -> CreationType.IMAGE_TO_VIDEO
                                2 -> CreationType.AI_MOVIE
                                else -> CreationType.VOICEOVER
                            },
                            resolution = selectedResolution
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("generate_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Creative Plan ($selectedResolution)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (isGenerating) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(progress = { progress })
                    Text(stepMessage, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)))
                }
            }
        }

        lastItem?.let { item ->
            Text("Latest Generated Item", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth().height(200.dp)) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(model = item.thumbnailUrl, contentDescription = item.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.42f)), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(modifier = Modifier.size(50.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.PlayArrow, contentDescription = "Preview", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(item.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = Color.Black.copy(alpha = 0.65f), modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)) {
                        Text("${item.resolution} • ${if (item.isSamplePreview) "Preview" else "Cloud"}", fontSize = 10.sp, color = Color.White, modifier = Modifier.padding(6.dp))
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
