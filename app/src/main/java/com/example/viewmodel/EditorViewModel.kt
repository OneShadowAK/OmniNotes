package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.JsonHelper
import com.example.data.model.AIProviderConfigEntity
import com.example.data.model.AppSettingsEntity
import com.example.data.model.AttachmentEntity
import com.example.data.model.ChecklistItem
import com.example.data.model.FolderEntity
import com.example.data.model.NoteEntity
import com.example.data.model.NoteType
import com.example.data.model.NoteVersionEntity
import com.example.data.model.OCRMetadata
import com.example.data.model.TagEntity
import com.example.data.model.TranslationMetadata
import com.example.data.repository.AIProviderRepository
import com.example.data.repository.AttachmentRepository
import com.example.data.repository.FolderRepository
import com.example.data.repository.NoteRepository
import com.example.data.repository.NoteVersionRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.TagRepository
import com.example.domain.service.AIService
import com.example.domain.service.AIToolAction
import com.example.domain.service.AudioPlayerHelper
import com.example.domain.service.AudioRecorderHelper
import com.example.domain.service.OCRResult
import com.example.domain.service.OCRService
import com.example.domain.service.ReminderSchedulerHelper
import com.example.domain.service.SupportedLanguages
import com.example.domain.service.TranscriptionResult
import com.example.domain.service.TranscriptionService
import com.example.domain.service.TranslationService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.Stack
import java.util.UUID

enum class SaveState {
    SAVED,
    SAVING,
    UNSAVED
}

data class EditorUiState(
    val noteId: String = "",
    val title: String = "",
    val content: String = "",
    val noteType: NoteType = NoteType.STANDARD,
    val tags: List<String> = emptyList(),
    val availableTags: List<TagEntity> = emptyList(),
    val folderId: String? = null,
    val availableFolders: List<FolderEntity> = emptyList(),
    val colorAccent: Long = 0L,
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val isArchived: Boolean = false,
    val isLocked: Boolean = false,
    val pinCode: String? = null,
    val checklistItems: List<ChecklistItem> = emptyList(),
    val attachments: List<AttachmentEntity> = emptyList(),
    val versions: List<NoteVersionEntity> = emptyList(),
    val translationMetadata: TranslationMetadata? = null,
    val ocrMetadata: OCRMetadata? = null,
    val reminderTime: Long? = null,
    val reminderRepeat: String = "NONE",
    val isReminderDone: Boolean = false,
    val hasAudio: Boolean = false,
    val audioDurationMs: Long = 0L,
    val saveState: SaveState = SaveState.SAVED,
    val wordCount: Int = 0,
    val characterCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val lastModifiedAt: Long = System.currentTimeMillis(),
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    // Voice Recording & Playback State
    val isRecordingAudio: Boolean = false,
    val isRecordingPaused: Boolean = false,
    val recordingDurationMs: Long = 0L,
    val playingAudioUri: String? = null,
    val isAudioPlaying: Boolean = false,
    val audioPlaybackCurrentMs: Int = 0,
    val audioPlaybackTotalMs: Int = 0,
    // OCR Workflow State
    val isOcrProcessing: Boolean = false,
    val ocrResult: OCRResult? = null,
    val ocrTranslatedText: String? = null,
    val ocrSourceLang: String = "auto",
    val ocrTargetLang: String = "es",
    val ocrErrorMessage: String? = null,
    val showOcrDialog: Boolean = false,
    // Voice Transcription State
    val isTranscribing: Boolean = false,
    val transcriptionResult: TranscriptionResult? = null,
    val showTranscriptionDialog: Boolean = false,
    // AI Assistant State
    val isAiWorking: Boolean = false,
    val aiResultText: String? = null,
    val aiErrorMessage: String? = null,
    val showAiPreviewDialog: Boolean = false,
    // Translation State
    val isTranslating: Boolean = false,
    val translationResultText: String? = null,
    val translationErrorMessage: String? = null,
    val showTranslationDialog: Boolean = false,
    val sourceLanguage: String = "auto",
    val targetLanguage: String = "es",
    // Dialogs & Sheets
    val showReminderDialog: Boolean = false,
    val showVersionsDialog: Boolean = false,
    val showInfoDialog: Boolean = false,
    val showFolderPickerDialog: Boolean = false,
    val activeAiProvider: AIProviderConfigEntity? = null,
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val infoSnackbar: String? = null
)

class EditorViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    val noteRepository = NoteRepository(database.noteDao())
    val folderRepository = FolderRepository(database.folderDao(), database.noteDao())
    val attachmentRepository = AttachmentRepository(database.attachmentDao())
    val noteVersionRepository = NoteVersionRepository(database.noteVersionDao())
    val tagRepository = TagRepository(database.tagDao())
    val settingsRepository = SettingsRepository(database.appSettingsDao())
    val aiProviderRepository = AIProviderRepository(database.aiProviderDao())

    val translationService = TranslationService()
    val aiService = AIService()
    val ocrService = OCRService()
    val transcriptionService = TranscriptionService()

    private val audioRecorderHelper = AudioRecorderHelper()
    private val audioPlayerHelper = AudioPlayerHelper(viewModelScope)

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private val undoStack = Stack<Pair<String, String>>()
    private val redoStack = Stack<Pair<String, String>>()

    private var autosaveJob: Job? = null
    private var recordingTimerJob: Job? = null
    private var isInitialized = false

    init {
        viewModelScope.launch {
            tagRepository.allTags.collect { tags ->
                _uiState.value = _uiState.value.copy(availableTags = tags)
            }
        }
        viewModelScope.launch {
            folderRepository.allFolders.collect { folders ->
                _uiState.value = _uiState.value.copy(availableFolders = folders)
            }
        }
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                if (settings != null) {
                    _uiState.value = _uiState.value.copy(
                        settings = settings,
                        sourceLanguage = settings.defaultTranslationSource,
                        targetLanguage = settings.defaultTranslationTarget
                    )
                }
            }
        }
    }

    fun initNote(noteId: String?, initialType: NoteType? = null) {
        if (isInitialized && _uiState.value.noteId == noteId) return
        isInitialized = true

        viewModelScope.launch {
            val settings = settingsRepository.getSettingsSync() ?: AppSettingsEntity()
            val provider = aiProviderRepository.getProviderByIdSync(settings.selectedAiProviderId)
                ?: AIProviderConfigEntity(id = "gemini", name = "Google Gemini")

            _uiState.value = _uiState.value.copy(
                activeAiProvider = provider,
                settings = settings
            )

            if (!noteId.isNullOrBlank() && noteId != "new") {
                val note = noteRepository.getNoteByIdSync(noteId)
                if (note != null) {
                    val nType = try { NoteType.valueOf(note.noteType) } catch (e: Exception) { NoteType.STANDARD }
                    val checkList = JsonHelper.jsonToChecklist(note.checklistJson)
                    val transMeta = JsonHelper.jsonToTranslation(note.translationJson)
                    val ocrMeta = JsonHelper.jsonToOCRMetadata(note.ocrMetadataJson)
                    val tagList = if (note.tags.isBlank()) emptyList() else note.tags.split(",").map { it.trim() }

                    // Load attachments and versions
                    val attachments = attachmentRepository.getAttachmentsForNoteSync(note.id)
                    val versions = noteVersionRepository.getVersionsForNoteSync(note.id)

                    _uiState.value = _uiState.value.copy(
                        noteId = note.id,
                        title = note.title,
                        content = note.content,
                        noteType = nType,
                        tags = tagList,
                        folderId = note.folderId,
                        colorAccent = note.colorAccent,
                        isPinned = note.isPinned,
                        isFavorite = note.isFavorite,
                        isArchived = note.isArchived,
                        isLocked = note.isLocked,
                        pinCode = note.pinCode,
                        checklistItems = checkList,
                        attachments = attachments,
                        versions = versions,
                        translationMetadata = transMeta,
                        ocrMetadata = ocrMeta,
                        reminderTime = note.reminderTime,
                        reminderRepeat = note.reminderRepeat,
                        isReminderDone = note.isReminderDone,
                        hasAudio = note.hasAudio,
                        audioDurationMs = note.audioDurationMs,
                        saveState = SaveState.SAVED,
                        wordCount = note.wordCount,
                        characterCount = note.characterCount,
                        createdAt = note.createdAt,
                        lastModifiedAt = note.updatedAt
                    )
                    undoStack.clear()
                    redoStack.clear()

                    // Observe attachments
                    observeAttachmentsAndVersions(note.id)
                    return@launch
                }
            }

            // Create brand new note
            val newId = UUID.randomUUID().toString()
            val type = initialType ?: try { NoteType.valueOf(settings.defaultNoteType) } catch (e: Exception) { NoteType.STANDARD }
            val initialChecklist = if (type == NoteType.CHECKLIST) {
                listOf(ChecklistItem(text = "New task item", isChecked = false))
            } else emptyList()

            _uiState.value = _uiState.value.copy(
                noteId = newId,
                title = "",
                content = "",
                noteType = type,
                checklistItems = initialChecklist,
                attachments = emptyList(),
                versions = emptyList(),
                colorAccent = 0L,
                folderId = null,
                saveState = SaveState.SAVED,
                wordCount = 0,
                characterCount = 0,
                createdAt = System.currentTimeMillis(),
                lastModifiedAt = System.currentTimeMillis()
            )
            undoStack.clear()
            redoStack.clear()
            observeAttachmentsAndVersions(newId)
        }
    }

    private fun observeAttachmentsAndVersions(noteId: String) {
        viewModelScope.launch {
            attachmentRepository.getAttachmentsForNote(noteId).collect { atts ->
                _uiState.value = _uiState.value.copy(attachments = atts)
            }
        }
        viewModelScope.launch {
            noteVersionRepository.getVersionsForNote(noteId).collect { vers ->
                _uiState.value = _uiState.value.copy(versions = vers)
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        val current = _uiState.value
        recordUndoState(current.title, current.content)
        _uiState.value = current.copy(title = newTitle, saveState = SaveState.UNSAVED)
        triggerAutosave()
    }

    fun onContentChange(newContent: String) {
        val current = _uiState.value
        recordUndoState(current.title, current.content)
        val words = if (newContent.isBlank()) 0 else newContent.trim().split("\\s+".toRegex()).size
        _uiState.value = current.copy(
            content = newContent,
            wordCount = words,
            characterCount = newContent.length,
            saveState = SaveState.UNSAVED
        )
        triggerAutosave()
    }

    private fun recordUndoState(title: String, content: String) {
        undoStack.push(Pair(title, content))
        if (undoStack.size > 30) undoStack.removeAt(0)
        redoStack.clear()
        _uiState.value = _uiState.value.copy(canUndo = true, canRedo = false)
    }

    fun undo() {
        if (undoStack.isNotEmpty()) {
            val current = _uiState.value
            redoStack.push(Pair(current.title, current.content))
            val prev = undoStack.pop()
            val words = if (prev.second.isBlank()) 0 else prev.second.trim().split("\\s+".toRegex()).size
            _uiState.value = current.copy(
                title = prev.first,
                content = prev.second,
                wordCount = words,
                characterCount = prev.second.length,
                canUndo = undoStack.isNotEmpty(),
                canRedo = true,
                saveState = SaveState.UNSAVED
            )
            triggerAutosave()
        }
    }

    fun redo() {
        if (redoStack.isNotEmpty()) {
            val current = _uiState.value
            undoStack.push(Pair(current.title, current.content))
            val next = redoStack.pop()
            val words = if (next.second.isBlank()) 0 else next.second.trim().split("\\s+".toRegex()).size
            _uiState.value = current.copy(
                title = next.first,
                content = next.second,
                wordCount = words,
                characterCount = next.second.length,
                canUndo = true,
                canRedo = redoStack.isNotEmpty(),
                saveState = SaveState.UNSAVED
            )
            triggerAutosave()
        }
    }

    fun setNoteType(type: NoteType) {
        val current = _uiState.value
        val items = if (type == NoteType.CHECKLIST && current.checklistItems.isEmpty()) {
            listOf(ChecklistItem(text = "Task item", isChecked = false))
        } else current.checklistItems
        _uiState.value = current.copy(noteType = type, checklistItems = items, saveState = SaveState.UNSAVED)
        triggerAutosave()
    }

    fun setFolder(folderId: String?) {
        _uiState.value = _uiState.value.copy(folderId = folderId, saveState = SaveState.UNSAVED)
        triggerAutosave()
    }

    fun createNewFolderAndMove(name: String, description: String = "", colorHex: Long = 0xFF2563EB) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val folder = folderRepository.createFolder(name, description, colorHex)
            setFolder(folder.id)
            _uiState.value = _uiState.value.copy(infoSnackbar = "Moved to '${folder.name}'")
        }
    }

    fun pauseResumeVoiceRecording() {
        if (_uiState.value.isRecordingPaused) {
            resumeVoiceRecording()
        } else {
            pauseVoiceRecording()
        }
    }

    fun startOcrFromPath(path: String) {
        val file = File(path)
        if (file.exists()) {
            startOcrFromUri(Uri.fromFile(file))
        }
    }

    fun setColorAccent(color: Long) {
        _uiState.value = _uiState.value.copy(colorAccent = color, saveState = SaveState.UNSAVED)
        triggerAutosave()
    }

    fun togglePin() {
        val current = _uiState.value
        _uiState.value = current.copy(isPinned = !current.isPinned, saveState = SaveState.UNSAVED)
        triggerAutosave()
    }

    fun toggleFavorite() {
        val current = _uiState.value
        _uiState.value = current.copy(isFavorite = !current.isFavorite, saveState = SaveState.UNSAVED)
        triggerAutosave()
    }

    fun toggleArchive() {
        val current = _uiState.value
        _uiState.value = current.copy(isArchived = !current.isArchived, saveState = SaveState.UNSAVED)
        triggerAutosave()
    }

    fun setLock(isLocked: Boolean, pin: String?) {
        _uiState.value = _uiState.value.copy(isLocked = isLocked, pinCode = pin, saveState = SaveState.UNSAVED)
        triggerAutosave()
    }

    fun toggleTag(tagName: String) {
        val currentTags = _uiState.value.tags.toMutableList()
        if (currentTags.contains(tagName)) {
            currentTags.remove(tagName)
        } else {
            currentTags.add(tagName)
        }
        _uiState.value = _uiState.value.copy(tags = currentTags, saveState = SaveState.UNSAVED)
        triggerAutosave()
    }

    // Checklist operations
    fun addChecklistItem(text: String = "") {
        val items = _uiState.value.checklistItems + ChecklistItem(text = text, isChecked = false)
        _uiState.value = _uiState.value.copy(checklistItems = items, saveState = SaveState.UNSAVED)
        triggerAutosave()
    }

    fun updateChecklistItem(id: String, text: String, isChecked: Boolean) {
        val items = _uiState.value.checklistItems.map {
            if (it.id == id) it.copy(text = text, isChecked = isChecked) else it
        }
        _uiState.value = _uiState.value.copy(checklistItems = items, saveState = SaveState.UNSAVED)
        triggerAutosave()
    }

    fun deleteChecklistItem(id: String) {
        val items = _uiState.value.checklistItems.filter { it.id != id }
        _uiState.value = _uiState.value.copy(checklistItems = items, saveState = SaveState.UNSAVED)
        triggerAutosave()
    }

    // Formatting
    fun insertFormatting(prefix: String, suffix: String = prefix) {
        val content = _uiState.value.content
        val newContent = if (content.isBlank()) "$prefix$suffix" else "$content\n$prefix $suffix"
        onContentChange(newContent)
    }

    // Attachments
    fun addAttachmentFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val contentResolver = context.contentResolver
                val mimeType = contentResolver.getType(uri) ?: "application/octet-stream"
                var fileName = "attachment_${System.currentTimeMillis()}"

                val cursor = contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (nameIndex >= 0) {
                            fileName = it.getString(nameIndex)
                        }
                    }
                }

                // Copy to internal files directory for robust offline persistence
                val attachmentsDir = File(context.filesDir, "attachments").apply { if (!exists()) mkdirs() }
                val targetFile = File(attachmentsDir, "${System.currentTimeMillis()}_$fileName")

                contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                }

                val attachment = AttachmentEntity(
                    id = UUID.randomUUID().toString(),
                    noteId = _uiState.value.noteId,
                    fileName = fileName,
                    mimeType = mimeType,
                    fileSize = targetFile.length(),
                    localUri = targetFile.absolutePath,
                    createdAt = System.currentTimeMillis()
                )

                attachmentRepository.addAttachment(attachment)
                _uiState.value = _uiState.value.copy(infoSnackbar = "Attached '$fileName'")
            } catch (e: Exception) {
                Log.e("EditorViewModel", "Failed to add attachment", e)
                _uiState.value = _uiState.value.copy(infoSnackbar = "Failed to attach file: ${e.message}")
            }
        }
    }

    fun renameAttachment(attachment: AttachmentEntity, newName: String) {
        viewModelScope.launch {
            attachmentRepository.updateAttachment(attachment.copy(fileName = newName))
        }
    }

    fun deleteAttachment(attachment: AttachmentEntity) {
        viewModelScope.launch {
            attachmentRepository.deleteAttachment(attachment.id)
            val file = File(attachment.localUri)
            if (file.exists()) file.delete()
            _uiState.value = _uiState.value.copy(infoSnackbar = "Attachment removed")
        }
    }

    // Reminders
    fun setReminder(triggerAtMillis: Long, repeat: String) {
        val s = _uiState.value
        viewModelScope.launch {
            _uiState.value = s.copy(
                reminderTime = triggerAtMillis,
                reminderRepeat = repeat,
                isReminderDone = false,
                showReminderDialog = false,
                saveState = SaveState.UNSAVED
            )

            ReminderSchedulerHelper.scheduleReminder(
                context = getApplication(),
                noteId = s.noteId,
                title = s.title.ifBlank { "OmniNotes Reminder" },
                content = s.content.ifBlank { "Scheduled note reminder" },
                triggerAtMillis = triggerAtMillis,
                repeat = repeat
            )

            saveCurrentNoteNow()
            _uiState.value = _uiState.value.copy(infoSnackbar = "Reminder scheduled")
        }
    }

    fun removeReminder() {
        val s = _uiState.value
        viewModelScope.launch {
            ReminderSchedulerHelper.cancelReminder(getApplication(), s.noteId)
            _uiState.value = s.copy(
                reminderTime = null,
                reminderRepeat = "NONE",
                isReminderDone = false,
                showReminderDialog = false,
                saveState = SaveState.UNSAVED
            )
            saveCurrentNoteNow()
            _uiState.value = _uiState.value.copy(infoSnackbar = "Reminder removed")
        }
    }

    fun toggleReminderDone() {
        val s = _uiState.value
        val next = !s.isReminderDone
        _uiState.value = s.copy(isReminderDone = next, saveState = SaveState.UNSAVED)
        triggerAutosave()
    }

    // Version History
    fun restoreVersion(version: NoteVersionEntity) {
        viewModelScope.launch {
            // Snapshot current state first
            noteVersionRepository.createVersionSnapshot(
                noteId = _uiState.value.noteId,
                title = _uiState.value.title,
                content = _uiState.value.content,
                checklistJson = JsonHelper.checklistToJson(_uiState.value.checklistItems),
                changeSummary = "Before restoring version from ${version.timestamp}"
            )

            val checklist = JsonHelper.jsonToChecklist(version.checklistJson)
            val words = if (version.content.isBlank()) 0 else version.content.trim().split("\\s+".toRegex()).size

            _uiState.value = _uiState.value.copy(
                title = version.title,
                content = version.content,
                checklistItems = checklist,
                wordCount = words,
                characterCount = version.characterCount,
                showVersionsDialog = false,
                saveState = SaveState.UNSAVED
            )

            saveCurrentNoteNow()
            _uiState.value = _uiState.value.copy(infoSnackbar = "Note restored to selected version")
        }
    }

    // Voice Recording Operations
    fun startVoiceRecording() {
        val s = _uiState.value
        val res = audioRecorderHelper.startRecording(getApplication(), s.noteId)
        res.onSuccess {
            _uiState.value = s.copy(
                isRecordingAudio = true,
                isRecordingPaused = false,
                recordingDurationMs = 0L
            )
            startRecordingTimer()
        }.onFailure {
            _uiState.value = s.copy(infoSnackbar = "Microphone access failed: ${it.message}")
        }
    }

    fun pauseVoiceRecording() {
        if (audioRecorderHelper.pauseRecording()) {
            _uiState.value = _uiState.value.copy(isRecordingPaused = true)
        }
    }

    fun resumeVoiceRecording() {
        if (audioRecorderHelper.resumeRecording()) {
            _uiState.value = _uiState.value.copy(isRecordingPaused = false)
        }
    }

    fun stopVoiceRecording() {
        recordingTimerJob?.cancel()
        val file = audioRecorderHelper.stopRecording()
        if (file != null && file.exists() && file.length() > 0L) {
            val durationMs = _uiState.value.recordingDurationMs
            val attachment = AttachmentEntity(
                id = UUID.randomUUID().toString(),
                noteId = _uiState.value.noteId,
                fileName = "Voice Note (${file.name})",
                mimeType = "audio/mp4",
                fileSize = file.length(),
                localUri = file.absolutePath,
                durationMs = durationMs,
                createdAt = System.currentTimeMillis()
            )
            viewModelScope.launch {
                attachmentRepository.addAttachment(attachment)
                _uiState.value = _uiState.value.copy(
                    isRecordingAudio = false,
                    isRecordingPaused = false,
                    hasAudio = true,
                    audioDurationMs = durationMs,
                    saveState = SaveState.UNSAVED,
                    infoSnackbar = "Voice note saved (${durationMs / 1000}s)"
                )
                saveCurrentNoteNow()
            }
        } else {
            _uiState.value = _uiState.value.copy(isRecordingAudio = false, isRecordingPaused = false)
        }
    }

    fun cancelVoiceRecording() {
        recordingTimerJob?.cancel()
        audioRecorderHelper.cancelRecording()
        _uiState.value = _uiState.value.copy(isRecordingAudio = false, isRecordingPaused = false)
    }

    private fun startRecordingTimer() {
        recordingTimerJob?.cancel()
        recordingTimerJob = viewModelScope.launch {
            while (_uiState.value.isRecordingAudio) {
                delay(200)
                _uiState.value = _uiState.value.copy(
                    recordingDurationMs = audioRecorderHelper.getCurrentDurationMs()
                )
            }
        }
    }

    // Audio Playback
    fun playAudio(uriString: String) {
        if (audioPlayerHelper.isCurrentlyPlaying(uriString)) {
            audioPlayerHelper.pause()
            _uiState.value = _uiState.value.copy(isAudioPlaying = false)
            return
        }

        _uiState.value = _uiState.value.copy(
            playingAudioUri = uriString,
            isAudioPlaying = true,
            audioPlaybackCurrentMs = 0
        )

        audioPlayerHelper.play(
            context = getApplication(),
            uriString = uriString,
            onProgress = { cur, total ->
                _uiState.value = _uiState.value.copy(
                    audioPlaybackCurrentMs = cur,
                    audioPlaybackTotalMs = total,
                    isAudioPlaying = true
                )
            },
            onCompletion = {
                _uiState.value = _uiState.value.copy(
                    isAudioPlaying = false,
                    playingAudioUri = null
                )
            }
        )
    }

    fun stopAudio() {
        audioPlayerHelper.stop()
        _uiState.value = _uiState.value.copy(
            isAudioPlaying = false,
            playingAudioUri = null
        )
    }

    // Transcription
    fun transcribeAudioAttachment(attachment: AttachmentEntity) {
        val file = File(attachment.localUri)
        if (!file.exists()) {
            _uiState.value = _uiState.value.copy(infoSnackbar = "Audio file not found")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isTranscribing = true, showTranscriptionDialog = true)
            val apiKey = _uiState.value.settings.translationApiKey
            val res = transcriptionService.transcribe(getApplication(), file, apiKey.isNotBlank(), apiKey)

            res.onSuccess { result ->
                _uiState.value = _uiState.value.copy(
                    isTranscribing = false,
                    transcriptionResult = result
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isTranscribing = false,
                    infoSnackbar = "Transcription failed: ${err.message}"
                )
            }
        }
    }

    fun applyTranscriptionInsert() {
        val result = _uiState.value.transcriptionResult?.text ?: return
        val current = _uiState.value.content
        val newContent = if (current.isBlank()) result else "$current\n\n$result"
        onContentChange(newContent)
        _uiState.value = _uiState.value.copy(showTranscriptionDialog = false, transcriptionResult = null)
    }

    fun dismissTranscriptionDialog() {
        _uiState.value = _uiState.value.copy(showTranscriptionDialog = false, transcriptionResult = null)
    }

    // OCR Workflow
    fun startOcrFromUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isOcrProcessing = true,
                showOcrDialog = true,
                ocrResult = null,
                ocrTranslatedText = null,
                ocrErrorMessage = null
            )
            val apiKey = _uiState.value.settings.translationApiKey
            val res = ocrService.extractText(getApplication(), uri, apiKey.isNotBlank(), apiKey)

            res.onSuccess { ocr ->
                _uiState.value = _uiState.value.copy(
                    isOcrProcessing = false,
                    ocrResult = ocr,
                    ocrMetadata = OCRMetadata(
                        originalImagePath = uri.toString(),
                        extractedText = ocr.extractedText,
                        provider = ocr.providerName,
                        isLocal = ocr.isLocal
                    )
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isOcrProcessing = false,
                    ocrErrorMessage = "OCR failed: ${err.message}"
                )
            }
        }
    }

    fun translateOcrText(sourceLang: String, targetLang: String) {
        val text = _uiState.value.ocrResult?.extractedText ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isOcrProcessing = true, ocrSourceLang = sourceLang, ocrTargetLang = targetLang)
            val apiKey = _uiState.value.settings.translationApiKey
            val res = translationService.translate(text, sourceLang, targetLang, apiKey)

            res.onSuccess { trans ->
                _uiState.value = _uiState.value.copy(
                    isOcrProcessing = false,
                    ocrTranslatedText = trans
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isOcrProcessing = false,
                    ocrErrorMessage = "Translation failed: ${err.message}"
                )
            }
        }
    }

    fun applyOcrInsertOriginal() {
        val text = _uiState.value.ocrResult?.extractedText ?: return
        val current = _uiState.value.content
        val newContent = if (current.isBlank()) text else "$current\n\n$text"
        onContentChange(newContent)
        _uiState.value = _uiState.value.copy(showOcrDialog = false)
    }

    fun applyOcrInsertTranslation() {
        val text = _uiState.value.ocrTranslatedText ?: return
        val current = _uiState.value.content
        val newContent = if (current.isBlank()) text else "$current\n\n--- OCR Translation (${_uiState.value.ocrTargetLang.uppercase()}) ---\n$text"
        onContentChange(newContent)
        _uiState.value = _uiState.value.copy(showOcrDialog = false)
    }

    fun applyOcrCreateNote(onNavigateToNote: (String) -> Unit) {
        val ocr = _uiState.value.ocrResult ?: return
        val trans = _uiState.value.ocrTranslatedText
        val content = if (trans != null) "${ocr.extractedText}\n\n--- Translation ---\n$trans" else ocr.extractedText

        viewModelScope.launch {
            val newId = UUID.randomUUID().toString()
            val note = NoteEntity(
                id = newId,
                title = "Scanned Note: ${_uiState.value.title.ifBlank { "Document" }}",
                content = content,
                noteType = NoteType.OCR_DOCUMENT.name,
                folderId = _uiState.value.folderId,
                tags = _uiState.value.tags.joinToString(","),
                colorAccent = _uiState.value.colorAccent,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            noteRepository.saveNote(note)
            _uiState.value = _uiState.value.copy(showOcrDialog = false)
            onNavigateToNote(newId)
        }
    }

    fun dismissOcrDialog() {
        _uiState.value = _uiState.value.copy(showOcrDialog = false)
    }

    // Dialog Toggles
    fun setShowReminderDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showReminderDialog = show)
    }

    fun setShowVersionsDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showVersionsDialog = show)
    }

    fun setShowInfoDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showInfoDialog = show)
    }

    fun setShowFolderPickerDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showFolderPickerDialog = show)
    }

    // Autosave mechanism & version snapshot
    private fun triggerAutosave() {
        autosaveJob?.cancel()
        autosaveJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(saveState = SaveState.SAVING)
            delay(600) // Debounce delay
            saveCurrentNoteNow()

            // Save snapshot periodically
            val s = _uiState.value
            noteVersionRepository.createVersionSnapshot(
                noteId = s.noteId,
                title = s.title,
                content = s.content,
                checklistJson = JsonHelper.checklistToJson(s.checklistItems),
                changeSummary = "Autosaved update"
            )

            _uiState.value = _uiState.value.copy(saveState = SaveState.SAVED, lastModifiedAt = System.currentTimeMillis())
        }
    }

    suspend fun saveCurrentNoteNow() {
        val s = _uiState.value
        if (s.noteId.isBlank()) return
        val entity = NoteEntity(
            id = s.noteId,
            title = s.title.trim(),
            content = s.content,
            noteType = s.noteType.name,
            tags = s.tags.joinToString(","),
            folderId = s.folderId,
            colorAccent = s.colorAccent,
            isPinned = s.isPinned,
            isFavorite = s.isFavorite,
            isArchived = s.isArchived,
            isLocked = s.isLocked,
            pinCode = s.pinCode,
            checklistJson = JsonHelper.checklistToJson(s.checklistItems),
            translationJson = JsonHelper.translationToJson(s.translationMetadata),
            ocrMetadataJson = JsonHelper.ocrMetadataToJson(s.ocrMetadata),
            reminderTime = s.reminderTime,
            reminderRepeat = s.reminderRepeat,
            isReminderDone = s.isReminderDone,
            hasAudio = s.hasAudio,
            audioDurationMs = s.audioDurationMs,
            wordCount = s.wordCount,
            characterCount = s.characterCount,
            updatedAt = System.currentTimeMillis()
        )
        noteRepository.saveNote(entity)
    }

    // AI Assistant Actions
    fun executeAiTool(action: AIToolAction, selectedText: String?) {
        val textToProcess = if (!selectedText.isNullOrBlank()) selectedText else _uiState.value.content
        if (textToProcess.isBlank()) {
            _uiState.value = _uiState.value.copy(infoSnackbar = "Please write some note content first.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isAiWorking = true, aiErrorMessage = null, showAiPreviewDialog = true)
            val provider = _uiState.value.activeAiProvider ?: AIProviderConfigEntity(id = "gemini", name = "Google Gemini")
            val result = aiService.executeTool(action, textToProcess, provider)

            result.onSuccess { output ->
                _uiState.value = _uiState.value.copy(
                    isAiWorking = false,
                    aiResultText = output,
                    aiErrorMessage = null
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isAiWorking = false,
                    aiResultText = null,
                    aiErrorMessage = error.message ?: "AI processing failed."
                )
            }
        }
    }

    fun applyAiResultInsert() {
        val result = _uiState.value.aiResultText ?: return
        val currentContent = _uiState.value.content
        val newContent = if (currentContent.isBlank()) result else "$currentContent\n\n$result"
        onContentChange(newContent)
        dismissAiPreview()
    }

    fun applyAiResultReplace() {
        val result = _uiState.value.aiResultText ?: return
        onContentChange(result)
        dismissAiPreview()
    }

    fun createNewNoteWithAiResult(onNoteCreated: (String) -> Unit) {
        val result = _uiState.value.aiResultText ?: return
        viewModelScope.launch {
            val newId = UUID.randomUUID().toString()
            val note = NoteEntity(
                id = newId,
                title = "AI Note: ${_uiState.value.title.ifBlank { "Generated" }}",
                content = result,
                noteType = NoteType.AI_ASSISTED.name,
                folderId = _uiState.value.folderId,
                tags = _uiState.value.tags.joinToString(","),
                colorAccent = _uiState.value.colorAccent,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            noteRepository.saveNote(note)
            dismissAiPreview()
            onNoteCreated(newId)
        }
    }

    fun dismissAiPreview() {
        _uiState.value = _uiState.value.copy(showAiPreviewDialog = false, aiResultText = null, aiErrorMessage = null)
    }

    // Translation Actions
    fun openTranslationDialog(source: String? = null, target: String? = null) {
        _uiState.value = _uiState.value.copy(
            showTranslationDialog = true,
            sourceLanguage = source ?: _uiState.value.sourceLanguage,
            targetLanguage = target ?: _uiState.value.targetLanguage,
            translationResultText = null,
            translationErrorMessage = null
        )
    }

    fun setTranslationLanguages(source: String, target: String) {
        _uiState.value = _uiState.value.copy(sourceLanguage = source, targetLanguage = target)
    }

    fun performTranslation(textToTranslate: String) {
        if (textToTranslate.isBlank()) {
            _uiState.value = _uiState.value.copy(translationErrorMessage = "Note content is empty.")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isTranslating = true, translationErrorMessage = null)
            val apiKey = _uiState.value.settings.translationApiKey
            val result = translationService.translate(
                text = textToTranslate,
                sourceLang = _uiState.value.sourceLanguage,
                targetLang = _uiState.value.targetLanguage,
                apiKey = apiKey
            )

            result.onSuccess { translated ->
                val meta = TranslationMetadata(
                    sourceLang = _uiState.value.sourceLanguage,
                    targetLang = _uiState.value.targetLanguage,
                    originalText = textToTranslate,
                    translatedText = translated,
                    timestamp = System.currentTimeMillis()
                )
                _uiState.value = _uiState.value.copy(
                    isTranslating = false,
                    translationResultText = translated,
                    translationMetadata = meta
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isTranslating = false,
                    translationErrorMessage = err.message ?: "Translation request failed."
                )
            }
        }
    }

    fun applyTranslationInsert() {
        val translated = _uiState.value.translationResultText ?: return
        val current = _uiState.value.content
        val newContent = if (current.isBlank()) translated else "$current\n\n--- Translation (${_uiState.value.targetLanguage.uppercase()}) ---\n$translated"
        onContentChange(newContent)
        _uiState.value = _uiState.value.copy(showTranslationDialog = false)
    }

    fun applyTranslationReplace() {
        val translated = _uiState.value.translationResultText ?: return
        onContentChange(translated)
        _uiState.value = _uiState.value.copy(showTranslationDialog = false)
    }

    fun dismissTranslationDialog() {
        _uiState.value = _uiState.value.copy(showTranslationDialog = false)
    }

    fun clearSnackbar() {
        _uiState.value = _uiState.value.copy(infoSnackbar = null)
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayerHelper.stop()
        audioRecorderHelper.cancelRecording()
    }
}
