package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AttachmentEntity
import com.example.data.model.NoteType
import com.example.domain.service.AIToolAction
import com.example.domain.service.SupportedLanguages
import com.example.ui.components.AttachmentItemCard
import com.example.ui.components.CreateEditFolderDialog
import com.example.ui.components.FolderPickerDialog
import com.example.ui.components.NoteInfoDialog
import com.example.ui.components.OCRWorkflowDialog
import com.example.ui.components.ReminderDialog
import com.example.ui.components.SetPinDialog
import com.example.ui.components.VersionHistoryDialog
import com.example.ui.components.VoiceRecorderCard
import com.example.ui.theme.LocalThemeProperties
import com.example.viewmodel.EditorViewModel
import com.example.viewmodel.SaveState
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    noteId: String?,
    initialType: NoteType?,
    onNavigateBack: () -> Unit,
    onNavigateToNewNote: (String) -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(noteId) {
        viewModel.initNote(noteId, initialType)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val themeProps = LocalThemeProperties.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showMoreMenu by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showAiBottomSheet by remember { mutableStateOf(false) }
    var showTypePicker by remember { mutableStateOf(false) }
    var showFolderPicker by remember { mutableStateOf(false) }
    var showCreateFolderDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }

    // Media picker launcher
    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.addAttachmentFromUri(context, it)
        }
    }

    // Camera launcher for OCR or Image note
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            val file = File(context.cacheDir, "camera_ocr_${System.currentTimeMillis()}.jpg")
            try {
                FileOutputStream(file).use { out ->
                    it.compress(Bitmap.CompressFormat.JPEG, 90, out)
                }
                viewModel.startOcrFromPath(file.absolutePath)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Mic permission launcher
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startVoiceRecording()
        }
    }

    LaunchedEffect(uiState.infoSnackbar) {
        uiState.infoSnackbar?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val backgroundColor = if (uiState.colorAccent != 0L) {
        Color(uiState.colorAccent)
    } else {
        MaterialTheme.colorScheme.background
    }

    val currentFolder = uiState.availableFolders.find { it.id == uiState.folderId }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = backgroundColor,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = backgroundColor
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("editor_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Autosave indicator badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when (uiState.saveState) {
                                SaveState.SAVING -> MaterialTheme.colorScheme.primaryContainer
                                SaveState.SAVED -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                SaveState.UNSAVED -> MaterialTheme.colorScheme.errorContainer
                            },
                            modifier = Modifier.padding(vertical = 2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                if (uiState.saveState == SaveState.SAVING) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(10.dp),
                                        strokeWidth = 1.5.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = when (uiState.saveState) {
                                        SaveState.SAVING -> "Saving..."
                                        SaveState.SAVED -> "Saved"
                                        SaveState.UNSAVED -> "Unsaved"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = when (uiState.saveState) {
                                        SaveState.SAVING -> MaterialTheme.colorScheme.onPrimaryContainer
                                        SaveState.SAVED -> MaterialTheme.colorScheme.onSurfaceVariant
                                        SaveState.UNSAVED -> MaterialTheme.colorScheme.onErrorContainer
                                    }
                                )
                            }
                        }

                        // Folder chip
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (currentFolder != null) Color(currentFolder.colorHex).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.clickable { showFolderPicker = true }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Folder,
                                    contentDescription = null,
                                    modifier = Modifier.size(12.dp),
                                    tint = if (currentFolder != null) Color(currentFolder.colorHex) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = currentFolder?.name ?: "No Folder",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                                    color = if (currentFolder != null) Color(currentFolder.colorHex) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.undo() }, enabled = uiState.canUndo) {
                        Icon(
                            Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Undo",
                            tint = if (uiState.canUndo) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }
                    IconButton(onClick = { viewModel.redo() }, enabled = uiState.canRedo) {
                        Icon(
                            Icons.AutoMirrored.Filled.Redo,
                            contentDescription = "Redo",
                            tint = if (uiState.canRedo) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }
                    IconButton(onClick = { showReminderDialog = true }) {
                        Icon(
                            Icons.Default.Alarm,
                            contentDescription = "Set Reminder",
                            tint = if (uiState.reminderTime != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { showAiBottomSheet = true }, modifier = Modifier.testTag("ai_tools_button")) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "AI Tools", tint = Color(0xFF9333EA))
                    }
                    IconButton(onClick = { showMoreMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }

                    // More Options Dropdown
                    DropdownMenu(
                        expanded = showMoreMenu,
                        onDismissRequest = { showMoreMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (uiState.isPinned) "Unpin note" else "Pin note to top") },
                            leadingIcon = { Icon(if (uiState.isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin, contentDescription = null) },
                            onClick = { viewModel.togglePin(); showMoreMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(if (uiState.isFavorite) "Remove from favorites" else "Add to favorites") },
                            leadingIcon = { Icon(if (uiState.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder, contentDescription = null) },
                            onClick = { viewModel.toggleFavorite(); showMoreMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Move to Folder") },
                            leadingIcon = { Icon(Icons.Default.Folder, contentDescription = null) },
                            onClick = { showFolderPicker = true; showMoreMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Scan Document (OCR)") },
                            leadingIcon = { Icon(Icons.Default.DocumentScanner, contentDescription = null) },
                            onClick = { cameraLauncher.launch(null); showMoreMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Translate Note") },
                            leadingIcon = { Icon(Icons.Default.Translate, contentDescription = null) },
                            onClick = { viewModel.openTranslationDialog(); showMoreMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Version History (${uiState.versions.size})") },
                            leadingIcon = { Icon(Icons.Default.History, contentDescription = null) },
                            onClick = { showHistoryDialog = true; showMoreMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Note Details & Stats") },
                            leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                            onClick = { showInfoDialog = true; showMoreMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Change Note Type (${uiState.noteType.name})") },
                            leadingIcon = { Icon(Icons.Default.Title, contentDescription = null) },
                            onClick = { showTypePicker = true; showMoreMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Color Accent") },
                            leadingIcon = { Icon(Icons.Default.Palette, contentDescription = null) },
                            onClick = { showColorPicker = true; showMoreMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(if (uiState.isLocked) "Manage Note PIN" else "Lock with PIN") },
                            leadingIcon = { Icon(if (uiState.isLocked) Icons.Default.LockOpen else Icons.Default.Lock, contentDescription = null) },
                            onClick = { showPinDialog = true; showMoreMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(if (uiState.isArchived) "Unarchive note" else "Archive note") },
                            leadingIcon = { Icon(Icons.Default.Archive, contentDescription = null) },
                            onClick = { viewModel.toggleArchive(); showMoreMenu = false }
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.imePadding()) {
                    // Rich text formatting and Quick Attachment toolbar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Quick Media Add buttons
                        FormatToolbarButton(Icons.Default.Mic, "Record Voice Memo") {
                            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                        FormatToolbarButton(Icons.Default.Image, "Attach Image") {
                            mediaPickerLauncher.launch("image/*")
                        }
                        FormatToolbarButton(Icons.Default.CameraAlt, "Camera OCR") {
                            cameraLauncher.launch(null)
                        }
                        FormatToolbarButton(Icons.Default.AttachFile, "Attach Document") {
                            mediaPickerLauncher.launch("*/*")
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Formatting
                        FormatToolbarButton(Icons.Default.FormatBold, "Bold") { viewModel.insertFormatting("**") }
                        FormatToolbarButton(Icons.Default.FormatItalic, "Italic") { viewModel.insertFormatting("*") }
                        FormatToolbarButton(Icons.Default.FormatSize, "Heading") { viewModel.insertFormatting("# ") }
                        FormatToolbarButton(Icons.Default.FormatListBulleted, "Bullet") { viewModel.insertFormatting("• ") }
                        FormatToolbarButton(Icons.Default.FormatQuote, "Quote") { viewModel.insertFormatting("> ") }
                        FormatToolbarButton(Icons.Default.Code, "Code") { viewModel.insertFormatting("```\n", "\n```") }
                    }

                    // Metadata footer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Modified ${SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(uiState.lastModifiedAt))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${uiState.wordCount} words  •  ${uiState.characterCount} chars",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Active Voice Recorder Card (if recording)
            if (uiState.isRecordingAudio) {
                VoiceRecorderCard(
                    isRecording = uiState.isRecordingAudio,
                    isPaused = uiState.isRecordingPaused,
                    durationMs = uiState.recordingDurationMs,
                    onPauseResume = { viewModel.pauseResumeVoiceRecording() },
                    onSave = { viewModel.stopVoiceRecording() },
                    onCancel = { viewModel.cancelVoiceRecording() }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Color Accent Selector Bar (collapsible)
            if (showColorPicker) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(10.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Palette:", style = MaterialTheme.typography.labelSmall)
                        val colors = listOf(0x00000000L, 0xFFFFF9C4L, 0xFFE1F5FEL, 0xFFE8F5E9L, 0xFFFCE4ECL, 0xFFEDE7F6L, 0xFFFFF3E0L, 0xFFE0F2F1L)
                        colors.forEach { col ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(if (col == 0L) MaterialTheme.colorScheme.surfaceVariant else Color(col))
                                    .clickable {
                                        viewModel.setColorAccent(col)
                                        showColorPicker = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState.colorAccent == col) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            // Tag Pills Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                uiState.availableTags.forEach { tag ->
                    val isSelected = uiState.tags.contains(tag.name)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.clickable { viewModel.toggleTag(tag.name) }
                    ) {
                        Text(
                            text = "#${tag.name}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title Field
            BasicTextField(
                value = uiState.title,
                onValueChange = { viewModel.onTitleChange(it) },
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 24.sp
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                decorationBox = { innerTextField ->
                    if (uiState.title.isEmpty()) {
                        Text(
                            text = "Title",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                fontSize = 24.sp
                            )
                        )
                    }
                    innerTextField()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("editor_title_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Attachments Section (if any)
            if (uiState.attachments.isNotEmpty()) {
                Text(
                    text = "Attachments (${uiState.attachments.size})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    uiState.attachments.forEach { attachment ->
                        AttachmentItemCard(
                            attachment = attachment,
                            isPlaying = uiState.playingAudioUri == attachment.localUri,
                            playbackCurrentMs = uiState.audioPlaybackCurrentMs,
                            playbackTotalMs = uiState.audioPlaybackTotalMs,
                            onPlayPauseAudio = { uri -> viewModel.playAudio(uri) },
                            onTranscribeAudio = { att -> viewModel.transcribeAudioAttachment(att) },
                            onRename = { att, newName -> viewModel.renameAttachment(att, newName) },
                            onDelete = { att -> viewModel.deleteAttachment(att) },
                            onOcrImage = if (attachment.mimeType.startsWith("image")) {
                                { att -> viewModel.startOcrFromPath(att.localUri) }
                            } else null
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Note Type Specific Body Area
            when (uiState.noteType) {
                NoteType.CHECKLIST -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        uiState.checklistItems.forEachIndexed { index, item ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                            ) {
                                IconButton(
                                    onClick = { viewModel.updateChecklistItem(item.id, item.text, !item.isChecked) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (item.isChecked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                        contentDescription = null,
                                        tint = if (item.isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                BasicTextField(
                                    value = item.text,
                                    onValueChange = { newText -> viewModel.updateChecklistItem(item.id, newText, item.isChecked) },
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                        textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (item.isChecked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 4.dp)
                                )

                                IconButton(
                                    onClick = { viewModel.deleteChecklistItem(item.id) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Delete item", modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        // Add new checklist item button
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.addChecklistItem("") }
                                .padding(vertical = 8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "List item",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                NoteType.TRANSLATION -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Original Text (${SupportedLanguages.getName(uiState.sourceLanguage)}):",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        BasicTextField(
                            value = uiState.content,
                            onValueChange = { viewModel.onContentChange(it) },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 16.sp,
                                lineHeight = 24.sp
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            decorationBox = { innerTextField ->
                                if (uiState.content.isEmpty()) {
                                    Text(
                                        text = "Write text in original language...",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                        )
                                    )
                                }
                                innerTextField()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Live Translation Trigger Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Target: ${SupportedLanguages.getName(uiState.targetLanguage)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF16A34A)
                            )
                            Button(
                                onClick = { viewModel.performTranslation(uiState.content) },
                                modifier = Modifier.testTag("translate_action_button")
                            ) {
                                Icon(Icons.Default.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Translate")
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        uiState.translationMetadata?.let { meta ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, Color(0xFF16A34A).copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = meta.translatedText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Translated via ${meta.provider}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {
                    // Standard / Rich Text / AI Note / Voice / OCR Note
                    BasicTextField(
                        value = uiState.content,
                        onValueChange = { viewModel.onContentChange(it) },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 16.sp,
                            lineHeight = 24.sp
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        decorationBox = { innerTextField ->
                            if (uiState.content.isEmpty()) {
                                Text(
                                    text = "Start typing your note...",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                                        fontSize = 16.sp
                                    )
                                )
                            }
                            innerTextField()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(350.dp)
                            .testTag("editor_content_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    // OCR Workflow Dialog
    if (uiState.showOcrDialog) {
        OCRWorkflowDialog(
            isProcessing = uiState.isOcrProcessing,
            ocrResult = uiState.ocrResult,
            translatedText = uiState.ocrTranslatedText,
            sourceLang = uiState.ocrSourceLang,
            targetLang = uiState.ocrTargetLang,
            errorMessage = uiState.ocrErrorMessage,
            onTranslate = { src, tgt -> viewModel.translateOcrText(src, tgt) },
            onInsertOriginal = { viewModel.applyOcrInsertOriginal() },
            onInsertTranslation = { viewModel.applyOcrInsertTranslation() },
            onCreateNewNote = {
                viewModel.applyOcrCreateNote { newId ->
                    onNavigateToNewNote(newId)
                }
            },
            onDismiss = { viewModel.dismissOcrDialog() }
        )
    }

    // Folder Picker Sheet
    if (showFolderPicker) {
        FolderPickerDialog(
            folders = uiState.availableFolders,
            selectedFolderId = uiState.folderId,
            onSelectFolder = { folderId ->
                viewModel.setFolder(folderId)
                showFolderPicker = false
            },
            onCreateFolderClick = {
                showFolderPicker = false
                showCreateFolderDialog = true
            },
            onDismiss = { showFolderPicker = false }
        )
    }

    // Create Folder Dialog
    if (showCreateFolderDialog) {
        CreateEditFolderDialog(
            folderToEdit = null,
            onDismiss = { showCreateFolderDialog = false },
            onSave = { name, desc, color ->
                viewModel.createNewFolderAndMove(name, desc, color)
                showCreateFolderDialog = false
            },
            onDelete = {}
        )
    }

    // Reminder Dialog
    if (showReminderDialog) {
        ReminderDialog(
            initialTimeMillis = uiState.reminderTime,
            initialRepeat = uiState.reminderRepeat,
            onSaveReminder = { time, repeat ->
                viewModel.setReminder(time, repeat)
                showReminderDialog = false
            },
            onRemoveReminder = {
                viewModel.removeReminder()
                showReminderDialog = false
            },
            onDismiss = { showReminderDialog = false }
        )
    }

    // Version History Dialog
    if (showHistoryDialog) {
        VersionHistoryDialog(
            versions = uiState.versions,
            onRestoreVersion = { version ->
                viewModel.restoreVersion(version)
                showHistoryDialog = false
            },
            onDismiss = { showHistoryDialog = false }
        )
    }

    // Note Details Info Dialog
    if (showInfoDialog) {
        NoteInfoDialog(
            state = uiState,
            folderName = currentFolder?.name,
            onDismiss = { showInfoDialog = false }
        )
    }

    // AI Tools Bottom Sheet
    if (showAiBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAiBottomSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF9333EA), modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = "AI Writing Assistant", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = "Powered by ${uiState.activeAiProvider?.name ?: "Gemini"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(text = "Quick Tools", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AIToolAction.values().forEach { action ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable {
                                showAiBottomSheet = false
                                viewModel.executeAiTool(action, null)
                            }
                        ) {
                            Text(
                                text = action.displayName,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }
    }

    // AI Result Preview Dialog
    if (uiState.showAiPreviewDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissAiPreview() },
            icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF9333EA)) },
            title = { Text(text = "AI Result", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (uiState.isAiWorking) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 16.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Processing note with AI...")
                        }
                    } else if (uiState.aiErrorMessage != null) {
                        Text(
                            text = "Error: ${uiState.aiErrorMessage}",
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(8.dp)
                        ) {
                            Text(
                                text = uiState.aiResultText ?: "",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (!uiState.isAiWorking && uiState.aiResultText != null) {
                    Row {
                        TextButton(onClick = { viewModel.applyAiResultInsert() }) {
                            Text("Insert")
                        }
                        Button(onClick = { viewModel.applyAiResultReplace() }) {
                            Text("Replace")
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissAiPreview() }) {
                    Text("Close")
                }
            }
        )
    }

    // Translation Sheet Dialog
    if (uiState.showTranslationDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissTranslationDialog() },
            icon = { Icon(Icons.Default.Translate, contentDescription = null, tint = Color(0xFF16A34A)) },
            title = { Text(text = "Translation Tool", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Target Language:")
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = SupportedLanguages.getName(uiState.targetLanguage),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (uiState.isTranslating) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 16.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Translating note...")
                        }
                    } else if (uiState.translationErrorMessage != null) {
                        Text(text = "Error: ${uiState.translationErrorMessage}", color = MaterialTheme.colorScheme.error)
                    } else if (uiState.translationResultText != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(8.dp)
                        ) {
                            Text(text = uiState.translationResultText ?: "", style = MaterialTheme.typography.bodyMedium)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.performTranslation(uiState.content) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Translate Note Now")
                        }
                    }
                }
            },
            confirmButton = {
                if (uiState.translationResultText != null) {
                    Row {
                        TextButton(onClick = { viewModel.applyTranslationInsert() }) {
                            Text("Insert")
                        }
                        Button(onClick = { viewModel.applyTranslationReplace() }) {
                            Text("Replace")
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissTranslationDialog() }) {
                    Text("Close")
                }
            }
        )
    }

    // Set PIN dialog
    if (showPinDialog) {
        SetPinDialog(
            currentPin = uiState.pinCode,
            onDismiss = { showPinDialog = false },
            onSavePin = { pin ->
                viewModel.setLock(pin != null, pin)
                showPinDialog = false
            }
        )
    }

    // Note Type Picker Dialog
    if (showTypePicker) {
        AlertDialog(
            onDismissRequest = { showTypePicker = false },
            title = { Text("Choose Note Type", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    NoteType.values().forEach { type ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setNoteType(type)
                                    showTypePicker = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = type.name.replace("_", " "),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = if (uiState.noteType == type) FontWeight.Bold else FontWeight.Normal,
                                    color = if (uiState.noteType == type) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            )
                            if (uiState.noteType == type) {
                                Spacer(modifier = Modifier.weight(1f))
                                Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTypePicker = false }) { Text("Close") }
            }
        )
    }
}

@Composable
fun FormatToolbarButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(36.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
