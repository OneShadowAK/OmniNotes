package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class NoteType {
    STANDARD,
    RICH_TEXT,
    CHECKLIST,
    TRANSLATION,
    AI_ASSISTED,
    VOICE,
    OCR_DOCUMENT
}

data class ChecklistItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String = "",
    val isChecked: Boolean = false
)

data class TranslationMetadata(
    val sourceLang: String = "en",
    val targetLang: String = "es",
    val originalText: String = "",
    val translatedText: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val provider: String = "Google Translation"
)

data class AIMetadata(
    val prompt: String = "",
    val model: String = "gemini-3.5-flash",
    val provider: String = "Gemini",
    val timestamp: Long = System.currentTimeMillis(),
    val lastAction: String = ""
)

data class OCRMetadata(
    val originalImagePath: String = "",
    val extractedText: String = "",
    val provider: String = "Local Device OCR",
    val isLocal: Boolean = true,
    val timestamp: Long = System.currentTimeMillis(),
    val translatedText: String? = null,
    val targetLang: String? = null
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val content: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val noteType: String = NoteType.STANDARD.name,
    val tags: String = "", // Comma-separated tags, e.g. "Work,Ideas"
    val folderId: String? = null, // Link to folder
    val colorAccent: Long = 0L, // 0L means default theme surface
    val isPinned: Boolean = false,
    val isFavorite: Boolean = false,
    val isArchived: Boolean = false,
    val isLocked: Boolean = false,
    val pinCode: String? = null,
    val checklistJson: String = "[]",
    val translationJson: String? = null,
    val aiMetadataJson: String? = null,
    val wordCount: Int = 0,
    val characterCount: Int = 0,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    val reminderTime: Long? = null, // Timestamp for reminder
    val reminderRepeat: String = "NONE", // NONE, DAILY, WEEKLY, MONTHLY
    val isReminderDone: Boolean = false,
    val hasAudio: Boolean = false,
    val audioDurationMs: Long = 0L,
    val ocrMetadataJson: String? = null
)

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val colorHex: Long = 0xFF2563EB,
    val iconName: String = "folder",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "attachments")
data class AttachmentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val noteId: String,
    val fileName: String,
    val mimeType: String,
    val fileSize: Long,
    val localUri: String, // Internal file path or URI string
    val createdAt: Long = System.currentTimeMillis(),
    val description: String? = null,
    val durationMs: Long = 0L // For audio attachments
)

@Entity(tableName = "note_versions")
data class NoteVersionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val noteId: String,
    val title: String,
    val content: String,
    val checklistJson: String = "[]",
    val timestamp: Long = System.currentTimeMillis(),
    val changeSummary: String = "Edited content",
    val wordCount: Int = 0,
    val characterCount: Int = 0
)

@Entity(tableName = "tags")
data class TagEntity(
    @PrimaryKey val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val colorHex: Long = 0xFF6366F1
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Your Name",
    val username: String = "local_user",
    val email: String? = null,
    val bio: String? = "Personal notes stored locally on this device.",
    val avatarId: String = "avatar_1",
    val createdAt: Long = System.currentTimeMillis(),
    val lastActiveAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val themeId: String = "SLEEK", // "SLEEK", "MINIMAL", "MATERIAL", "SAMSUNG", "CREATIVE"
    val appearanceMode: String = "SYSTEM", // "LIGHT", "DARK", "SYSTEM"
    val defaultFontSize: Int = 16,
    val defaultNoteType: String = "STANDARD",
    val autosaveEnabled: Boolean = true,
    val showWordCount: Boolean = true,
    val defaultTranslationSource: String = "auto",
    val defaultTranslationTarget: String = "es",
    val translationApiKey: String = "",
    val selectedAiProviderId: String = "gemini",
    val selectedAiModel: String = "gemini-3.5-flash",
    val viewMode: String = "GRID", // "GRID", "LIST"
    val sortBy: String = "MODIFIED_DESC" // "MODIFIED_DESC", "CREATED_DESC", "ALPHA_ASC", "OLDEST", "NEWEST"
)

@Entity(tableName = "ai_providers")
data class AIProviderConfigEntity(
    @PrimaryKey val id: String,
    val name: String,
    val baseUrl: String = "",
    val apiKey: String = "",
    val modelName: String = "gemini-3.5-flash",
    val isEnabled: Boolean = true,
    val isCustom: Boolean = false,
    val providerType: String = "GEMINI" // "GEMINI", "OPENAI_COMPATIBLE"
)
