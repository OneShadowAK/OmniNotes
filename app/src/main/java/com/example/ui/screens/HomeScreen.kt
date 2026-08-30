package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.FolderEntity
import com.example.data.model.NoteEntity
import com.example.data.model.NoteType
import com.example.ui.components.CreateEditFolderDialog
import com.example.ui.components.FolderPickerDialog
import com.example.ui.components.NoteCard
import com.example.ui.components.NoteQuickActionSheet
import com.example.ui.components.PinUnlockDialog
import com.example.ui.components.ReminderDialog
import com.example.ui.components.ThemeAdaptiveHeader
import com.example.ui.theme.LocalThemeProperties
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.NoteFilter
import com.example.viewmodel.SortOption

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToEditor: (String, NoteType?) -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToTrash: () -> Unit,
    onNavigateToArchive: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val themeProps = LocalThemeProperties.current
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedNoteForActions by remember { mutableStateOf<NoteEntity?>(null) }
    var noteToMoveFolder by remember { mutableStateOf<NoteEntity?>(null) }
    var noteToScheduleReminder by remember { mutableStateOf<NoteEntity?>(null) }
    var lockedNoteToUnlock by remember { mutableStateOf<NoteEntity?>(null) }

    var showSortMenu by remember { mutableStateOf(false) }
    var showFabCreationMenu by remember { mutableStateOf(false) }
    var showAddTagDialog by remember { mutableStateOf(false) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var folderToEdit by remember { mutableStateOf<FolderEntity?>(null) }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            ThemeAdaptiveHeader(
                title = "OmniNotes",
                noteCount = uiState.activeNotes.size,
                userProfile = uiState.userProfile,
                isGridView = uiState.isGridView,
                onToggleView = { viewModel.toggleViewMode() },
                onSearchClick = onNavigateToSearch,
                onSortClick = { showSortMenu = true },
                onProfileClick = onNavigateToProfile,
                onSettingsClick = onNavigateToSettings
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                // Expanded Create Menu
                AnimatedVisibility(
                    visible = showFabCreationMenu,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        FabMenuItem(
                            icon = Icons.Default.Mic,
                            label = "Voice Memo Note",
                            color = Color(0xFF059669),
                            onClick = {
                                showFabCreationMenu = false
                                onNavigateToEditor("new", NoteType.VOICE)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FabMenuItem(
                            icon = Icons.Default.DocumentScanner,
                            label = "Scan Document (OCR)",
                            color = Color(0xFFEA580C),
                            onClick = {
                                showFabCreationMenu = false
                                onNavigateToEditor("new", NoteType.OCR_DOCUMENT)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FabMenuItem(
                            icon = Icons.Default.AutoAwesome,
                            label = "AI Assistant Note",
                            color = Color(0xFF9333EA),
                            onClick = {
                                showFabCreationMenu = false
                                onNavigateToEditor("new", NoteType.AI_ASSISTED)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FabMenuItem(
                            icon = Icons.Default.Translate,
                            label = "Translation Note",
                            color = Color(0xFF16A34A),
                            onClick = {
                                showFabCreationMenu = false
                                onNavigateToEditor("new", NoteType.TRANSLATION)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FabMenuItem(
                            icon = Icons.Default.Checklist,
                            label = "Checklist Note",
                            color = Color(0xFF0284C7),
                            onClick = {
                                showFabCreationMenu = false
                                onNavigateToEditor("new", NoteType.CHECKLIST)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FabMenuItem(
                            icon = Icons.Default.Edit,
                            label = "Rich Text Note",
                            color = Color(0xFFD97706),
                            onClick = {
                                showFabCreationMenu = false
                                onNavigateToEditor("new", NoteType.RICH_TEXT)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FabMenuItem(
                            icon = Icons.Default.Notes,
                            label = "Standard Note",
                            color = MaterialTheme.colorScheme.primary,
                            onClick = {
                                showFabCreationMenu = false
                                onNavigateToEditor("new", NoteType.STANDARD)
                            }
                        )
                    }
                }

                // Main FAB
                FloatingActionButton(
                    onClick = { showFabCreationMenu = !showFabCreationMenu },
                    shape = themeProps.fabShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("create_note_fab")
                ) {
                    Icon(
                        imageVector = if (showFabCreationMenu) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = "Create Note",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        bottomBar = {
            Surface(
                tonalElevation = 4.dp,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavTab(
                        icon = Icons.Default.Notes,
                        label = "Notes",
                        isSelected = uiState.currentFilter != NoteFilter.TRASH && uiState.currentFilter != NoteFilter.ARCHIVED,
                        onClick = { viewModel.setFilter(NoteFilter.ALL) }
                    )
                    BottomNavTab(
                        icon = Icons.Outlined.Archive,
                        label = "Archive (${uiState.archivedNotes.size})",
                        isSelected = false,
                        onClick = onNavigateToArchive
                    )
                    BottomNavTab(
                        icon = Icons.Outlined.Delete,
                        label = "Trash (${uiState.trashNotes.size})",
                        isSelected = false,
                        onClick = onNavigateToTrash
                    )
                    BottomNavTab(
                        icon = Icons.Default.Settings,
                        label = "Settings",
                        isSelected = false,
                        onClick = onNavigateToSettings
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Folders Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // All Folders Tab
                val isAllSelected = uiState.selectedFolderId == null
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isAllSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = if (isAllSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                    modifier = Modifier.clickable { viewModel.selectFolder(null) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (isAllSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "All Notes",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isAllSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // List Folders
                uiState.folders.forEach { folder ->
                    val isFolderSelected = uiState.selectedFolderId == folder.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isFolderSelected) Color(folder.colorHex).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = if (isFolderSelected) BorderStroke(1.dp, Color(folder.colorHex)) else null,
                        modifier = Modifier.combinedClickable(
                            onClick = {
                                if (isFolderSelected) viewModel.selectFolder(null) else viewModel.selectFolder(folder.id)
                            },
                            onLongClick = {
                                folderToEdit = folder
                            }
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(folder.colorHex))
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = folder.name,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isFolderSelected) Color(folder.colorHex) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // New Folder Button
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { showCreateFolderDialog = true }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(text = "Folder", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // Filter Pills Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterTabChip(
                    title = "All",
                    isSelected = uiState.currentFilter == NoteFilter.ALL && uiState.selectedTagFilter == null,
                    onClick = { viewModel.setFilter(NoteFilter.ALL) }
                )
                FilterTabChip(
                    title = "Pinned 📌",
                    isSelected = uiState.currentFilter == NoteFilter.PINNED,
                    onClick = { viewModel.setFilter(NoteFilter.PINNED) }
                )
                FilterTabChip(
                    title = "Favorites ❤️",
                    isSelected = uiState.currentFilter == NoteFilter.FAVORITES,
                    onClick = { viewModel.setFilter(NoteFilter.FAVORITES) }
                )
                FilterTabChip(
                    title = "Reminders ⏰",
                    isSelected = uiState.currentFilter == NoteFilter.REMINDERS,
                    onClick = { viewModel.setFilter(NoteFilter.REMINDERS) }
                )
                FilterTabChip(
                    title = "Voice 🎙️",
                    isSelected = uiState.currentFilter == NoteFilter.AUDIO,
                    onClick = { viewModel.setFilter(NoteFilter.AUDIO) }
                )
                FilterTabChip(
                    title = "Checklists ☑️",
                    isSelected = uiState.currentFilter == NoteFilter.CHECKLIST,
                    onClick = { viewModel.setFilter(NoteFilter.CHECKLIST) }
                )
                FilterTabChip(
                    title = "Translations 🌐",
                    isSelected = uiState.currentFilter == NoteFilter.TRANSLATION,
                    onClick = { viewModel.setFilter(NoteFilter.TRANSLATION) }
                )
                FilterTabChip(
                    title = "AI Notes ✨",
                    isSelected = uiState.currentFilter == NoteFilter.AI,
                    onClick = { viewModel.setFilter(NoteFilter.AI) }
                )
            }

            // Tags Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable { showAddTagDialog = true }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(text = "Tag", style = MaterialTheme.typography.labelSmall)
                    }
                }

                uiState.tags.forEach { tag ->
                    val isSelected = uiState.selectedTagFilter == tag.name
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.clickable {
                            if (isSelected) viewModel.setTagFilter(null) else viewModel.setTagFilter(tag.name)
                        }
                    ) {
                        Text(
                            text = "#${tag.name}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Notes Content Layout
            if (uiState.activeNotes.isEmpty()) {
                EmptyNotesView(
                    filter = uiState.currentFilter,
                    tagFilter = uiState.selectedTagFilter,
                    onCreateClick = { onNavigateToEditor("new", NoteType.STANDARD) }
                )
            } else {
                if (uiState.isGridView) {
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Adaptive(160.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 80.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalItemSpacing = 10.dp,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.activeNotes, key = { it.id }) { note ->
                            val folder = uiState.folders.find { it.id == note.folderId }
                            NoteCard(
                                note = note,
                                folderName = folder?.name,
                                folderColor = folder?.colorHex,
                                onClick = {
                                    if (note.isLocked) {
                                        lockedNoteToUnlock = note
                                    } else {
                                        onNavigateToEditor(note.id, null)
                                    }
                                },
                                onLongClick = { selectedNoteForActions = note },
                                onTogglePin = { viewModel.togglePin(note.id) },
                                onToggleFavorite = { viewModel.toggleFavorite(note.id) },
                                onToggleReminderDone = { viewModel.toggleReminderDone(note.id) }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.activeNotes, key = { it.id }) { note ->
                            val folder = uiState.folders.find { it.id == note.folderId }
                            NoteCard(
                                note = note,
                                folderName = folder?.name,
                                folderColor = folder?.colorHex,
                                onClick = {
                                    if (note.isLocked) {
                                        lockedNoteToUnlock = note
                                    } else {
                                        onNavigateToEditor(note.id, null)
                                    }
                                },
                                onLongClick = { selectedNoteForActions = note },
                                onTogglePin = { viewModel.togglePin(note.id) },
                                onToggleFavorite = { viewModel.toggleFavorite(note.id) },
                                onToggleReminderDone = { viewModel.toggleReminderDone(note.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Quick Action Bottom Sheet
    selectedNoteForActions?.let { note ->
        NoteQuickActionSheet(
            note = note,
            onDismiss = { selectedNoteForActions = null },
            onTogglePin = { viewModel.togglePin(note.id) },
            onToggleFavorite = { viewModel.toggleFavorite(note.id) },
            onToggleArchive = { viewModel.toggleArchive(note.id) },
            onDuplicate = { viewModel.duplicateNote(note) },
            onMoveToFolder = { noteToMoveFolder = note },
            onScheduleReminder = { noteToScheduleReminder = note },
            onMoveToTrash = { viewModel.moveToTrash(note.id) },
            onChangeColor = { viewModel.updateColorAccent(note.id, it) },
            onLockNote = {
                onNavigateToEditor(note.id, null)
            }
        )
    }

    // Folder Picker Sheet for Note Move
    noteToMoveFolder?.let { note ->
        FolderPickerDialog(
            folders = uiState.folders,
            selectedFolderId = note.folderId,
            onSelectFolder = { folderId ->
                viewModel.moveNoteToFolder(note.id, folderId)
                noteToMoveFolder = null
            },
            onCreateFolderClick = {
                noteToMoveFolder = null
                showCreateFolderDialog = true
            },
            onDismiss = { noteToMoveFolder = null }
        )
    }

    // Reminder Dialog from Quick Actions
    noteToScheduleReminder?.let { note ->
        ReminderDialog(
            initialTimeMillis = note.reminderTime,
            initialRepeat = note.reminderRepeat,
            onSaveReminder = { time, repeat ->
                viewModel.scheduleNoteReminder(note, time, repeat)
                noteToScheduleReminder = null
            },
            onRemoveReminder = {
                viewModel.removeNoteReminder(note.id)
                noteToScheduleReminder = null
            },
            onDismiss = { noteToScheduleReminder = null }
        )
    }

    // Create / Edit Folder Dialog
    if (showCreateFolderDialog || folderToEdit != null) {
        CreateEditFolderDialog(
            folderToEdit = folderToEdit,
            onDismiss = {
                showCreateFolderDialog = false
                folderToEdit = null
            },
            onSave = { name, desc, color ->
                if (folderToEdit != null) {
                    viewModel.renameFolder(folderToEdit!!, name)
                } else {
                    viewModel.createFolder(name, desc, color)
                }
                showCreateFolderDialog = false
                folderToEdit = null
            },
            onDelete = { id ->
                viewModel.deleteFolder(id, keepNotes = true)
                folderToEdit = null
            }
        )
    }

    // Unlock Locked Note Dialog
    lockedNoteToUnlock?.let { note ->
        PinUnlockDialog(
            correctPin = note.pinCode,
            onDismiss = { lockedNoteToUnlock = null },
            onSuccess = {
                val id = note.id
                lockedNoteToUnlock = null
                onNavigateToEditor(id, null)
            }
        )
    }

    // Sort Menu Dialog
    if (showSortMenu) {
        AlertDialog(
            onDismissRequest = { showSortMenu = false },
            title = { Text("Sort Notes", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    SortOption.values().forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setSortOption(option)
                                    showSortMenu = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.displayName,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (uiState.sortOption == option) FontWeight.Bold else FontWeight.Normal,
                                    color = if (uiState.sortOption == option) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            )
                            if (uiState.sortOption == option) {
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSortMenu = false }) { Text("Close") }
            }
        )
    }

    // Add Tag Dialog
    if (showAddTagDialog) {
        var newTagName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddTagDialog = false },
            title = { Text("Create New Tag", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newTagName,
                    onValueChange = { newTagName = it },
                    label = { Text("Tag name (e.g. Work, Ideas)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTagName.isNotBlank()) {
                            viewModel.addTag(newTagName.trim())
                            showAddTagDialog = false
                        }
                    }
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTagDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun FilterTabChip(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        border = if (!isSelected) BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant) else null,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.sp
            ),
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun FabMenuItem(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 3.dp,
            modifier = Modifier.padding(end = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        Surface(
            shape = CircleShape,
            color = color,
            shadowElevation = 4.dp,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(imageVector = icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun BottomNavTab(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 11.sp
            ),
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun EmptyNotesView(
    filter: NoteFilter,
    tagFilter: String?,
    onCreateClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "📝", fontSize = 48.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (tagFilter != null) "No notes tagged #$tagFilter" else "No notes found in ${filter.name.lowercase()}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap the '+' button below to create your first offline note, checklist, or voice memo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(onClick = onCreateClick) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Create Note")
            }
        }
    }
}
