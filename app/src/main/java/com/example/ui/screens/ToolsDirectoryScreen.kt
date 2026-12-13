package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.SubscriptionTier
import com.example.data.UserRole
import com.example.viewmodel.CineSparkViewModel

@Composable
fun ToolsDirectoryScreen(viewModel: CineSparkViewModel) {
    val profile by viewModel.userProfile.collectAsState()
    val overrides by viewModel.toolTierOverrides.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedPart by remember { mutableStateOf("All 30 Tools") }

    val parts = remember {
        listOf("All 30 Tools", "Part 1: 12 AI Tools", "Part 2: 15 Pro Tools", "Part 3: 3 Special AI Systems")
    }

    val filtered = remember(searchQuery, selectedPart, overrides) {
        viewModel.all30Tools.filter { tool ->
            (selectedPart == "All 30 Tools" || tool.partGroup == selectedPart) &&
                (searchQuery.isBlank() ||
                    tool.title.contains(searchQuery, ignoreCase = true) ||
                    tool.description.contains(searchQuery, ignoreCase = true) ||
                    tool.category.contains(searchQuery, ignoreCase = true))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("tools_hub_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Column {
                    Text("30+ AI Tools Super Hub", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("${filtered.size} tools shown • Role: ${profile.tier.label}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search all 30 CineSpark AI & Pro tools...", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("tools_hub_search")
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(parts) { part ->
                FilterChip(
                    selected = selectedPart == part,
                    onClick = { selectedPart = part },
                    label = { Text(part, fontSize = 11.sp) }
                )
            }
        }

        val paidSubsEnabled by viewModel.paidSubscriptionsEnabled.collectAsState()
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
            items(filtered, key = { it.id }) { tool ->
                val requiredTier = viewModel.effectiveTierFor(tool)
                val isAdmin = profile.role == UserRole.ADMIN_MASTER
                val isLocked = !isAdmin && (
                    (requiredTier == SubscriptionTier.ADMIN_MASTER) ||
                    (paidSubsEnabled && (
                        (requiredTier == SubscriptionTier.ULTIMATE && profile.tier != SubscriptionTier.ULTIMATE) ||
                        (requiredTier == SubscriptionTier.PREMIUM && profile.tier == SubscriptionTier.FREE)
                    ))
                )

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (isLocked) viewModel.navigateTo("pricing") else viewModel.navigateTo(tool.route)
                        }
                        .testTag("hub_item_${tool.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(tool.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isLocked) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = if (isLocked) "${requiredTier.label} 🔒" else if (isAdmin) "Admin Unlocked" else if (!paidSubsEnabled && requiredTier != SubscriptionTier.ADMIN_MASTER) "Free" else requiredTier.label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(tool.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${tool.partGroup} • ${tool.readinessLabel}", fontSize = 10.sp, color = Color(0xFF10B981))
                            Text(
                                text = if (isLocked) "Upgrade Plan ->" else "Launch ->",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
