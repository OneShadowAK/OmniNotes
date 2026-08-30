package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AIProviderConfigEntity
import com.example.data.model.AppSettingsEntity
import com.example.data.model.AttachmentEntity
import com.example.data.model.ChecklistItem
import com.example.data.model.FolderEntity
import com.example.data.model.NoteEntity
import com.example.data.model.NoteType
import com.example.data.model.NoteVersionEntity
import com.example.data.model.TagEntity
import com.example.data.model.TranslationMetadata
import com.example.data.model.UserProfile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

@Database(
    entities = [
        NoteEntity::class,
        FolderEntity::class,
        AttachmentEntity::class,
        NoteVersionEntity::class,
        TagEntity::class,
        UserProfile::class,
        AppSettingsEntity::class,
        AIProviderConfigEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun folderDao(): FolderDao
    abstract fun attachmentDao(): AttachmentDao
    abstract fun noteVersionDao(): NoteVersionDao
    abstract fun tagDao(): TagDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun appSettingsDao(): AppSettingsDao
    abstract fun aiProviderDao(): AIProviderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Add new columns to notes table
                db.execSQL("ALTER TABLE notes ADD COLUMN folderId TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE notes ADD COLUMN reminderTime INTEGER DEFAULT NULL")
                db.execSQL("ALTER TABLE notes ADD COLUMN reminderRepeat TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE notes ADD COLUMN isReminderDone INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE notes ADD COLUMN hasAudio INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE notes ADD COLUMN audioDurationMs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE notes ADD COLUMN ocrMetadataJson TEXT DEFAULT NULL")

                // 2. Create folders table
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS folders (
                        id TEXT PRIMARY KEY NOT NULL,
                        name TEXT NOT NULL,
                        description TEXT NOT NULL,
                        colorHex INTEGER NOT NULL,
                        iconName TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())

                // 3. Create attachments table
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS attachments (
                        id TEXT PRIMARY KEY NOT NULL,
                        noteId TEXT NOT NULL,
                        fileName TEXT NOT NULL,
                        mimeType TEXT NOT NULL,
                        fileSize INTEGER NOT NULL,
                        localUri TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        description TEXT,
                        durationMs INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())

                // 4. Create note_versions table
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS note_versions (
                        id TEXT PRIMARY KEY NOT NULL,
                        noteId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        content TEXT NOT NULL,
                        checklistJson TEXT NOT NULL DEFAULT '[]',
                        timestamp INTEGER NOT NULL,
                        changeSummary TEXT NOT NULL DEFAULT '',
                        wordCount INTEGER NOT NULL DEFAULT 0,
                        characterCount INTEGER NOT NULL DEFAULT 0
                    )
                """.trimIndent())
            }
        }

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "omninotes_database"
                )
                .addMigrations(MIGRATION_1_2)
                .addCallback(DatabaseCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database)
                    }
                }
            }
        }

        suspend fun populateInitialData(db: AppDatabase) {
            val userProfileDao = db.userProfileDao()
            val appSettingsDao = db.appSettingsDao()
            val noteDao = db.noteDao()
            val folderDao = db.folderDao()
            val tagDao = db.tagDao()
            val aiProviderDao = db.aiProviderDao()

            val now = System.currentTimeMillis()

            // 1. Initial User Profile (Neutral First-Launch Experience)
            userProfileDao.insertOrUpdate(
                UserProfile(
                    id = 1,
                    displayName = "Your Name",
                    username = "local_user",
                    email = null,
                    bio = "Personal notes stored locally on this device.",
                    avatarId = "avatar_1",
                    createdAt = now,
                    lastActiveAt = now
                )
            )

            // 2. Initial Settings with Sleek Interface
            appSettingsDao.insertOrUpdate(
                AppSettingsEntity(
                    id = 1,
                    themeId = "SLEEK",
                    appearanceMode = "SYSTEM",
                    defaultFontSize = 16,
                    defaultNoteType = "STANDARD",
                    autosaveEnabled = true,
                    showWordCount = true,
                    defaultTranslationSource = "auto",
                    defaultTranslationTarget = "es",
                    translationApiKey = "",
                    selectedAiProviderId = "gemini",
                    selectedAiModel = "gemini-3.5-flash",
                    viewMode = "GRID",
                    sortBy = "MODIFIED_DESC"
                )
            )

            // 3. Initial Folders / Notebooks
            val folderProjectsId = UUID.randomUUID().toString()
            val folderJournalId = UUID.randomUUID().toString()

            val folders = listOf(
                FolderEntity(
                    id = folderProjectsId,
                    name = "Work & Projects",
                    description = "Productivity tasks and notes",
                    colorHex = 0xFF2563EB,
                    iconName = "folder_work",
                    createdAt = now,
                    updatedAt = now
                ),
                FolderEntity(
                    id = folderJournalId,
                    name = "Journal",
                    description = "Personal thoughts and reflections",
                    colorHex = 0xFF6366F1,
                    iconName = "folder_book",
                    createdAt = now,
                    updatedAt = now
                )
            )
            folderDao.insertAll(folders)

            // 4. Initial Tags
            val tags = listOf(
                TagEntity(name = "Ideas", colorHex = 0xFF6366F1),
                TagEntity(name = "Work", colorHex = 0xFF0EA5E9),
                TagEntity(name = "Personal", colorHex = 0xFF10B981)
            )
            tagDao.insertAllTags(tags)

            // 5. Initial AI Providers (Clean configuration templates without private keys)
            val providers = listOf(
                AIProviderConfigEntity(
                    id = "gemini",
                    name = "Google Gemini",
                    baseUrl = "https://generativelanguage.googleapis.com/",
                    apiKey = "",
                    modelName = "gemini-3.5-flash",
                    isEnabled = true,
                    isCustom = false,
                    providerType = "GEMINI"
                ),
                AIProviderConfigEntity(
                    id = "openai_custom",
                    name = "OpenAI Compatible (Custom)",
                    baseUrl = "https://api.openai.com/v1/",
                    apiKey = "",
                    modelName = "gpt-4o-mini",
                    isEnabled = true,
                    isCustom = true,
                    providerType = "OPENAI_COMPATIBLE"
                ),
                AIProviderConfigEntity(
                    id = "ollama_local",
                    name = "Ollama (Localhost / LAN)",
                    baseUrl = "http://localhost:11434/v1/",
                    apiKey = "ollama",
                    modelName = "llama3.2",
                    isEnabled = false,
                    isCustom = true,
                    providerType = "OPENAI_COMPATIBLE"
                )
            )
            aiProviderDao.insertAll(providers)

            // 6. Clean Welcome Guide Note Explaining Offline-First Storage
            val welcomeNote = NoteEntity(
                id = UUID.randomUUID().toString(),
                title = "Welcome to OmniNotes",
                content = "OmniNotes is your completely offline-first workspace.\n\n• **100% Local Storage**: Your notes are stored locally on this device.\n• **Cloud Services**: Cloud services are only used when you choose an external provider.\n• **Folders & Organization**: Group notes into folders and custom tags.\n• **Voice & OCR**: Capture audio voice memos or scan document text.\n• **Version Snapshots & Backups**: View previous edits or export your local database anytime.\n• **Themes**: Switch between Sleek, Minimal, Material, Samsung-inspired, and Creative in Settings.",
                createdAt = now,
                updatedAt = now,
                noteType = NoteType.RICH_TEXT.name,
                tags = "Ideas,Personal",
                folderId = folderProjectsId,
                colorAccent = 0xFFFFF9C4,
                isPinned = true,
                isFavorite = false,
                isArchived = false,
                wordCount = 75,
                characterCount = 520
            )

            noteDao.insertOrUpdate(welcomeNote)
        }
    }
}
