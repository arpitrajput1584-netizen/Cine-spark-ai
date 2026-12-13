package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.viewmodel.CineSparkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterVaultScreen(viewModel: CineSparkViewModel) {
    val characters by viewModel.characters.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    var nameInput by remember { mutableStateOf("") }
    var descInput by remember { mutableStateOf("") }
    var rigInput by remember { mutableStateOf("Full Rig v4") }
    var voiceInput by remember { mutableStateOf("Aria (Warm Narrator)") }
    var consentChecked by remember { mutableStateOf(false) }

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
                IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("characters_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text("Character Memory Vault", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Button(onClick = { showAddDialog = true }, modifier = Modifier.testTag("add_character_btn")) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("New", fontSize = 12.sp)
            }
        }

        Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Consent & Likeness Policy: Only store original or explicitly consented character/voice likeness profiles.",
                fontSize = 11.sp,
                modifier = Modifier.padding(10.dp)
            )
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
            items(characters, key = { it.id }) { character ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = character.imageUrl,
                            contentDescription = character.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(character.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(character.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                            Text("${character.rigType} • Voice: ${character.voiceStyle}", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { viewModel.deleteCharacter(character.id) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Character", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Create Character Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, label = { Text("Character Name") }, singleLine = true)
                    OutlinedTextField(value = descInput, onValueChange = { descInput = it }, label = { Text("Visual & Outfit Description") })
                    OutlinedTextField(value = rigInput, onValueChange = { rigInput = it }, label = { Text("Rig Type") }, singleLine = true)
                    OutlinedTextField(value = voiceInput, onValueChange = { voiceInput = it }, label = { Text("Voice Style") }, singleLine = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = consentChecked, onCheckedChange = { consentChecked = it })
                        Text("Original character or explicit likeness consent verified", fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = nameInput.isNotBlank() && consentChecked,
                    onClick = {
                        viewModel.addCharacter(nameInput, descInput, rigInput, voiceInput, consentChecked)
                        nameInput = ""
                        descInput = ""
                        consentChecked = false
                        showAddDialog = false
                    }
                ) { Text("Save Character") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}
