package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AIProviderConfigEntity
import com.example.data.model.AppSettingsEntity
import com.example.data.model.AttachmentEntity
import com.example.data.model.FolderEntity
import com.example.data.model.NoteEntity
import com.example.data.model.NoteType
import com.example.data.model.TagEntity
import com.example.data.model.UserProfile
import com.example.data.repository.AIProviderRepository
import com.example.data.repository.AttachmentRepository
import com.example.data.repository.BackupRepository
import com.example.data.repository.FolderRepository
import com.example.data.repository.NoteRepository
import com.example.data.repository.NoteVersionRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.TagRepository
import com.example.data.repository.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NoteFilter {
    ALL,
    PINNED,
    FAVORITES,
    REMINDERS,
    AUDIO,
    ARCHIVED,
    CHECKLIST,
    TRANSLATION,
    AI,
    TRASH
}

enum class SortOption(val displayName: String) {
    MODIFIED_DESC("Recently Modified"),
    CREATED_DESC("Recently Created"),
    ALPHA_ASC("Alphabetical (A-Z)"),
    OLDEST("Oldest First"),
    NEWEST("Newest First")
}

data class MainUiState(
    val activeNotes: List<NoteEntity> = emptyList(),
    val pinnedNotes: List<NoteEntity> = emptyList(),
    val favoriteNotes: List<NoteEntity> = emptyList(),
    val otherNotes: List<NoteEntity> = emptyList(),
    val archivedNotes: List<NoteEntity> = emptyList(),
    val trashNotes: List<NoteEntity> = emptyList(),
    val folders: List<FolderEntity> = emptyList(),
    val tags: List<TagEntity> = emptyList(),
    val userProfile: UserProfile = UserProfile(),
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val aiProviders: List<AIProviderConfigEntity> = emptyList(),
    val currentFilter: NoteFilter = NoteFilter.ALL,
    val selectedFolderId: String? = null,
    val selectedTagFilter: String? = null,
    val selectedTypeFilter: NoteType? = null,
    val filterHasAttachment: Boolean = false,
    val filterHasReminder: Boolean = false,
    val filterHasAudio: Boolean = false,
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.MODIFIED_DESC,
    val isGridView: Boolean = true,
    val recentSearches: List<String> = emptyList(),
    val snackbarMessage: String? = null,
    val isLoading: Boolean = false
)

private data class NotesData(
    val active: List<NoteEntity>,
    val archived: List<NoteEntity>,
    val trash: List<NoteEntity>,
    val folders: List<FolderEntity>,
    val tags: List<TagEntity>
)

private data class ConfigData(
    val profile: UserProfile?,
    val settings: AppSettingsEntity?,
    val providers: List<AIProviderConfigEntity>
)

private data class FilterData(
    val filter: NoteFilter,
    val folderId: String?,
    val tag: String?,
    val type: NoteType?,
    val hasAttachment: Boolean,
    val hasReminder: Boolean,
    val hasAudio: Boolean,
    val query: String,
    val sort: SortOption,
    val isGrid: Boolean,
    val recentSearches: List<String>,
    val snackbarMsg: String?
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    val noteRepository = NoteRepository(database.noteDao())
    val folderRepository = FolderRepository(database.folderDao(), database.noteDao())
    val attachmentRepository = AttachmentRepository(database.attachmentDao())
    val noteVersionRepository = NoteVersionRepository(database.noteVersionDao())
    val tagRepository = TagRepository(database.tagDao())
    val userProfileRepository = UserProfileRepository(database.userProfileDao())
    val settingsRepository = SettingsRepository(database.appSettingsDao())
    val aiProviderRepository = AIProviderRepository(database.aiProviderDao())
    val backupRepository = BackupRepository(
        database.noteDao(),
        database.folderDao(),
        database.attachmentDao(),
        database.noteVersionDao(),
        database.tagDao(),
        database.userProfileDao(),
        database.appSettingsDao(),
        database.aiProviderDao()
    )

    private val _currentFilter = MutableStateFlow(NoteFilter.ALL)
    private val _selectedFolderId = MutableStateFlow<String?>(null)
    private val _selectedTagFilter = MutableStateFlow<String?>(null)
    private val _selectedTypeFilter = MutableStateFlow<NoteType?>(null)
    private val _filterHasAttachment = MutableStateFlow(false)
    private val _filterHasReminder = MutableStateFlow(false)
    private val _filterHasAudio = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")
    private val _sortOption = MutableStateFlow(SortOption.MODIFIED_DESC)
    private val _isGridView = MutableStateFlow(true)
    private val _recentSearches = MutableStateFlow<List<String>>(listOf("OmniNotes", "Checklist", "Folders", "Voice Memo"))
    private val _snackbarMessage = MutableStateFlow<String?>(null)

    private val notesDataFlow = combine(
        noteRepository.activeNotes,
        noteRepository.archivedNotes,
        noteRepository.trashNotes,
        folderRepository.allFolders,
        tagRepository.allTags
    ) { active, archived, trash, folders, tags ->
        NotesData(active, archived, trash, folders, tags)
    }

    private val configDataFlow = combine(
        userProfileRepository.profile,
        settingsRepository.settings,
        aiProviderRepository.allProviders
    ) { profile, settings, providers ->
        ConfigData(profile, settings, providers)
    }

    private val filterDataFlow = combine(
        combine(_currentFilter, _selectedFolderId, _selectedTagFilter, _selectedTypeFilter) { f, folder, tag, type ->
            listOf(f, folder, tag, type)
        },
        combine(_filterHasAttachment, _filterHasReminder, _filterHasAudio, _searchQuery) { att, rem, aud, q ->
            listOf(att, rem, aud, q)
        },
        combine(_sortOption, _isGridView, _recentSearches, _snackbarMessage) { sort, grid, recent, snack ->
            listOf(sort, grid, recent, snack)
        }
    ) { list1, list2, list3 ->
        FilterData(
            filter = list1[0] as NoteFilter,
            folderId = list1[1] as? String,
            tag = list1[2] as? String,
            type = list1[3] as? NoteType,
            hasAttachment = list2[0] as Boolean,
            hasReminder = list2[1] as Boolean,
            hasAudio = list2[2] as Boolean,
            query = list2[3] as String,
            sort = list3[0] as SortOption,
            isGrid = list3[1] as Boolean,
            recentSearches = @Suppress("UNCHECKED_CAST") (list3[2] as List<String>),
            snackbarMsg = list3[3] as? String
        )
    }

    val uiState: StateFlow<MainUiState> = combine(
        notesDataFlow,
        configDataFlow,
        filterDataFlow
    ) { notesData, configData, filterData ->
        val query = filterData.query
        val folderId = filterData.folderId
        val tagFilter = filterData.tag
        val typeFilter = filterData.type
        val filter = filterData.filter

        // Filter active notes
        val filteredActive = notesData.active.filter { note ->
            val matchesQuery = if (query.isBlank()) true else {
                note.title.contains(query, ignoreCase = true) ||
                note.content.contains(query, ignoreCase = true) ||
                note.tags.contains(query, ignoreCase = true)
            }
            val matchesFolder = if (folderId == null) true else note.folderId == folderId
            val matchesTag = if (tagFilter == null) true else {
                note.tags.split(",").map { it.trim() }.contains(tagFilter)
            }
            val matchesType = if (typeFilter == null) true else note.noteType == typeFilter.name
            val matchesAttachment = if (!filterData.hasAttachment) true else false // Handled or metadata
            val matchesReminder = if (!filterData.hasReminder) true else (note.reminderTime != null && note.reminderTime > 0)
            val matchesAudio = if (!filterData.hasAudio) true else (note.hasAudio || note.noteType == NoteType.VOICE.name)

            val matchesFilter = when (filter) {
                NoteFilter.ALL -> true
                NoteFilter.PINNED -> note.isPinned
                NoteFilter.FAVORITES -> note.isFavorite
                NoteFilter.REMINDERS -> (note.reminderTime != null && note.reminderTime > 0)
                NoteFilter.AUDIO -> (note.hasAudio || note.noteType == NoteType.VOICE.name)
                NoteFilter.CHECKLIST -> note.noteType == NoteType.CHECKLIST.name
                NoteFilter.TRANSLATION -> note.noteType == NoteType.TRANSLATION.name
                NoteFilter.AI -> note.noteType == NoteType.AI_ASSISTED.name
                NoteFilter.ARCHIVED, NoteFilter.TRASH -> false
            }

            matchesQuery && matchesFolder && matchesTag && matchesType && matchesReminder && matchesAudio && matchesFilter
        }

        // Apply sorting
        val sortedList = when (filterData.sort) {
            SortOption.MODIFIED_DESC -> filteredActive.sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.updatedAt })
            SortOption.CREATED_DESC -> filteredActive.sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.createdAt })
            SortOption.ALPHA_ASC -> filteredActive.sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenBy { it.title.lowercase() })
            SortOption.OLDEST -> filteredActive.sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenBy { it.createdAt })
            SortOption.NEWEST -> filteredActive.sortedWith(compareByDescending<NoteEntity> { it.isPinned }.thenByDescending { it.createdAt })
        }

        // Partition into Pinned, Favorites (non-pinned), and Other
        val pinned = sortedList.filter { it.isPinned }
        val favorites = sortedList.filter { it.isFavorite && !it.isPinned }
        val others = sortedList.filter { !it.isPinned && !it.isFavorite }

        MainUiState(
            activeNotes = sortedList,
            pinnedNotes = pinned,
            favoriteNotes = favorites,
            otherNotes = others,
            archivedNotes = notesData.archived.filter { note ->
                if (query.isBlank()) true else note.title.contains(query, ignoreCase = true) || note.content.contains(query, ignoreCase = true)
            },
            trashNotes = notesData.trash.filter { note ->
                if (query.isBlank()) true else note.title.contains(query, ignoreCase = true) || note.content.contains(query, ignoreCase = true)
            },
            folders = notesData.folders,
            tags = notesData.tags,
            userProfile = configData.profile ?: UserProfile(),
            settings = configData.settings ?: AppSettingsEntity(),
            aiProviders = configData.providers,
            currentFilter = filter,
            selectedFolderId = folderId,
            selectedTagFilter = tagFilter,
            selectedTypeFilter = typeFilter,
            filterHasAttachment = filterData.hasAttachment,
            filterHasReminder = filterData.hasReminder,
            filterHasAudio = filterData.hasAudio,
            searchQuery = query,
            sortOption = filterData.sort,
            isGridView = filterData.isGrid,
            recentSearches = filterData.recentSearches,
            snackbarMessage = filterData.snackbarMsg,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(isLoading = true)
    )

    fun setFilter(filter: NoteFilter) {
        _currentFilter.value = filter
        if (filter != NoteFilter.ALL) {
            _selectedTagFilter.value = null
        }
    }

    fun selectFolder(folderId: String?) {
        _selectedFolderId.value = folderId
    }

    fun setSelectedFolder(folderId: String?) {
        selectFolder(folderId)
    }

    fun setTagFilter(tag: String?) {
        _selectedTagFilter.value = tag
        if (tag != null) {
            _currentFilter.value = NoteFilter.ALL
        }
    }

    fun setTypeFilter(type: NoteType?) {
        _selectedTypeFilter.value = type
    }

    fun toggleFilterHasAttachment() {
        _filterHasAttachment.value = !_filterHasAttachment.value
    }

    fun toggleFilterHasReminder() {
        _filterHasReminder.value = !_filterHasReminder.value
    }

    fun toggleFilterHasAudio() {
        _filterHasAudio.value = !_filterHasAudio.value
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isNotBlank() && !_recentSearches.value.contains(query)) {
            val updated = (_recentSearches.value.toMutableList() + query).takeLast(6)
            _recentSearches.value = updated
        }
    }

    fun clearRecentSearches() {
        _recentSearches.value = emptyList()
    }

    fun setSortOption(sort: SortOption) {
        _sortOption.value = sort
        viewModelScope.launch {
            settingsRepository.updateSortBy(sort.name)
        }
    }

    fun toggleViewMode() {
        val next = !_isGridView.value
        _isGridView.value = next
        viewModelScope.launch {
            settingsRepository.updateViewMode(if (next) "GRID" else "LIST")
        }
    }

    fun togglePin(id: String) = viewModelScope.launch {
        noteRepository.togglePin(id)
    }

    fun toggleFavorite(id: String) = viewModelScope.launch {
        noteRepository.toggleFavorite(id)
    }

    fun toggleArchive(id: String) = viewModelScope.launch {
        noteRepository.toggleArchive(id)
        showSnackbar("Note archive status updated")
    }

    fun moveToTrash(id: String) = viewModelScope.launch {
        noteRepository.moveToTrash(id)
        showSnackbar("Note moved to Trash")
    }

    fun restoreFromTrash(id: String) = viewModelScope.launch {
        noteRepository.restoreFromTrash(id)
        showSnackbar("Note restored from Trash")
    }

    fun permanentlyDelete(id: String) = viewModelScope.launch {
        noteRepository.permanentlyDelete(id)
        showSnackbar("Note permanently deleted")
    }

    fun emptyTrash() = viewModelScope.launch {
        noteRepository.emptyTrash()
        showSnackbar("Trash emptied")
    }

    fun duplicateNote(note: NoteEntity) = viewModelScope.launch {
        noteRepository.duplicateNote(note)
        showSnackbar("Note duplicated")
    }

    fun updateColorAccent(id: String, color: Long) = viewModelScope.launch {
        noteRepository.updateColorAccent(id, color)
    }

    // Folders
    fun createFolder(name: String, description: String = "", colorHex: Long = 0xFF2563EB) = viewModelScope.launch {
        if (name.isBlank()) return@launch
        val folder = folderRepository.createFolder(name, description, colorHex)
        showSnackbar("Folder '${folder.name}' created")
    }

    fun renameFolder(folder: FolderEntity, newName: String) = viewModelScope.launch {
        if (newName.isBlank()) return@launch
        folderRepository.saveFolder(folder.copy(name = newName))
        showSnackbar("Folder renamed to '$newName'")
    }

    fun deleteFolder(folderId: String, keepNotes: Boolean = true) = viewModelScope.launch {
        folderRepository.deleteFolder(folderId, keepNotes)
        if (_selectedFolderId.value == folderId) {
            _selectedFolderId.value = null
        }
        showSnackbar("Folder removed")
    }

    fun moveNoteToFolder(noteId: String, folderId: String?) = viewModelScope.launch {
        noteRepository.moveNoteToFolder(noteId, folderId)
        showSnackbar(if (folderId != null) "Note moved to folder" else "Note removed from folder")
    }

    fun toggleReminderDone(noteId: String) = viewModelScope.launch {
        noteRepository.toggleReminderDone(noteId)
    }

    fun scheduleNoteReminder(note: NoteEntity, triggerAtMillis: Long, repeat: String) = viewModelScope.launch {
        noteRepository.updateReminder(note.id, triggerAtMillis, repeat, isDone = false)
        com.example.domain.service.ReminderSchedulerHelper.scheduleReminder(
            context = getApplication(),
            noteId = note.id,
            title = note.title.ifBlank { "OmniNotes Reminder" },
            content = note.content.ifBlank { "Scheduled note reminder" },
            triggerAtMillis = triggerAtMillis,
            repeat = repeat
        )
        showSnackbar("Reminder scheduled")
    }

    fun removeNoteReminder(noteId: String) = viewModelScope.launch {
        com.example.domain.service.ReminderSchedulerHelper.cancelReminder(getApplication(), noteId)
        noteRepository.updateReminder(noteId, null, "NONE", isDone = false)
        showSnackbar("Reminder removed")
    }

    fun addTag(name: String) = viewModelScope.launch {
        tagRepository.addTag(name)
        showSnackbar("Tag '$name' created")
    }

    fun deleteTag(name: String) = viewModelScope.launch {
        tagRepository.deleteTag(name)
        if (_selectedTagFilter.value == name) {
            _selectedTagFilter.value = null
        }
        showSnackbar("Tag '$name' deleted")
    }

    fun updateTheme(themeId: String) = viewModelScope.launch {
        settingsRepository.updateTheme(themeId)
    }

    fun updateAppearanceMode(mode: String) = viewModelScope.launch {
        settingsRepository.updateAppearanceMode(mode)
    }

    fun updateProfile(profile: UserProfile) = viewModelScope.launch {
        userProfileRepository.updateProfile(profile)
        showSnackbar("Profile updated")
    }

    fun resetProfile() = viewModelScope.launch {
        userProfileRepository.resetProfile()
        showSnackbar("Profile reset to default")
    }

    fun saveAIProvider(provider: AIProviderConfigEntity) = viewModelScope.launch {
        aiProviderRepository.saveProvider(provider)
        showSnackbar("AI Provider '${provider.name}' saved")
    }

    fun deleteAIProvider(id: String) = viewModelScope.launch {
        aiProviderRepository.deleteProvider(id)
        showSnackbar("AI Provider removed")
    }

    fun updateSettings(settings: AppSettingsEntity) = viewModelScope.launch {
        settingsRepository.updateSettings(settings)
        showSnackbar("Settings saved")
    }

    fun showSnackbar(message: String) {
        _snackbarMessage.value = message
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }
}
