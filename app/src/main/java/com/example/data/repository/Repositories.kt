package com.example.data.repository

import com.example.data.local.AIProviderDao
import com.example.data.local.AppSettingsDao
import com.example.data.local.AttachmentDao
import com.example.data.local.FolderDao
import com.example.data.local.JsonHelper
import com.example.data.local.NoteDao
import com.example.data.local.NoteVersionDao
import com.example.data.local.TagDao
import com.example.data.local.UserProfileDao
import com.example.data.model.AIProviderConfigEntity
import com.example.data.model.AppSettingsEntity
import com.example.data.model.AttachmentEntity
import com.example.data.model.FolderEntity
import com.example.data.model.NoteEntity
import com.example.data.model.NoteVersionEntity
import com.example.data.model.OCRMetadata
import com.example.data.model.TagEntity
import com.example.data.model.UserProfile
import com.squareup.moshi.JsonClass
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class NoteRepository(private val noteDao: NoteDao) {
    val activeNotes: Flow<List<NoteEntity>> = noteDao.getActiveNotes()
    val archivedNotes: Flow<List<NoteEntity>> = noteDao.getArchivedNotes()
    val trashNotes: Flow<List<NoteEntity>> = noteDao.getTrashNotes()
    val noteCount: Flow<Int> = noteDao.getActiveNoteCount()
    val notesWithReminders: Flow<List<NoteEntity>> = noteDao.getNotesWithReminders()

    fun getNoteById(id: String): Flow<NoteEntity?> = noteDao.getNoteById(id)
    suspend fun getNoteByIdSync(id: String): NoteEntity? = noteDao.getNoteByIdSync(id)

    fun getNotesByFolder(folderId: String): Flow<List<NoteEntity>> = noteDao.getNotesByFolder(folderId)

    suspend fun saveNote(note: NoteEntity) {
        val wordCount = if (note.content.isBlank()) 0 else note.content.trim().split("\\s+".toRegex()).size
        val characterCount = note.content.length
        val updatedNote = note.copy(
            updatedAt = System.currentTimeMillis(),
            wordCount = wordCount,
            characterCount = characterCount
        )
        noteDao.insertOrUpdate(updatedNote)
    }

    suspend fun duplicateNote(note: NoteEntity): String {
        val newId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val duplicated = note.copy(
            id = newId,
            title = if (note.title.isNotBlank()) "${note.title} (Copy)" else "Untitled Copy",
            createdAt = now,
            updatedAt = now,
            isPinned = false
        )
        noteDao.insertOrUpdate(duplicated)
        return newId
    }

    suspend fun moveToTrash(id: String) {
        val note = noteDao.getNoteByIdSync(id) ?: return
        noteDao.insertOrUpdate(note.copy(isDeleted = true, deletedAt = System.currentTimeMillis(), isPinned = false))
    }

    suspend fun restoreFromTrash(id: String) {
        val note = noteDao.getNoteByIdSync(id) ?: return
        noteDao.insertOrUpdate(note.copy(isDeleted = false, deletedAt = null))
    }

    suspend fun permanentlyDelete(id: String) {
        noteDao.deleteById(id)
    }

    suspend fun emptyTrash() {
        noteDao.emptyTrash()
    }

    suspend fun togglePin(id: String) {
        val note = noteDao.getNoteByIdSync(id) ?: return
        noteDao.insertOrUpdate(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleFavorite(id: String) {
        val note = noteDao.getNoteByIdSync(id) ?: return
        noteDao.insertOrUpdate(note.copy(isFavorite = !note.isFavorite, updatedAt = System.currentTimeMillis()))
    }

    suspend fun toggleArchive(id: String) {
        val note = noteDao.getNoteByIdSync(id) ?: return
        noteDao.insertOrUpdate(note.copy(isArchived = !note.isArchived, isPinned = false, updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateColorAccent(id: String, colorAccent: Long) {
        val note = noteDao.getNoteByIdSync(id) ?: return
        noteDao.insertOrUpdate(note.copy(colorAccent = colorAccent, updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateLockStatus(id: String, isLocked: Boolean, pinCode: String?) {
        val note = noteDao.getNoteByIdSync(id) ?: return
        noteDao.insertOrUpdate(note.copy(isLocked = isLocked, pinCode = pinCode, updatedAt = System.currentTimeMillis()))
    }

    suspend fun moveNoteToFolder(noteId: String, folderId: String?) {
        val note = noteDao.getNoteByIdSync(noteId) ?: return
        noteDao.insertOrUpdate(note.copy(folderId = folderId, updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateReminder(
        noteId: String,
        reminderTime: Long?,
        reminderRepeat: String = "NONE",
        isDone: Boolean = false
    ) {
        val note = noteDao.getNoteByIdSync(noteId) ?: return
        noteDao.insertOrUpdate(
            note.copy(
                reminderTime = reminderTime,
                reminderRepeat = reminderRepeat,
                isReminderDone = isDone,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleReminderDone(noteId: String) {
        val note = noteDao.getNoteByIdSync(noteId) ?: return
        noteDao.insertOrUpdate(
            note.copy(
                isReminderDone = !note.isReminderDone,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateAudioStatus(noteId: String, hasAudio: Boolean, durationMs: Long) {
        val note = noteDao.getNoteByIdSync(noteId) ?: return
        noteDao.insertOrUpdate(
            note.copy(
                hasAudio = hasAudio,
                audioDurationMs = durationMs,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateOCRMetadata(noteId: String, metadata: OCRMetadata?) {
        val note = noteDao.getNoteByIdSync(noteId) ?: return
        noteDao.insertOrUpdate(
            note.copy(
                ocrMetadataJson = JsonHelper.ocrMetadataToJson(metadata),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    fun searchNotes(query: String): Flow<List<NoteEntity>> = noteDao.searchNotes(query)
}

class FolderRepository(
    private val folderDao: FolderDao,
    private val noteDao: NoteDao
) {
    val allFolders: Flow<List<FolderEntity>> = folderDao.getAllFolders()

    fun getFolderById(id: String): Flow<FolderEntity?> = folderDao.getFolderById(id)
    suspend fun getFolderByIdSync(id: String): FolderEntity? = folderDao.getFolderByIdSync(id)

    suspend fun saveFolder(folder: FolderEntity) {
        folderDao.insertOrUpdate(folder.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun createFolder(name: String, description: String = "", colorHex: Long = 0xFF2563EB): FolderEntity {
        val folder = FolderEntity(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            description = description.trim(),
            colorHex = colorHex,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        folderDao.insertOrUpdate(folder)
        return folder
    }

    suspend fun deleteFolder(folderId: String, keepNotes: Boolean = true) {
        if (keepNotes) {
            noteDao.detachNotesFromFolder(folderId)
        }
        folderDao.deleteById(folderId)
    }

    fun getNoteCountInFolder(folderId: String): Flow<Int> = noteDao.getNoteCountInFolder(folderId)
    suspend fun getNoteCountInFolderSync(folderId: String): Int = noteDao.getNoteCountInFolderSync(folderId)
}

class AttachmentRepository(private val attachmentDao: AttachmentDao) {
    fun getAttachmentsForNote(noteId: String): Flow<List<AttachmentEntity>> =
        attachmentDao.getAttachmentsForNote(noteId)

    suspend fun getAttachmentsForNoteSync(noteId: String): List<AttachmentEntity> =
        attachmentDao.getAttachmentsForNoteSync(noteId)

    suspend fun addAttachment(attachment: AttachmentEntity) {
        attachmentDao.insert(attachment)
    }

    suspend fun updateAttachment(attachment: AttachmentEntity) {
        attachmentDao.update(attachment)
    }

    suspend fun deleteAttachment(id: String) {
        attachmentDao.deleteById(id)
    }

    suspend fun deleteAttachmentsForNote(noteId: String) {
        attachmentDao.deleteForNote(noteId)
    }
}

class NoteVersionRepository(private val noteVersionDao: NoteVersionDao) {
    fun getVersionsForNote(noteId: String): Flow<List<NoteVersionEntity>> =
        noteVersionDao.getVersionsForNote(noteId)

    suspend fun getVersionsForNoteSync(noteId: String): List<NoteVersionEntity> =
        noteVersionDao.getVersionsForNoteSync(noteId)

    suspend fun createVersionSnapshot(
        noteId: String,
        title: String,
        content: String,
        checklistJson: String = "[]",
        changeSummary: String = "Content edit"
    ) {
        if (title.isBlank() && content.isBlank()) return

        val recentVersions = noteVersionDao.getVersionsForNoteSync(noteId)
        val last = recentVersions.firstOrNull()

        // Debounce: don't create duplicate snapshot if identical or edited within 10 seconds with < 10 char difference
        if (last != null) {
            if (last.title == title && last.content == content && last.checklistJson == checklistJson) {
                return
            }
            if (System.currentTimeMillis() - last.timestamp < 10000 && kotlin.math.abs(last.content.length - content.length) < 5) {
                return
            }
        }

        val wordCount = if (content.isBlank()) 0 else content.trim().split("\\s+".toRegex()).size
        val version = NoteVersionEntity(
            id = UUID.randomUUID().toString(),
            noteId = noteId,
            title = title,
            content = content,
            checklistJson = checklistJson,
            timestamp = System.currentTimeMillis(),
            changeSummary = changeSummary,
            wordCount = wordCount,
            characterCount = content.length
        )
        noteVersionDao.insert(version)
    }

    suspend fun deleteVersionsForNote(noteId: String) {
        noteVersionDao.deleteForNote(noteId)
    }
}

class TagRepository(private val tagDao: TagDao) {
    val allTags: Flow<List<TagEntity>> = tagDao.getAllTags()

    suspend fun addTag(name: String, colorHex: Long = 0xFF6366F1) {
        val cleanName = name.trim()
        if (cleanName.isNotBlank()) {
            tagDao.insertTag(TagEntity(name = cleanName, colorHex = colorHex))
        }
    }

    suspend fun deleteTag(name: String) {
        tagDao.deleteTag(name)
    }
}

class UserProfileRepository(private val profileDao: UserProfileDao) {
    val profile: Flow<UserProfile?> = profileDao.getUserProfile()
    suspend fun getProfileSync(): UserProfile? = profileDao.getUserProfileSync()

    suspend fun updateProfile(profile: UserProfile) {
        profileDao.insertOrUpdate(profile.copy(lastActiveAt = System.currentTimeMillis()))
    }

    suspend fun resetProfile() {
        profileDao.insertOrUpdate(
            UserProfile(
                id = 1,
                displayName = "Your Name",
                username = "local_user",
                email = null,
                bio = "Personal notes stored locally on this device.",
                avatarId = "avatar_1",
                createdAt = System.currentTimeMillis(),
                lastActiveAt = System.currentTimeMillis()
            )
        )
    }
}

class SettingsRepository(private val settingsDao: AppSettingsDao) {
    val settings: Flow<AppSettingsEntity?> = settingsDao.getSettings()
    suspend fun getSettingsSync(): AppSettingsEntity? = settingsDao.getSettingsSync()

    suspend fun updateSettings(settings: AppSettingsEntity) {
        settingsDao.insertOrUpdate(settings)
    }

    suspend fun updateTheme(themeId: String) {
        val current = settingsDao.getSettingsSync() ?: AppSettingsEntity()
        settingsDao.insertOrUpdate(current.copy(themeId = themeId))
    }

    suspend fun updateAppearanceMode(mode: String) {
        val current = settingsDao.getSettingsSync() ?: AppSettingsEntity()
        settingsDao.insertOrUpdate(current.copy(appearanceMode = mode))
    }

    suspend fun updateViewMode(viewMode: String) {
        val current = settingsDao.getSettingsSync() ?: AppSettingsEntity()
        settingsDao.insertOrUpdate(current.copy(viewMode = viewMode))
    }

    suspend fun updateSortBy(sortBy: String) {
        val current = settingsDao.getSettingsSync() ?: AppSettingsEntity()
        settingsDao.insertOrUpdate(current.copy(sortBy = sortBy))
    }
}

class AIProviderRepository(private val aiProviderDao: AIProviderDao) {
    val allProviders: Flow<List<AIProviderConfigEntity>> = aiProviderDao.getAllProviders()

    fun getProviderById(id: String): Flow<AIProviderConfigEntity?> = aiProviderDao.getProviderById(id)
    suspend fun getProviderByIdSync(id: String): AIProviderConfigEntity? = aiProviderDao.getProviderByIdSync(id)

    suspend fun saveProvider(provider: AIProviderConfigEntity) {
        aiProviderDao.insertOrUpdate(provider)
    }

    suspend fun deleteProvider(id: String) {
        aiProviderDao.deleteProvider(id)
    }
}

@JsonClass(generateAdapter = true)
data class BackupPayload(
    val version: Int = 2,
    val appName: String = "OmniNotes",
    val exportedAt: Long = System.currentTimeMillis(),
    val profile: UserProfile? = null,
    val settings: AppSettingsEntity? = null,
    val tags: List<TagEntity> = emptyList(),
    val folders: List<FolderEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val attachments: List<AttachmentEntity> = emptyList(),
    val noteVersions: List<NoteVersionEntity> = emptyList(),
    val aiProviders: List<AIProviderConfigEntity> = emptyList()
)

class BackupRepository(
    private val noteDao: NoteDao,
    private val folderDao: FolderDao,
    private val attachmentDao: AttachmentDao,
    private val noteVersionDao: NoteVersionDao,
    private val tagDao: TagDao,
    private val profileDao: UserProfileDao,
    private val settingsDao: AppSettingsDao,
    private val aiProviderDao: AIProviderDao
) {
    private val adapter = JsonHelper.moshi.adapter(BackupPayload::class.java).indent("  ")

    suspend fun exportBackupJson(): String {
        val profile = profileDao.getUserProfileSync()
        val settings = settingsDao.getSettingsSync()
        val tags = tagDao.getAllTagsForBackup()
        val folders = folderDao.getAllFoldersForBackup()
        val notes = noteDao.getAllNotesForBackup()
        val attachments = attachmentDao.getAllAttachmentsForBackup()
        val versions = noteVersionDao.getAllVersionsForBackup()
        val providers = aiProviderDao.getAllProvidersForBackup().map {
            // Scrub sensitive API keys for safe export
            it.copy(apiKey = if (it.apiKey.isNotBlank()) "••••••••" else "")
        }

        val payload = BackupPayload(
            version = 2,
            appName = "OmniNotes",
            exportedAt = System.currentTimeMillis(),
            profile = profile,
            settings = settings,
            tags = tags,
            folders = folders,
            notes = notes,
            attachments = attachments,
            noteVersions = versions,
            aiProviders = providers
        )
        return adapter.toJson(payload)
    }

    suspend fun importBackupJson(jsonString: String): Result<Int> {
        return try {
            val payload = adapter.fromJson(jsonString)
                ?: return Result.failure(IllegalArgumentException("Invalid or empty backup file format."))

            if (payload.appName != "OmniNotes" && payload.notes.isEmpty()) {
                return Result.failure(IllegalArgumentException("Unrecognized backup data structure."))
            }

            payload.profile?.let { profileDao.insertOrUpdate(it) }
            payload.settings?.let { settingsDao.insertOrUpdate(it) }
            if (payload.tags.isNotEmpty()) {
                tagDao.insertAllTags(payload.tags)
            }
            if (payload.folders.isNotEmpty()) {
                folderDao.insertAll(payload.folders)
            }
            if (payload.notes.isNotEmpty()) {
                noteDao.insertAll(payload.notes)
            }
            if (payload.attachments.isNotEmpty()) {
                attachmentDao.insertAll(payload.attachments)
            }
            if (payload.noteVersions.isNotEmpty()) {
                noteVersionDao.insertAll(payload.noteVersions)
            }

            Result.success(payload.notes.size)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
