package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.SubscriptionTier
import com.example.data.UserRole
import com.example.viewmodel.CineSparkViewModel

@Composable
fun HomeScreen(viewModel: CineSparkViewModel) {
    val creations by viewModel.creations.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val language by viewModel.language.collectAsState()
    val currency by viewModel.currency.collectAsState()

    val unreadCount = remember(notifications) { notifications.count { !it.isRead } }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = remember {
        listOf("All", "Video", "Photo", "Editor", "Camera", "Audio", "3D", "Production", "AI Agent", "Creator", "Storage", "Support", "Account", "Admin")
    }

    val filteredTools = remember(searchQuery, selectedCategory, viewModel.studioDirectory) {
        viewModel.studioDirectory.filter { tool ->
            val matchesCategory = selectedCategory == "All" || tool.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                tool.title.contains(searchQuery, ignoreCase = true) ||
                tool.description.contains(searchQuery, ignoreCase = true) ||
                tool.category.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Bar Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                }
                Column {
                    Text(
                        text = viewModel.t("CineSpark AI", "सिनेस्पार्क एआई"),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "cinesparkai.com • ${profile.tier.label}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .clickable { viewModel.openOnboarding() }
                        .testTag("tour_badge")
                ) {
                    Text(
                        text = viewModel.t("Guide", "गाइड"),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .clickable { viewModel.navigateTo("pricing") }
                        .testTag("credits_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                        Text(
                            text = if (profile.role == UserRole.ADMIN_MASTER) "∞" else "${profile.credits}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Box {
                    IconButton(
                        onClick = { viewModel.navigateTo("notifications_center") },
                        modifier = Modifier.testTag("notifications_button")
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = MaterialTheme.colorScheme.onBackground)
                    }
                    if (unreadCount > 0) {
                        Badge(modifier = Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 6.dp)) {
                            Text("$unreadCount", fontSize = 9.sp)
                        }
                    }
                }
            }
        }

        // Transparent AI Status Banner
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (viewModel.isAiCloudConnected) Icons.Default.CloudDone else Icons.Default.Info,
                    contentDescription = null,
                    tint = if (viewModel.isAiCloudConnected) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${viewModel.aiStatusNotice} (${language.code.uppercase()} / ${currency.code})",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Hero Banner Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF4F46E5), Color(0xFF9333EA), Color(0xFFEC4899))
                    )
                )
                .clickable { viewModel.navigateTo("camera_studio") }
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.4f)
                    ) {
                        Text(
                            text = viewModel.t("LIVE DEVICE CAMERA & EDITING", "लाइव कैमरा और एडिटिंग"),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = viewModel.t("CineSpark AI Creative Super Studio", "सिनेस्पार्क एआई क्रिएटिव सुपर स्टूडियो"),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = viewModel.t(
                            "Live CameraX preview, ColorMatrix photo retouching, multi-track video & TTS audio.",
                            "लाइव कैमरा, फोटो एडिटिंग, मल्टी-ट्रैक वीडियो और वॉइस स्टूडियो।"
                        ),
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.navigateTo("tools_hub") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(36.dp).testTag("open_30_tools_hub_btn")
                    ) {
                        Text(viewModel.t("30+ AI Tools", "30+ टूल्स"), color = Color(0xFF4F46E5), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { viewModel.navigateTo("one_prompt_movie") },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.height(36.dp).testTag("open_one_prompt_hero")
                    ) {
                        Text(viewModel.t("1-Prompt Movie", "1-प्रॉम्प्ट मूवी"), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }

        // Quick Special Systems Strip
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { viewModel.navigateTo("tools_hub") },
                modifier = Modifier.weight(1f).testTag("quick_30_tools_btn")
            ) {
                Text("30 Tools", fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = { viewModel.navigateTo("creative_os") },
                modifier = Modifier.weight(1f).testTag("quick_creative_os_btn")
            ) {
                Text("Creative OS", fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = { viewModel.navigateTo("future_platform") },
                modifier = Modifier.weight(1f).testTag("quick_future_hub_btn")
            ) {
                Text("Future Hub", fontSize = 11.sp)
            }
        }

        // Global Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(viewModel.t("Search all 18 studios, editors, support & admin tools...", "सभी 18 स्टूडियो और टूल खोजें..."), fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear Search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().testTag("home_search_input")
        )

        // Category Filter Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category, fontSize = 11.sp) }
                )
            }
        }

        // Complete Studio Directory
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = viewModel.t("All Studio Tools (${filteredTools.size})", "सभी स्टूडियो टूल्स (${filteredTools.size})"),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (profile.role == UserRole.ADMIN_MASTER) {
                TextButton(onClick = { viewModel.navigateTo("admin_dashboard") }, modifier = Modifier.testTag("home_admin_shortcut")) {
                    Text("Admin Center", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        val paidSubsEnabled by viewModel.paidSubscriptionsEnabled.collectAsState()
        filteredTools.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { tool ->
                    val isAdmin = profile.role == UserRole.ADMIN_MASTER
                    val isLocked = !isAdmin && (
                        (tool.requiredTier == SubscriptionTier.ADMIN_MASTER) ||
                        (paidSubsEnabled && (
                            (tool.requiredTier == SubscriptionTier.ULTIMATE && profile.tier != SubscriptionTier.ULTIMATE) ||
                            (tool.requiredTier == SubscriptionTier.PREMIUM && profile.tier == SubscriptionTier.FREE)
                        ))
                    )
                    DirectoryToolCard(
                        title = tool.title,
                        description = tool.description,
                        tierLabel = if (isAdmin) "Unlocked" else if (!paidSubsEnabled && tool.requiredTier != SubscriptionTier.ADMIN_MASTER) "Free" else tool.requiredTier.label,
                        isLocked = isLocked,
                        icon = iconForRoute(tool.route),
                        accent = accentForCategory(tool.category),
                        modifier = Modifier.weight(1f).testTag("tool_card_${tool.route}")
                    ) {
                        if (isLocked && tool.requiredTier != SubscriptionTier.ADMIN_MASTER) {
                            viewModel.navigateTo("pricing")
                        } else {
                            viewModel.navigateTo(tool.route)
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Recent Creations Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = viewModel.t("Recent Masterpieces", "हाल के प्रोजेक्ट्स"),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = { viewModel.navigateTo("projects") }) {
                Text(text = viewModel.t("View All", "सभी देखें"), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(creations) { item ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .width(240.dp)
                        .height(190.dp)
                        .clickable { viewModel.navigateTo("projects") }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = item.thumbnailUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                                        startY = 90f
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f)
                            ) {
                                Text(
                                    text = item.resolution,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                            IconButton(
                                onClick = { viewModel.toggleLike(item.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (item.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (item.isLiked) Color(0xFFEF4444) else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Text(
                                text = item.createdAt,
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.75f),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
    }
}

@Composable
private fun DirectoryToolCard(
    title: String,
    description: String,
    tierLabel: String,
    isLocked: Boolean,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .height(126.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isLocked) MaterialTheme.colorScheme.errorContainer else accent.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = if (isLocked) "$tierLabel 🔒" else tierLabel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isLocked) MaterialTheme.colorScheme.error else accent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = description,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    lineHeight = 13.sp
                )
            }
        }
    }
}

private fun iconForRoute(route: String): ImageVector = when (route) {
    "video_studio" -> Icons.Default.Movie
    "photo_studio" -> Icons.Default.PhotoCamera
    "video_editor" -> Icons.Default.Timeline
    "camera_studio" -> Icons.Default.Videocam
    "audio_studio" -> Icons.Default.Mic
    "threed_studio" -> Icons.Default.ViewInAr
    "movie_maker" -> Icons.Default.MovieCreation
    "super_assistant" -> Icons.Default.SmartToy
    "character_vault" -> Icons.Default.Face
    "render_farm" -> Icons.Default.CloudSync
    "creator_tools" -> Icons.Default.AutoFixHigh
    "projects" -> Icons.Default.Folder
    "pricing" -> Icons.Default.WorkspacePremium
    "account" -> Icons.Default.Person
    "support_center" -> Icons.Default.SupportAgent
    "notifications_center" -> Icons.Default.Notifications
    "admin_dashboard" -> Icons.Default.AdminPanelSettings
    else -> Icons.Default.AutoAwesome
}

private fun accentForCategory(category: String): Color = when (category) {
    "Video" -> Color(0xFF6366F1)
    "Photo" -> Color(0xFFF59E0B)
    "Editor" -> Color(0xFF10B981)
    "Camera" -> Color(0xFFEF4444)
    "Audio" -> Color(0xFF8B5CF6)
    "3D" -> Color(0xFF06B6D4)
    "Production" -> Color(0xFFEC4899)
    "AI Agent" -> Color(0xFF4F46E5)
    "Creator" -> Color(0xFFE11D48)
    "Storage" -> Color(0xFF3B82F6)
    "Support" -> Color(0xFF14B8A6)
    "Admin" -> Color(0xFFEF4444)
    else -> Color(0xFF9333EA)
}
