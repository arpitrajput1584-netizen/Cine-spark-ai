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
import com.example.data.CreationType
import com.example.viewmodel.CineSparkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieMakerScreen(viewModel: CineSparkViewModel) {
    val characters by viewModel.characters.collectAsState()
    val featureFlags by viewModel.featureFlags.collectAsState()
    val safetyWarning by viewModel.safetyWarningMessage.collectAsState()

    val virtualProdEnabled = featureFlags.find { it.key == "beta_virtual_prod" }?.isEnabled ?: true

    var movieSynopsis by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("Sci-Fi Epic") }
    var selectedBackdrop by remember { mutableStateOf("Neon Alley Stage") }
    var selectedCastName by remember { mutableStateOf(characters.firstOrNull()?.name ?: "Aria Vanguard") }
    var storyboardScenes by remember {
        mutableStateOf(listOf("Scene 1: Establishing Drone Pan", "Scene 2: Hero Dialogue Close-Up"))
    }
    var newSceneTitle by remember { mutableStateOf("") }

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
                IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("movie_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text("AI Movie Maker & Virtual Prod", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
                Text("Storyboard", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
            }
        }

        // Virtual Production Green Screen Stage Card
        if (virtualProdEnabled) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Virtual Production & Chroma Stage", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .background(
                                when (selectedBackdrop) {
                                    "Chroma Green Screen" -> Color(0xFF059669)
                                    "Fantasy Temple" -> Color(0xFF7C3AED)
                                    else -> Color(0xFF1E1B4B)
                                },
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(selectedBackdrop, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Lead Cast: $selectedCastName", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Neon Alley Stage", "Fantasy Temple", "Chroma Green Screen").forEach { stage ->
                            FilterChip(selected = selectedBackdrop == stage, onClick = { selectedBackdrop = stage }, label = { Text(stage, fontSize = 10.sp) })
                        }
                    }

                    Text("Cast Character from Memory Vault", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        characters.take(3).forEach { ch ->
                            FilterChip(selected = selectedCastName == ch.name, onClick = { selectedCastName = ch.name }, label = { Text(ch.name, fontSize = 10.sp) })
                        }
                    }
                }
            }
        }

        // Storyboard & Script Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Movie Genre & Storyboard", fontSize = 14.sp, fontWeight = FontWeight.Bold)

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Sci-Fi Epic", "Fantasy", "Cyberpunk", "Drama").forEach { genre ->
                        FilterChip(selected = selectedGenre == genre, onClick = { selectedGenre = genre }, label = { Text(genre, fontSize = 10.sp) })
                    }
                }

                storyboardScenes.forEachIndexed { idx, scene ->
                    Text("${idx + 1}. $scene", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newSceneTitle,
                        onValueChange = { newSceneTitle = it },
                        placeholder = { Text("Add storyboard scene...", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = {
                        if (newSceneTitle.isNotBlank()) {
                            storyboardScenes = storyboardScenes + newSceneTitle.trim()
                            newSceneTitle = ""
                        }
                    }) {
                        Text("Add", fontSize = 11.sp)
                    }
                }

                OutlinedTextField(
                    value = movieSynopsis,
                    onValueChange = { movieSynopsis = it },
                    placeholder = { Text("Enter movie synopsis or director notes...") },
                    modifier = Modifier.fillMaxWidth().height(110.dp),
                    shape = RoundedCornerShape(10.dp)
                )

                Text(viewModel.aiStatusNotice, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Button(
                    onClick = {
                        viewModel.startAiGeneration(
                            title = movieSynopsis.take(30).ifBlank { "$selectedGenre Film" },
                            prompt = movieSynopsis.ifBlank { "$selectedGenre film starring $selectedCastName on $selectedBackdrop with ${storyboardScenes.size} scenes." },
                            type = CreationType.VIRTUAL_PRODUCTION,
                            resolution = "4K Cinematic"
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("produce_movie_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.MovieCreation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Generate Movie Production Plan", fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
