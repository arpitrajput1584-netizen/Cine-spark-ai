package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CreationItem
import com.example.data.CreationType
import com.example.data.EnterpriseSystemMonitor
import com.example.viewmodel.CineSparkViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(viewModel: CineSparkViewModel) {
    val context = LocalContext.current
    val creations by viewModel.creations.collectAsState()
    val vaultItems by viewModel.vaultItems.collectAsState()
    val backupMessage by viewModel.backupMessage.collectAsState()
    val recoverableDraft by viewModel.recoverableDraftText.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("All") }
    var renamingItem by remember { mutableStateOf<CreationItem?>(null) }
    var renameInput by remember { mutableStateOf("") }
    var movingItem by remember { mutableStateOf<CreationItem?>(null) }
    var moveFolderInput by remember { mutableStateOf("") }

    var showCreateDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newFolder by remember { mutableStateOf("Client Work") }
    var newNotes by remember { mutableStateOf("") }
    var newType by remember { mutableStateOf(CreationType.TEXT_TO_VIDEO) }
    var newResolution by remember { mutableStateOf("1080p HD") }
    var workspaceBanner by remember { mutableStateOf<String?>(null) }

    val deviceHealth = remember(selectedTab) { EnterpriseSystemMonitor.captureDeviceHealth(context) }

    val assetPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val idx = vaultItems.size + 1
            viewModel.addImportedAssetToVault("Imported Media #$idx", "Media", uri.toString())
            workspaceBanner = "Imported device media asset into Asset Library."
        }
    }

    LaunchedEffect(Unit) {
        viewModel.restoreUnfinishedDraft(context)?.let { (title, folder, _) ->
            if (title.isNotBlank()) {
                workspaceBanner = "Found saved draft: '$title' ($folder). Tap Restore Draft to resume."
            }
        }
    }

    val folders = remember(creations) {
        listOf("All") + creations.map { it.folder }.distinct()
    }

    val filteredProjects = remember(creations, searchQuery, selectedFolder) {
        creations.filter { item ->
            (selectedFolder == "All" || item.folder == selectedFolder) &&
                (searchQuery.isBlank() || item.title.contains(searchQuery, ignoreCase = true) ||
                    item.folder.contains(searchQuery, ignoreCase = true))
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
                IconButton(onClick = { viewModel.navigateBack() }, modifier = Modifier.testTag("projects_back_btn")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onBackground)
                }
                Text("Projects & Asset Vault", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = { showCreateDialog = true },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("projects_create_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Project", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New", fontSize = 11.sp)
                }
                OutlinedButton(
                    onClick = { viewModel.createLocalBackup(context) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("projects_backup_btn")
                ) {
                    Text("Backup", fontSize = 11.sp)
                }
            }
        }

        // Autosave / Recovery Banner
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recoverableDraft?.let { "Autosaved Draft: $it" } ?: "Workspace Autosave Ready",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    workspaceBanner?.let {
                        Text(it, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
                TextButton(
                    onClick = {
                        val restored = viewModel.restoreUnfinishedDraft(context)
                        if (restored != null) {
                            newTitle = restored.first
                            newFolder = restored.second
                            newNotes = restored.third
                            showCreateDialog = true
                            workspaceBanner = "Restored unfinished draft '${restored.first}'."
                        } else {
                            workspaceBanner = "No unfinished draft saved yet."
                        }
                    },
                    modifier = Modifier.testTag("restore_draft_btn")
                ) {
                    Text("Restore Draft", fontSize = 11.sp)
                }
            }
        }

        backupMessage?.let { msg ->
            Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(msg, fontSize = 11.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { viewModel.clearBackupMessage() }) { Text("Dismiss", fontSize = 10.sp) }
                }
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Projects (${creations.size})") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Asset Library (${vaultItems.size})") })
        }

        if (selectedTab == 0) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search projects or folders...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("projects_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(folders) { folder ->
                    FilterChip(
                        selected = selectedFolder == folder,
                        onClick = { selectedFolder = folder },
                        label = { Text(folder, fontSize = 11.sp) }
                    )
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(filteredProjects, key = { it.id }) { item ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = item.thumbnailUrl,
                                    contentDescription = item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(10.dp))
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text("${item.resolution} • Folder: ${item.folder} • v${item.version}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    Text(item.createdAt, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        renamingItem = item
                                        renameInput = item.title
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Rename", fontSize = 10.sp)
                                }
                                OutlinedButton(
                                    onClick = {
                                        movingItem = item
                                        moveFolderInput = item.folder
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Folder", fontSize = 10.sp)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.duplicateProject(item.id) },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Clone", fontSize = 10.sp)
                                }
                                TextButton(onClick = { viewModel.deleteProject(item.id) }) {
                                    Text("Delete", fontSize = 10.sp, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Verified Device Storage Card + Import Asset
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    val usedMb = (deviceHealth.storageTotalMb - deviceHealth.storageFreeMb).coerceAtLeast(0L)
                    val progress = if (deviceHealth.storageTotalMb > 0) (usedMb.toFloat() / deviceHealth.storageTotalMb.toFloat()).coerceIn(0f, 1f) else 0f
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Device Storage Usage", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("${deviceHealth.storageFreeMb} MB Free / ${deviceHealth.storageTotalMb} MB", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                    Text("Cloud bucket sync (S3/GCS) awaits backend credentials; assets stored locally.", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(
                        onClick = { assetPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) },
                        modifier = Modifier.fillMaxWidth().testTag("import_asset_btn")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = "Import Asset", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import Media Asset (Photo Picker)", fontSize = 12.sp)
                    }
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxSize()) {
                items(vaultItems, key = { it.id }) { asset ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = asset.url,
                                contentDescription = asset.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(asset.name, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("${asset.type} • ${asset.size} • ${asset.folder}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            OutlinedButton(
                                onClick = {
                                    viewModel.reuseAssetInEditor(asset)
                                    workspaceBanner = "Added '${asset.name}' to Video Editor timeline."
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Reuse", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Workspace Project") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("Project Title") }, singleLine = true)
                    OutlinedTextField(value = newFolder, onValueChange = { newFolder = it }, label = { Text("Folder") }, singleLine = true)
                    OutlinedTextField(value = newNotes, onValueChange = { newNotes = it }, label = { Text("Draft Notes") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("720p HD", "1080p HD", "4K UHD").forEach { res ->
                            FilterChip(selected = newResolution == res, onClick = { newResolution = res }, label = { Text(res.substringBefore(" "), fontSize = 10.sp) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(CreationType.TEXT_TO_VIDEO, CreationType.AI_PHOTO, CreationType.AI_MOVIE).forEach { t ->
                            FilterChip(selected = newType == t, onClick = { newType = t }, label = { Text(t.name.substringAfter("_"), fontSize = 10.sp) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createNewProject(newTitle, newFolder, newType, newResolution)
                        viewModel.autosaveWorkspaceDraft(context, newTitle, newNotes, newFolder)
                        workspaceBanner = "Created project '$newTitle' & saved local draft checkpoint."
                        newTitle = ""
                        newNotes = ""
                        showCreateDialog = false
                    },
                    enabled = newTitle.isNotBlank()
                ) { Text("Create") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        viewModel.autosaveWorkspaceDraft(context, newTitle.ifBlank { "Untitled Draft" }, newNotes, newFolder)
                        workspaceBanner = "Saved draft to device filesDir."
                        showCreateDialog = false
                    }) { Text("Save Draft") }
                    TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
                }
            }
        )
    }

    renamingItem?.let { item ->
        AlertDialog(
            onDismissRequest = { renamingItem = null },
            title = { Text("Rename Project") },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    label = { Text("Project Title") },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.renameProject(item.id, renameInput)
                    renamingItem = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renamingItem = null }) { Text("Cancel") }
            }
        )
    }

    movingItem?.let { item ->
        AlertDialog(
            onDismissRequest = { movingItem = null },
            title = { Text("Move to Folder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = moveFolderInput,
                        onValueChange = { moveFolderInput = it },
                        label = { Text("Folder Name") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Sci-Fi Reels", "Movies", "Commercials", "Client Work").forEach { f ->
                            FilterChip(selected = moveFolderInput == f, onClick = { moveFolderInput = f }, label = { Text(f, fontSize = 10.sp) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (moveFolderInput.isNotBlank()) {
                        viewModel.moveProjectToFolder(item.id, moveFolderInput.trim())
                    }
                    movingItem = null
                }) { Text("Move") }
            },
            dismissButton = {
                TextButton(onClick = { movingItem = null }) { Text("Cancel") }
            }
        )
    }
}

