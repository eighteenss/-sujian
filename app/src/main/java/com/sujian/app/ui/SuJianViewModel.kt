package com.sujian.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sujian.app.data.AlbumEntry
import com.sujian.app.data.AlbumSentenceCrossRef
import com.sujian.app.data.HomeCarouselSettings
import com.sujian.app.data.PersonalizationSettings
import com.sujian.app.data.SentenceEntry
import com.sujian.app.data.SentenceRepository
import com.sujian.app.data.ReminderSettings
import com.sujian.app.data.SavedSearchFilter
import com.sujian.app.data.SearchPreferences
import com.sujian.app.data.UserProfile
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SearchScope(val label: String) {
    All("全部"),
    Body("正文"),
    Tags("标签"),
    Source("来源"),
    Note("备注"),
    Untagged("无标签"),
    NoSource("无来源")
}

enum class SearchSort(val label: String) {
    Newest("最新创建"),
    Oldest("最早创建"),
    Updated("最近修改"),
    Longest("字数最多"),
    Shortest("字数最少")
}

data class TagItem(
    val name: String,
    val category: String
)

data class SourceItem(
    val name: String,
    val category: String
)

data class AlbumSummary(
    val album: AlbumEntry,
    val sentenceCount: Int
)

data class AutoDraftPrompt(
    val draftId: Long
)

data class BackupReminderState(
    val enabled: Boolean = true,
    val reminderDays: Int = 30,
    val lastBackupAt: Long = 0L,
    val promptVisible: Boolean = false
) {
    val nextReminderAt: Long
        get() = if (lastBackupAt > 0L) lastBackupAt + TimeUnit.DAYS.toMillis(reminderDays.toLong()) else 0L

    fun daysUntilNextReminder(now: Long = System.currentTimeMillis()): Long? {
        if (!enabled || lastBackupAt <= 0L) return null
        val remainingMillis = nextReminderAt - now
        return (remainingMillis / TimeUnit.DAYS.toMillis(1)).coerceAtLeast(0L)
    }
}

enum class ReminderPopupType {
    Birthday,
    FirstUseAnniversary,
    Festival,
    SentenceAnniversary
}

data class ReminderPopupState(
    val type: ReminderPopupType,
    val title: String,
    val message: String,
    val imageKey: String,
    val dismissKey: String
)

data class EditorState(
    val editing: SentenceEntry? = null,
    val body: String = "",
    val imageUri: String = "",
    val selectedTags: List<TagItem> = emptyList(),
    val selectedAlbumIds: Set<Long> = emptySet(),
    val source: SourceItem? = null,
    val note: String = "",
    val isFavorite: Boolean = false,
    val textAlign: String = "start",
    val textIndent: Int = 0,
    val textColor: String = "#24211E",
    val textSize: Int = 18,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false
) {
    val canSave: Boolean get() = body.isNotBlank()
    val characterCount: Int get() = body.length
}

data class SuJianUiState(
    val allEntries: List<SentenceEntry> = emptyList(),
    val drafts: List<SentenceEntry> = emptyList(),
    val trash: List<SentenceEntry> = emptyList(),
    val entries: List<SentenceEntry> = emptyList(),
    val query: String = "",
    val searchScope: SearchScope = SearchScope.All,
    val searchSort: SearchSort = SearchSort.Newest,
    val favoritesOnly: Boolean = false,
    val recentSearches: List<String> = emptyList(),
    val savedSearchFilters: List<SavedSearchFilter> = emptyList(),
    val homeCarouselSettings: HomeCarouselSettings = HomeCarouselSettings(),
    val personalizationSettings: PersonalizationSettings = PersonalizationSettings(),
    val editor: EditorState? = null,
    val autoDraftPrompt: AutoDraftPrompt? = null,
    val tagOptions: List<TagItem> = defaultTagOptions,
    val sourceOptions: List<SourceItem> = defaultSourceOptions,
    val backupPath: String = "",
    val backupReminder: BackupReminderState = BackupReminderState(),
    val reminderSettings: ReminderSettings = ReminderSettings(),
    val reminderPopup: ReminderPopupState? = null,
    val profile: UserProfile = UserProfile(),
    val initialSetupComplete: Boolean = true,
    val backupStatus: BackupStatus? = null,
    val importStatus: ImportStatus? = null,
    val albums: List<AlbumEntry> = emptyList(),
    val albumRefs: List<AlbumSentenceCrossRef> = emptyList(),
    val albumSummaries: List<AlbumSummary> = emptyList()
)

sealed interface BackupStatus {
    data object Running : BackupStatus
    data class Success(val path: String) : BackupStatus
    data class Error(val message: String) : BackupStatus
}

sealed interface ImportStatus {
    data object Running : ImportStatus
    data class Success(val count: Int) : ImportStatus
    data class Error(val message: String) : ImportStatus
}

private data class StoredEntries(
    val entries: List<SentenceEntry>,
    val drafts: List<SentenceEntry>,
    val trash: List<SentenceEntry>,
    val albums: List<AlbumEntry>,
    val albumRefs: List<AlbumSentenceCrossRef>
)

private data class SearchQueryState(
    val query: String,
    val scope: SearchScope,
    val sort: SearchSort,
    val favoritesOnly: Boolean
)

private data class DisplayPrefsState(
    val searchPreferences: SearchPreferences,
    val homeCarouselSettings: HomeCarouselSettings,
    val personalizationSettings: PersonalizationSettings
)

private data class RuntimePrefsState(
    val backupPath: String,
    val backupReminder: BackupReminderState,
    val reminderSettings: ReminderSettings,
    val reminderPopup: ReminderPopupState?,
    val profile: UserProfile,
    val initialSetupComplete: Boolean,
    val searchPreferences: SearchPreferences,
    val homeCarouselSettings: HomeCarouselSettings,
    val personalizationSettings: PersonalizationSettings,
    val backupStatus: BackupStatus?,
    val importStatus: ImportStatus?
)

private data class AppPrefsState(
    val backupPath: String,
    val backupReminder: BackupReminderState,
    val reminderSettings: ReminderSettings,
    val reminderPopup: ReminderPopupState?,
    val profile: UserProfile,
    val initialSetupComplete: Boolean,
    val searchPreferences: SearchPreferences,
    val homeCarouselSettings: HomeCarouselSettings,
    val personalizationSettings: PersonalizationSettings
)

private data class ReminderRuntimeState(
    val settings: ReminderSettings,
    val popup: ReminderPopupState?
)

private data class OperationStatusState(
    val backupStatus: BackupStatus?,
    val importStatus: ImportStatus?
)

private data class ProfileSetupState(
    val profile: UserProfile,
    val initialSetupComplete: Boolean
)

class SuJianViewModel(private val repository: SentenceRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val searchScope = MutableStateFlow(SearchScope.All)
    private val searchSort = MutableStateFlow(SearchSort.Newest)
    private val favoritesOnly = MutableStateFlow(false)
    private val editor = MutableStateFlow<EditorState?>(null)
    private val backupPath = MutableStateFlow(repository.getBackupPath())
    private val backupReminder = MutableStateFlow(
        BackupReminderState(
            enabled = repository.isBackupReminderEnabled(),
            reminderDays = repository.getBackupReminderDays(),
            lastBackupAt = repository.getLastBackupAt(),
            promptVisible = false
        )
    )
    private val profile = MutableStateFlow(repository.getProfile())
    private val initialSetupComplete = MutableStateFlow(repository.isInitialSetupComplete())
    private val reminderSettings = MutableStateFlow(repository.getReminderSettings())
    private val searchPreferences = MutableStateFlow(repository.getSearchPreferences())
    private val homeCarouselSettings = MutableStateFlow(repository.getHomeCarouselSettings())
    private val personalizationSettings = MutableStateFlow(repository.getPersonalizationSettings())
    private val reminderQueue = MutableStateFlow<List<ReminderPopupState>>(emptyList())
    private val backupStatus = MutableStateFlow<BackupStatus?>(null)
    private val importStatus = MutableStateFlow<ImportStatus?>(null)
    private val autoDraftPrompt = MutableStateFlow<AutoDraftPrompt?>(null)

    init {
        viewModelScope.launch {
            repository.cleanupExpiredTrash()
            refreshBackupReminderPrompt()
        }
    }

    // 发布内容和草稿分开观察：首页统计只使用已发布句子，草稿箱只消费 drafts。
    private val storedEntries = combine(
        repository.entries,
        repository.drafts,
        repository.trash,
        repository.albums,
        repository.albumRefs
    ) { entries, drafts, trash, albums, albumRefs ->
        StoredEntries(entries = entries, drafts = drafts, trash = trash, albums = albums, albumRefs = albumRefs)
    }

    private val searchQueryState = combine(
        query,
        searchScope,
        searchSort,
        favoritesOnly
    ) { search, scope, sort, onlyFavorites ->
        SearchQueryState(search, scope, sort, onlyFavorites)
    }

    private val contentState = combine(
        storedEntries,
        searchQueryState,
        editor
    ) { stored, searchState, editorState ->
        val filtered = stored.entries.filter { entry ->
            val matchesFavorite = !searchState.favoritesOnly || entry.isFavorite
            val matchesQuery = if (searchState.scope in listOf(SearchScope.Untagged, SearchScope.NoSource)) {
                entry.matchesSearch(searchState.query, searchState.scope)
            } else {
                searchState.query.isBlank() || entry.matchesSearch(searchState.query, searchState.scope)
            }
            matchesFavorite && matchesQuery
        }

        val sorted = filtered.sortedForSearch(searchState.sort)

        SuJianUiState(
            allEntries = stored.entries,
            drafts = stored.drafts,
            trash = stored.trash,
            entries = sorted,
            query = searchState.query,
            searchScope = searchState.scope,
            searchSort = searchState.sort,
            favoritesOnly = searchState.favoritesOnly,
            editor = editorState,
            tagOptions = stored.entries.extractTagOptions(),
            sourceOptions = stored.entries.extractSourceOptions(),
            albums = stored.albums,
            albumRefs = stored.albumRefs,
            albumSummaries = stored.entries.map { it.id }.toSet().let { publishedSentenceIds ->
                stored.albums.map { album ->
                    AlbumSummary(
                        album = album,
                        sentenceCount = stored.albumRefs.count {
                            it.albumId == album.id && it.sentenceId in publishedSentenceIds
                        }
                    )
                }
            }
        )
    }

    private val contentWithPrompt = combine(
        contentState,
        autoDraftPrompt
    ) { state, draftPrompt ->
        state.copy(autoDraftPrompt = draftPrompt)
    }

    private val reminderRuntimeState = combine(
        reminderSettings,
        reminderQueue
    ) { reminders, reminderItems ->
        ReminderRuntimeState(reminders, reminderItems.firstOrNull())
    }

    private val operationStatusState = combine(
        backupStatus,
        importStatus
    ) { backup, imported ->
        OperationStatusState(backup, imported)
    }

    private val profileSetupState = combine(
        profile,
        initialSetupComplete
    ) { profileState, setupComplete ->
        ProfileSetupState(profileState, setupComplete)
    }

    private val displayPrefsState = combine(
        searchPreferences,
        homeCarouselSettings,
        personalizationSettings
    ) { searches, carousel, personalization ->
        DisplayPrefsState(searches, carousel, personalization)
    }

    private val appPrefsState = combine(
        backupPath,
        backupReminder,
        reminderRuntimeState,
        profileSetupState,
        displayPrefsState
    ) { path, reminder, reminders, profileSetup, display ->
        AppPrefsState(
            backupPath = path,
            backupReminder = reminder,
            reminderSettings = reminders.settings,
            reminderPopup = reminders.popup,
            profile = profileSetup.profile,
            initialSetupComplete = profileSetup.initialSetupComplete,
            searchPreferences = display.searchPreferences,
            homeCarouselSettings = display.homeCarouselSettings,
            personalizationSettings = display.personalizationSettings
        )
    }

    private val runtimePrefsState = combine(
        appPrefsState,
        operationStatusState
    ) { prefs, operation ->
        RuntimePrefsState(
            backupPath = prefs.backupPath,
            backupReminder = prefs.backupReminder,
            reminderSettings = prefs.reminderSettings,
            reminderPopup = prefs.reminderPopup,
            profile = prefs.profile,
            initialSetupComplete = prefs.initialSetupComplete,
            searchPreferences = prefs.searchPreferences,
            homeCarouselSettings = prefs.homeCarouselSettings,
            personalizationSettings = prefs.personalizationSettings,
            backupStatus = operation.backupStatus,
            importStatus = operation.importStatus
        )
    }

    val uiState: StateFlow<SuJianUiState> = combine(
        contentWithPrompt,
        runtimePrefsState
    ) { state, runtime ->
        state.copy(
            backupPath = runtime.backupPath,
            backupReminder = runtime.backupReminder,
            reminderSettings = runtime.reminderSettings,
            reminderPopup = runtime.reminderPopup,
            profile = runtime.profile,
            initialSetupComplete = runtime.initialSetupComplete,
            recentSearches = runtime.searchPreferences.recentSearches,
            savedSearchFilters = runtime.searchPreferences.savedFilters,
            homeCarouselSettings = runtime.homeCarouselSettings,
            personalizationSettings = runtime.personalizationSettings,
            backupStatus = runtime.backupStatus,
            importStatus = runtime.importStatus
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SuJianUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun setSearchScope(value: SearchScope) {
        searchScope.value = value
    }

    fun setSearchSort(value: SearchSort) {
        searchSort.value = value
    }

    fun recordRecentSearch(value: String = query.value) {
        repository.addRecentSearch(value)
        searchPreferences.value = repository.getSearchPreferences()
    }

    fun saveCurrentSearchFilter() {
        val filter = SavedSearchFilter(
            name = "筛选 ${SimpleDateFormat("M月d日 HH:mm", Locale.CHINA).format(Date())}",
            query = query.value,
            scope = searchScope.value.name,
            favoritesOnly = favoritesOnly.value,
            sort = searchSort.value.name
        )
        repository.saveSearchFilter(filter)
        searchPreferences.value = repository.getSearchPreferences()
    }

    fun applySavedSearchFilter(filter: SavedSearchFilter) {
        query.value = filter.query
        searchScope.value = SearchScope.entries.firstOrNull { it.name == filter.scope } ?: SearchScope.All
        searchSort.value = SearchSort.entries.firstOrNull { it.name == filter.sort } ?: SearchSort.Newest
        favoritesOnly.value = filter.favoritesOnly
    }

    fun setCustomCarouselEnabled(enabled: Boolean) {
        repository.setCustomCarouselEnabled(enabled)
        homeCarouselSettings.value = repository.getHomeCarouselSettings()
    }

    fun setCustomCarouselSentenceIds(ids: List<Long>) {
        repository.setCustomCarouselSentenceIds(ids)
        homeCarouselSettings.value = repository.getHomeCarouselSettings()
    }

    fun setCustomCarouselTitle(title: String) {
        repository.setCustomCarouselTitle(title)
        homeCarouselSettings.value = repository.getHomeCarouselSettings()
    }

    fun setCarouselAutoIntervalSeconds(seconds: Int) {
        repository.setCarouselAutoIntervalSeconds(seconds)
        homeCarouselSettings.value = repository.getHomeCarouselSettings()
    }

    fun setDetailFontId(fontId: String) {
        repository.setDetailFontId(fontId)
        personalizationSettings.value = repository.getPersonalizationSettings()
    }

    fun setSelectedThemeId(themeId: String) {
        repository.setSelectedThemeId(themeId)
        personalizationSettings.value = repository.getPersonalizationSettings()
    }

    fun setSelectedSentenceTemplateId(templateId: String) {
        repository.setSelectedSentenceTemplateId(templateId)
        personalizationSettings.value = repository.getPersonalizationSettings()
    }

    fun setThemeSaturation(value: Float) {
        repository.setThemeSaturation(value)
        personalizationSettings.value = repository.getPersonalizationSettings()
    }

    fun setThemeTransparency(value: Float) {
        repository.setThemeTransparency(value)
        personalizationSettings.value = repository.getPersonalizationSettings()
    }

    fun filterByTagCategory(category: String) {
        query.value = category
        searchScope.value = SearchScope.Tags
        favoritesOnly.value = false
    }

    fun filterUntagged() {
        query.value = ""
        searchScope.value = SearchScope.Untagged
        favoritesOnly.value = false
    }

    fun filterNoSource() {
        query.value = ""
        searchScope.value = SearchScope.NoSource
        favoritesOnly.value = false
    }

    fun filterBySourceCategory(category: String) {
        query.value = category
        searchScope.value = SearchScope.Source
        favoritesOnly.value = false
    }

    fun toggleFavoritesOnly() {
        favoritesOnly.update { !it }
    }

    fun startCreate() {
        autoDraftPrompt.value = null
        editor.value = EditorState()
    }

    fun startEdit(entry: SentenceEntry) {
        autoDraftPrompt.value = null
        val linkedAlbumIds = uiState.value.albumRefs
            .filter { it.sentenceId == entry.id }
            .map { it.albumId }
            .toSet()
        editor.value = EditorState(
            editing = entry,
            body = entry.body,
            imageUri = entry.imageUri,
            selectedTags = parseTags(entry.tags, entry.tagCategories),
            selectedAlbumIds = linkedAlbumIds,
            source = entry.source.takeIf { it.isNotBlank() }?.let {
                SourceItem(name = it, category = entry.sourceCategory.ifBlank { "摘抄" })
            },
            note = entry.note,
            isFavorite = entry.isFavorite,
            textAlign = entry.textAlign,
            textIndent = entry.textIndent,
            textColor = entry.textColor,
            textSize = entry.textSize,
            isBold = entry.isBold,
            isItalic = entry.isItalic,
            isUnderline = entry.isUnderline
        )
    }

    fun dismissEditor() {
        autoDraftPrompt.value = null
        editor.value = null
    }

    fun requestExitEditor() {
        if (autoDraftPrompt.value != null) return
        val current = editor.value ?: return
        val editingEntry = current.editing
        if (editingEntry != null && !editingEntry.isDraft) {
            editor.value = null
            return
        }
        if (!current.canSave) {
            editor.value = null
            return
        }
        if (editingEntry?.isDraft == true) {
            viewModelScope.launch {
                saveDraftInternal(current, isAutoDraft = false)
                autoDraftPrompt.value = null
                editor.value = null
            }
            return
        }

        viewModelScope.launch {
            val draftId = saveDraftInternal(current, isAutoDraft = true)
            if (draftId > 0L) {
                autoDraftPrompt.value = AutoDraftPrompt(draftId)
            } else {
                editor.value = null
            }
        }
    }

    fun continueEditingAfterAutoDraft() {
        val prompt = autoDraftPrompt.value ?: return
        viewModelScope.launch {
            repository.deletePermanentlyById(prompt.draftId)
            autoDraftPrompt.value = null
        }
    }

    fun keepAutoDraftAndExit() {
        autoDraftPrompt.value = null
        editor.value = null
    }

    fun updateEditor(transform: (EditorState) -> EditorState) {
        editor.update { current -> current?.let(transform) }
    }

    fun saveEditor() {
        val current = editor.value ?: return
        if (!current.canSave) return

        viewModelScope.launch {
            val sentenceId = repository.save(
                current = current.editing,
                body = current.body,
                tags = current.selectedTags.joinToString(",") { it.name },
                tagCategories = current.selectedTags.joinToString("|") { "${it.name}=${it.category}" },
                source = current.source?.name.orEmpty(),
                sourceCategory = current.source?.category.orEmpty(),
                note = current.note,
                isFavorite = current.isFavorite,
                isDraft = false,
                isAutoDraft = false,
                imageUri = current.imageUri,
                textAlign = current.textAlign,
                textIndent = current.textIndent,
                textColor = current.textColor,
                textSize = current.textSize,
                isBold = current.isBold,
                isItalic = current.isItalic,
                isUnderline = current.isUnderline
            )
            syncSentenceAlbums(sentenceId, current.selectedAlbumIds)
            autoDraftPrompt.value = null
            editor.value = null
        }
    }

    fun saveDraft() {
        val current = editor.value ?: return
        if (!current.canSave) return
        if (current.editing?.isDraft == false) return

        viewModelScope.launch {
            saveDraftInternal(current, isAutoDraft = false)
            autoDraftPrompt.value = null
            editor.value = null
        }
    }

    private suspend fun saveDraftInternal(
        current: EditorState,
        isAutoDraft: Boolean
    ): Long {
        val target = if (isAutoDraft) null else current.editing?.takeIf { it.isDraft }
        val sentenceId = repository.save(
            current = target,
            body = current.body,
            tags = current.selectedTags.joinToString(",") { it.name },
            tagCategories = current.selectedTags.joinToString("|") { "${it.name}=${it.category}" },
            source = current.source?.name.orEmpty(),
            sourceCategory = current.source?.category.orEmpty(),
            note = current.note,
            isFavorite = current.isFavorite,
            isDraft = true,
            isAutoDraft = isAutoDraft,
            imageUri = current.imageUri,
            textAlign = current.textAlign,
            textIndent = current.textIndent,
            textColor = current.textColor,
            textSize = current.textSize,
            isBold = current.isBold,
            isItalic = current.isItalic,
            isUnderline = current.isUnderline
        )
        syncSentenceAlbums(sentenceId, current.selectedAlbumIds)
        return sentenceId
    }

    private suspend fun syncSentenceAlbums(sentenceId: Long, selectedAlbumIds: Set<Long>) {
        if (sentenceId <= 0L) return
        val currentAlbumIds = uiState.value.albumRefs
            .filter { it.sentenceId == sentenceId }
            .map { it.albumId }
            .toSet()
        (selectedAlbumIds - currentAlbumIds).forEach { albumId ->
            repository.addSentenceToAlbum(albumId, sentenceId)
        }
        (currentAlbumIds - selectedAlbumIds).forEach { albumId ->
            repository.removeSentenceFromAlbum(albumId, sentenceId)
        }
    }

    fun toggleFavorite(entry: SentenceEntry) {
        viewModelScope.launch {
            repository.toggleFavorite(entry)
        }
    }

    fun delete(entry: SentenceEntry) {
        viewModelScope.launch {
            repository.delete(entry)
        }
    }

    fun deletePermanently(entry: SentenceEntry) {
        viewModelScope.launch {
            repository.deletePermanently(entry)
        }
    }

    fun emptyTrash(entries: List<SentenceEntry>) {
        viewModelScope.launch {
            repository.emptyTrash(entries)
        }
    }

    fun setBackupPath(value: String) {
        repository.setBackupPath(value)
        backupPath.value = repository.getBackupPath()
    }

    fun setBackupReminderEnabled(enabled: Boolean) {
        repository.setBackupReminderEnabled(enabled)
        backupReminder.update { it.copy(enabled = enabled, promptVisible = false) }
    }

    fun setBackupReminderDays(days: Int) {
        val value = days.coerceIn(1, 365)
        repository.setBackupReminderDays(value)
        backupReminder.update { it.copy(reminderDays = value, promptVisible = false) }
        refreshBackupReminderPrompt()
    }

    fun snoozeBackupReminder() {
        repository.snoozeBackupReminder(days = 7)
        backupReminder.update { it.copy(promptVisible = false) }
    }

    fun openBackupFromReminder() {
        backupReminder.update { it.copy(promptVisible = false) }
    }

    private fun refreshBackupReminderPrompt() {
        val enabled = repository.isBackupReminderEnabled()
        val reminderDays = repository.getBackupReminderDays()
        val lastBackupAt = repository.getLastBackupAt()
        val now = System.currentTimeMillis()
        val snoozedUntil = repository.getBackupReminderSnoozedUntil()
        val due = enabled &&
            lastBackupAt > 0L &&
            now - lastBackupAt >= TimeUnit.DAYS.toMillis(reminderDays.toLong()) &&
            now >= snoozedUntil
        backupReminder.value = BackupReminderState(
            enabled = enabled,
            reminderDays = reminderDays,
            lastBackupAt = lastBackupAt,
            promptVisible = due
        )
    }

    fun setProfile(value: UserProfile) {
        repository.setProfile(value)
        profile.value = repository.getProfile()
    }

    fun completeInitialSetup(value: UserProfile) {
        repository.setProfile(value)
        repository.markInitialSetupComplete()
        profile.value = repository.getProfile()
        initialSetupComplete.value = true
    }

    fun setAnniversaryReminderEnabled(enabled: Boolean) {
        repository.setAnniversaryReminderEnabled(enabled)
        reminderSettings.value = repository.getReminderSettings()
        reminderQueue.value = emptyList()
    }

    fun setFestivalReminderEnabled(enabled: Boolean) {
        repository.setFestivalReminderEnabled(enabled)
        reminderSettings.value = repository.getReminderSettings()
        reminderQueue.value = emptyList()
    }

    fun setBirthdayReminderEnabled(enabled: Boolean) {
        repository.setBirthdayReminderEnabled(enabled)
        reminderSettings.value = repository.getReminderSettings()
        reminderQueue.value = emptyList()
    }

    fun refreshReminderPromptForHome() {
        if (reminderQueue.value.isNotEmpty()) return
        val state = uiState.value
        val today = Calendar.getInstance(Locale.CHINA)
        val dateKey = reminderDateKey(today)
        val candidates = buildList {
            buildBirthdayReminder(state.profile, state.reminderSettings, today, dateKey)?.let(::add)
            buildFirstUseAnniversaryReminder(state.reminderSettings, repository.getFirstUseAt(), today, dateKey)?.let(::add)
            buildFestivalReminder(state.reminderSettings, today, dateKey)?.let(::add)
            buildSentenceAnniversaryReminder(state.reminderSettings, state.allEntries, today, dateKey)?.let(::add)
        }.filterNot { repository.wasReminderDismissed(it.dismissKey) }

        reminderQueue.value = candidates
    }

    fun dismissCurrentReminder() {
        val current = reminderQueue.value.firstOrNull() ?: return
        repository.markReminderDismissed(
            dismissKey = current.dismissKey,
            record = "${formatReminderDate(Date())} · ${current.title}"
        )
        reminderSettings.value = repository.getReminderSettings()
        reminderQueue.value = reminderQueue.value.drop(1)
    }

    fun createBackup(entries: List<SentenceEntry>) {
        if (backupStatus.value == BackupStatus.Running) return
        backupStatus.value = BackupStatus.Running
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                repository.createBackup(entries, backupPath.value)
            }
            backupStatus.value = result.fold(
                onSuccess = {
                    repository.markBackupCreated()
                    refreshBackupReminderPrompt()
                    BackupStatus.Success(it.absolutePath)
                },
                onFailure = { BackupStatus.Error(it.message ?: "备份失败") }
            )
        }
    }

    fun clearBackupStatus() {
        backupStatus.value = null
    }

    fun importBackup(path: String) {
        if (importStatus.value == ImportStatus.Running) return
        importStatus.value = ImportStatus.Running
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                repository.importBackup(path)
            }
            importStatus.value = result.fold(
                onSuccess = { ImportStatus.Success(it) },
                onFailure = { ImportStatus.Error(it.message ?: "导入失败") }
            )
        }
    }

    fun clearImportStatus() {
        importStatus.value = null
    }

    fun createAlbum(name: String) {
        viewModelScope.launch {
            repository.createAlbum(name)
        }
    }

    fun renameAlbum(album: AlbumEntry, name: String) {
        viewModelScope.launch {
            repository.renameAlbum(album, name)
        }
    }

    fun updateAlbum(album: AlbumEntry) {
        viewModelScope.launch {
            repository.updateAlbum(album)
        }
    }

    fun deleteAlbum(album: AlbumEntry) {
        viewModelScope.launch {
            repository.deleteAlbum(album)
        }
    }

    fun addSentenceToAlbum(albumId: Long, sentenceId: Long) {
        viewModelScope.launch {
            repository.addSentenceToAlbum(albumId, sentenceId)
        }
    }

    fun removeSentenceFromAlbum(albumId: Long, sentenceId: Long) {
        viewModelScope.launch {
            repository.removeSentenceFromAlbum(albumId, sentenceId)
        }
    }

    fun moveSentenceToAlbum(fromAlbumId: Long, toAlbumId: Long, sentenceId: Long) {
        viewModelScope.launch {
            repository.moveSentenceToAlbum(fromAlbumId, toAlbumId, sentenceId)
        }
    }

    fun renameTag(oldTag: TagItem, newTag: TagItem) {
        viewModelScope.launch {
            uiState.value.allEntries.forEach { entry ->
                val tags = parseTags(entry.tags, entry.tagCategories)
                if (tags.any { it == oldTag }) {
                    val updated = tags.map { if (it == oldTag) newTag else it }.distinct()
                    repository.updateEntry(
                        entry.copy(
                            tags = updated.joinToString(",") { it.name },
                            tagCategories = updated.joinToString("|") { "${it.name}=${it.category}" }
                        )
                    )
                }
            }
        }
    }

    fun mergeTag(fromTag: TagItem, intoTag: TagItem) {
        renameTag(fromTag, intoTag)
    }

    fun deleteTag(tag: TagItem) {
        viewModelScope.launch {
            uiState.value.allEntries.forEach { entry ->
                val updated = parseTags(entry.tags, entry.tagCategories).filterNot { it == tag }
                if (updated.size != parseTags(entry.tags, entry.tagCategories).size) {
                    repository.updateEntry(
                        entry.copy(
                            tags = updated.joinToString(",") { it.name },
                            tagCategories = updated.joinToString("|") { "${it.name}=${it.category}" }
                        )
                    )
                }
            }
        }
    }

    fun renameSource(oldSource: SourceItem, newSource: SourceItem) {
        viewModelScope.launch {
            uiState.value.allEntries
                .filter { it.source == oldSource.name && it.sourceCategory == oldSource.category }
                .forEach { entry ->
                    repository.updateEntry(entry.copy(source = newSource.name, sourceCategory = newSource.category))
            }
        }
    }

    fun mergeSource(fromSource: SourceItem, intoSource: SourceItem) {
        renameSource(fromSource, intoSource)
    }

    fun deleteSource(source: SourceItem) {
        viewModelScope.launch {
            uiState.value.allEntries
                .filter { it.source == source.name && it.sourceCategory == source.category }
                .forEach { entry ->
                    repository.updateEntry(entry.copy(source = "", sourceCategory = ""))
                }
        }
    }
}

private fun buildBirthdayReminder(
    profile: UserProfile,
    settings: ReminderSettings,
    today: Calendar,
    dateKey: String
): ReminderPopupState? {
    if (!settings.birthdayEnabled || !profile.isBirthdayToday(today.timeInMillis)) return null
    return ReminderPopupState(
        type = ReminderPopupType.Birthday,
        title = "生日祝福",
        message = "今天是你的生日，愿你仍有温柔可写。",
        imageKey = "birthday",
        dismissKey = "birthday_$dateKey"
    )
}

private fun buildFirstUseAnniversaryReminder(
    settings: ReminderSettings,
    firstUseAt: Long,
    today: Calendar,
    dateKey: String
): ReminderPopupState? {
    if (!settings.anniversaryEnabled) return null
    val firstUse = Calendar.getInstance(Locale.CHINA).apply { timeInMillis = firstUseAt }
    val years = today.get(Calendar.YEAR) - firstUse.get(Calendar.YEAR)
    if (years <= 0) return null

    val anniversary = Calendar.getInstance(Locale.CHINA).apply {
        timeInMillis = firstUseAt
        set(Calendar.YEAR, today.get(Calendar.YEAR))
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val todayStart = today.copyAtStartOfDay()
    val daysAfterAnniversary = ((todayStart.timeInMillis - anniversary.timeInMillis) / TimeUnit.DAYS.toMillis(1))
    if (daysAfterAnniversary !in 0..7) return null

    return ReminderPopupState(
        type = ReminderPopupType.FirstUseAnniversary,
        title = "素笺纪念日",
        message = "你使用素笺已经满 $years 年了。",
        imageKey = "new_year",
        dismissKey = "first_use_${today.get(Calendar.YEAR)}"
    )
}

private fun buildSentenceAnniversaryReminder(
    settings: ReminderSettings,
    entries: List<SentenceEntry>,
    today: Calendar,
    dateKey: String
): ReminderPopupState? {
    if (!settings.anniversaryEnabled) return null
    val todayMonth = today.get(Calendar.MONTH)
    val todayDay = today.get(Calendar.DAY_OF_MONTH)
    val match = entries
        .asSequence()
        .map { entry -> entry to Calendar.getInstance(Locale.CHINA).apply { timeInMillis = entry.createdAt } }
        .filter { (_, created) ->
            created.get(Calendar.MONTH) == todayMonth &&
                created.get(Calendar.DAY_OF_MONTH) == todayDay &&
                today.get(Calendar.YEAR) - created.get(Calendar.YEAR) >= 1
        }
        .sortedByDescending { (entry, _) -> entry.createdAt }
        .firstOrNull() ?: return null
    val years = today.get(Calendar.YEAR) - match.second.get(Calendar.YEAR)
    return ReminderPopupState(
        type = ReminderPopupType.SentenceAnniversary,
        title = "句子周年回顾",
        message = "这条句子是 ${years} 年前的今天写下的。",
        imageKey = "new_year",
        dismissKey = "sentence_anniversary_$dateKey"
    )
}

private fun buildFestivalReminder(
    settings: ReminderSettings,
    today: Calendar,
    dateKey: String
): ReminderPopupState? {
    if (!settings.festivalEnabled) return null
    val festival = festivalFor(today) ?: return null
    return ReminderPopupState(
        type = ReminderPopupType.Festival,
        title = festival.title,
        message = festival.message,
        imageKey = festival.imageKey,
        dismissKey = "festival_${festival.imageKey}_$dateKey"
    )
}

private data class FestivalReminder(
    val title: String,
    val message: String,
    val imageKey: String
)

private fun festivalFor(today: Calendar): FestivalReminder? {
    val year = today.get(Calendar.YEAR)
    val month = today.get(Calendar.MONTH) + 1
    val day = today.get(Calendar.DAY_OF_MONTH)
    val fixed = when (month to day) {
        1 to 1 -> FestivalReminder("元旦快乐", "新岁启封，万事可写。", "new_year")
        2 to 14 -> FestivalReminder("情人节快乐", "愿所念皆有回响。", "valentine")
        3 to 12 -> FestivalReminder("植树节快乐", "把春天写进土壤。", "arbor_day")
        5 to 1 -> FestivalReminder("劳动节快乐", "愿每份努力都有回声。", "labor_day")
        5 to 4 -> FestivalReminder("青年节快乐", "愿心中有光，笔下有路。", "youth_day")
        6 to 1 -> FestivalReminder("儿童节快乐", "愿好奇心一直发光。", "childrens_day")
        9 to 10 -> FestivalReminder("教师节快乐", "愿教诲如灯，照见来路。", "teachers_day")
        10 to 1 -> FestivalReminder("国庆快乐", "山河无恙，笔下有光。", "national_day")
        12 to 25 -> FestivalReminder("圣诞快乐", "愿冬夜有光，心事有暖。", "christmas")
        else -> null
    }
    if (fixed != null) return fixed

    if (month == 5 && day == nthWeekdayOfMonth(year, Calendar.MAY, Calendar.SUNDAY, 2)) {
        return FestivalReminder("母亲节快乐", "愿爱被看见，也被好好珍藏。", "mothers_day")
    }
    if (month == 6 && day == nthWeekdayOfMonth(year, Calendar.JUNE, Calendar.SUNDAY, 3)) {
        return FestivalReminder("父亲节快乐", "愿沉默的爱也被听见。", "fathers_day")
    }

    val table = solarFestivalTable2026To2035[year]?.get("%02d-%02d".format(month, day))
    return table
}

// 农历节日与清明先内置 2026-2035 日期表，后续若接入更完整农历算法，可集中替换这里。
private val solarFestivalTable2026To2035: Map<Int, Map<String, FestivalReminder>> = mapOf(
    2026 to mapOf(
        "02-17" to FestivalReminder("春节快乐", "新岁开笔，万事生辉。", "spring_festival"),
        "03-03" to FestivalReminder("元宵快乐", "灯火团圆，心事皆暖。", "lantern_festival"),
        "04-05" to FestivalReminder("清明安康", "雨落春深，念有归处。", "qingming"),
        "06-19" to FestivalReminder("端午安康", "粽香入夏，纸上生风。", "dragon_boat"),
        "08-19" to FestivalReminder("七夕快乐", "星河有约，所念成诗。", "qixi"),
        "09-25" to FestivalReminder("中秋快乐", "月满人间，纸上团圆。", "mid_autumn"),
        "10-18" to FestivalReminder("重阳安康", "秋高意远，念念长安。", "double_ninth"),
        "02-16" to FestivalReminder("除夕快乐", "岁末围炉，万事更新。", "new_year_eve")
    ),
    2027 to mapOf(
        "02-06" to FestivalReminder("春节快乐", "新岁开笔，万事生辉。", "spring_festival"),
        "02-20" to FestivalReminder("元宵快乐", "灯火团圆，心事皆暖。", "lantern_festival"),
        "04-05" to FestivalReminder("清明安康", "雨落春深，念有归处。", "qingming"),
        "06-09" to FestivalReminder("端午安康", "粽香入夏，纸上生风。", "dragon_boat"),
        "08-08" to FestivalReminder("七夕快乐", "星河有约，所念成诗。", "qixi"),
        "09-15" to FestivalReminder("中秋快乐", "月满人间，纸上团圆。", "mid_autumn"),
        "10-08" to FestivalReminder("重阳安康", "秋高意远，念念长安。", "double_ninth"),
        "02-05" to FestivalReminder("除夕快乐", "岁末围炉，万事更新。", "new_year_eve")
    ),
    2028 to mapOf(
        "01-26" to FestivalReminder("春节快乐", "新岁开笔，万事生辉。", "spring_festival"),
        "02-09" to FestivalReminder("元宵快乐", "灯火团圆，心事皆暖。", "lantern_festival"),
        "04-04" to FestivalReminder("清明安康", "雨落春深，念有归处。", "qingming"),
        "05-28" to FestivalReminder("端午安康", "粽香入夏，纸上生风。", "dragon_boat"),
        "07-28" to FestivalReminder("七夕快乐", "星河有约，所念成诗。", "qixi"),
        "09-03" to FestivalReminder("中秋快乐", "月满人间，纸上团圆。", "mid_autumn"),
        "09-27" to FestivalReminder("重阳安康", "秋高意远，念念长安。", "double_ninth"),
        "01-25" to FestivalReminder("除夕快乐", "岁末围炉，万事更新。", "new_year_eve")
    ),
    2029 to mapOf(
        "02-13" to FestivalReminder("春节快乐", "新岁开笔，万事生辉。", "spring_festival"),
        "02-27" to FestivalReminder("元宵快乐", "灯火团圆，心事皆暖。", "lantern_festival"),
        "04-04" to FestivalReminder("清明安康", "雨落春深，念有归处。", "qingming"),
        "06-16" to FestivalReminder("端午安康", "粽香入夏，纸上生风。", "dragon_boat"),
        "08-16" to FestivalReminder("七夕快乐", "星河有约，所念成诗。", "qixi"),
        "09-22" to FestivalReminder("中秋快乐", "月满人间，纸上团圆。", "mid_autumn"),
        "10-16" to FestivalReminder("重阳安康", "秋高意远，念念长安。", "double_ninth"),
        "02-12" to FestivalReminder("除夕快乐", "岁末围炉，万事更新。", "new_year_eve")
    ),
    2030 to mapOf(
        "02-03" to FestivalReminder("春节快乐", "新岁开笔，万事生辉。", "spring_festival"),
        "02-17" to FestivalReminder("元宵快乐", "灯火团圆，心事皆暖。", "lantern_festival"),
        "04-05" to FestivalReminder("清明安康", "雨落春深，念有归处。", "qingming"),
        "06-05" to FestivalReminder("端午安康", "粽香入夏，纸上生风。", "dragon_boat"),
        "08-05" to FestivalReminder("七夕快乐", "星河有约，所念成诗。", "qixi"),
        "09-12" to FestivalReminder("中秋快乐", "月满人间，纸上团圆。", "mid_autumn"),
        "10-05" to FestivalReminder("重阳安康", "秋高意远，念念长安。", "double_ninth"),
        "02-02" to FestivalReminder("除夕快乐", "岁末围炉，万事更新。", "new_year_eve")
    ),
    2031 to mapOf(
        "01-23" to FestivalReminder("春节快乐", "新岁开笔，万事生辉。", "spring_festival"),
        "02-06" to FestivalReminder("元宵快乐", "灯火团圆，心事皆暖。", "lantern_festival"),
        "04-05" to FestivalReminder("清明安康", "雨落春深，念有归处。", "qingming"),
        "05-25" to FestivalReminder("端午安康", "粽香入夏，纸上生风。", "dragon_boat"),
        "07-25" to FestivalReminder("七夕快乐", "星河有约，所念成诗。", "qixi"),
        "09-01" to FestivalReminder("中秋快乐", "月满人间，纸上团圆。", "mid_autumn"),
        "09-25" to FestivalReminder("重阳安康", "秋高意远，念念长安。", "double_ninth"),
        "01-22" to FestivalReminder("除夕快乐", "岁末围炉，万事更新。", "new_year_eve")
    ),
    2032 to mapOf(
        "02-11" to FestivalReminder("春节快乐", "新岁开笔，万事生辉。", "spring_festival"),
        "02-25" to FestivalReminder("元宵快乐", "灯火团圆，心事皆暖。", "lantern_festival"),
        "04-04" to FestivalReminder("清明安康", "雨落春深，念有归处。", "qingming"),
        "06-12" to FestivalReminder("端午安康", "粽香入夏，纸上生风。", "dragon_boat"),
        "08-12" to FestivalReminder("七夕快乐", "星河有约，所念成诗。", "qixi"),
        "09-19" to FestivalReminder("中秋快乐", "月满人间，纸上团圆。", "mid_autumn"),
        "10-12" to FestivalReminder("重阳安康", "秋高意远，念念长安。", "double_ninth"),
        "02-10" to FestivalReminder("除夕快乐", "岁末围炉，万事更新。", "new_year_eve")
    ),
    2033 to mapOf(
        "01-31" to FestivalReminder("春节快乐", "新岁开笔，万事生辉。", "spring_festival"),
        "02-14" to FestivalReminder("元宵快乐", "灯火团圆，心事皆暖。", "lantern_festival"),
        "04-04" to FestivalReminder("清明安康", "雨落春深，念有归处。", "qingming"),
        "06-01" to FestivalReminder("端午安康", "粽香入夏，纸上生风。", "dragon_boat"),
        "08-01" to FestivalReminder("七夕快乐", "星河有约，所念成诗。", "qixi"),
        "09-08" to FestivalReminder("中秋快乐", "月满人间，纸上团圆。", "mid_autumn"),
        "10-01" to FestivalReminder("重阳安康", "秋高意远，念念长安。", "double_ninth"),
        "01-30" to FestivalReminder("除夕快乐", "岁末围炉，万事更新。", "new_year_eve")
    ),
    2034 to mapOf(
        "02-19" to FestivalReminder("春节快乐", "新岁开笔，万事生辉。", "spring_festival"),
        "03-05" to FestivalReminder("元宵快乐", "灯火团圆，心事皆暖。", "lantern_festival"),
        "04-05" to FestivalReminder("清明安康", "雨落春深，念有归处。", "qingming"),
        "06-20" to FestivalReminder("端午安康", "粽香入夏，纸上生风。", "dragon_boat"),
        "08-20" to FestivalReminder("七夕快乐", "星河有约，所念成诗。", "qixi"),
        "09-27" to FestivalReminder("中秋快乐", "月满人间，纸上团圆。", "mid_autumn"),
        "10-20" to FestivalReminder("重阳安康", "秋高意远，念念长安。", "double_ninth"),
        "02-18" to FestivalReminder("除夕快乐", "岁末围炉，万事更新。", "new_year_eve")
    ),
    2035 to mapOf(
        "02-08" to FestivalReminder("春节快乐", "新岁开笔，万事生辉。", "spring_festival"),
        "02-22" to FestivalReminder("元宵快乐", "灯火团圆，心事皆暖。", "lantern_festival"),
        "04-05" to FestivalReminder("清明安康", "雨落春深，念有归处。", "qingming"),
        "06-10" to FestivalReminder("端午安康", "粽香入夏，纸上生风。", "dragon_boat"),
        "08-10" to FestivalReminder("七夕快乐", "星河有约，所念成诗。", "qixi"),
        "09-16" to FestivalReminder("中秋快乐", "月满人间，纸上团圆。", "mid_autumn"),
        "10-09" to FestivalReminder("重阳安康", "秋高意远，念念长安。", "double_ninth"),
        "02-07" to FestivalReminder("除夕快乐", "岁末围炉，万事更新。", "new_year_eve")
    )
)

private fun nthWeekdayOfMonth(year: Int, month: Int, weekday: Int, nth: Int): Int {
    val calendar = Calendar.getInstance(Locale.CHINA).apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, 1)
    }
    var count = 0
    while (calendar.get(Calendar.MONTH) == month) {
        if (calendar.get(Calendar.DAY_OF_WEEK) == weekday) {
            count += 1
            if (count == nth) return calendar.get(Calendar.DAY_OF_MONTH)
        }
        calendar.add(Calendar.DAY_OF_MONTH, 1)
    }
    return -1
}

private fun reminderDateKey(calendar: Calendar): String {
    return "%04d%02d%02d".format(
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.DAY_OF_MONTH)
    )
}

private fun Calendar.copyAtStartOfDay(): Calendar {
    return (clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
}

private fun formatReminderDate(date: Date): String {
    return SimpleDateFormat("yyyy年M月d日 HH:mm", Locale.CHINA).format(date)
}

class SuJianViewModelFactory(
    private val repository: SentenceRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SuJianViewModel(repository) as T
    }
}

val defaultTagCategories = listOf("情感", "哲学", "文艺", "抽象")
val defaultSourceCategories = listOf("摘抄", "原创", "灵感", "台词", "诗句")

private val defaultTagOptions = listOf(
    TagItem("治愈", "情感"),
    TagItem("孤独", "情感"),
    TagItem("存在", "哲学"),
    TagItem("自由", "哲学"),
    TagItem("诗意", "文艺"),
    TagItem("意象", "抽象")
)

private val defaultSourceOptions = listOf(
    SourceItem("随手记录", "原创"),
    SourceItem("读书摘录", "摘抄"),
    SourceItem("电影台词", "台词"),
    SourceItem("诗句灵感", "诗句")
)

fun parseTags(rawTags: String, rawCategories: String): List<TagItem> {
    val categoryMap = rawCategories.split("|")
        .mapNotNull { item ->
            val parts = item.split("=", limit = 2)
            if (parts.size == 2 && parts[0].isNotBlank()) parts[0].trim() to parts[1].trim() else null
        }
        .toMap()

    return splitTags(rawTags).map { tag ->
        TagItem(name = tag, category = categoryMap[tag].orEmpty().ifBlank { "情感" })
    }
}

private fun List<SentenceEntry>.extractTagOptions(): List<TagItem> {
    return (flatMap { parseTags(it.tags, it.tagCategories) } + defaultTagOptions)
        .distinctBy { "${it.category}:${it.name}" }
        .sortedWith(compareBy<TagItem> { it.category }.thenBy { it.name })
}

private fun List<SentenceEntry>.extractSourceOptions(): List<SourceItem> {
    val saved = mapNotNull { entry ->
        entry.source.takeIf { it.isNotBlank() }?.let {
            SourceItem(name = it, category = entry.sourceCategory.ifBlank { "摘抄" })
        }
    }
    return (saved + defaultSourceOptions)
        .distinctBy { "${it.category}:${it.name}" }
        .sortedWith(compareBy<SourceItem> { it.category }.thenBy { it.name })
}

private fun SentenceEntry.matchesSearch(search: String, scope: SearchScope): Boolean {
    fun String.hasSearch() = contains(search, ignoreCase = true)
    return when (scope) {
        SearchScope.All -> body.hasSearch() ||
            tags.hasSearch() ||
            tagCategories.hasSearch() ||
            source.hasSearch() ||
            sourceCategory.hasSearch() ||
            note.hasSearch()
        SearchScope.Body -> body.hasSearch()
        SearchScope.Tags -> tags.hasSearch() || tagCategories.hasSearch()
        SearchScope.Source -> source.hasSearch() || sourceCategory.hasSearch()
        SearchScope.Note -> note.hasSearch()
        SearchScope.Untagged -> splitTags(tags).isEmpty()
        SearchScope.NoSource -> source.isBlank()
    }
}

private fun List<SentenceEntry>.sortedForSearch(sort: SearchSort): List<SentenceEntry> {
    return when (sort) {
        SearchSort.Newest -> sortedByDescending { it.createdAt }
        SearchSort.Oldest -> sortedBy { it.createdAt }
        SearchSort.Updated -> sortedByDescending { it.updatedAt }
        SearchSort.Longest -> sortedByDescending { it.body.length }
        SearchSort.Shortest -> sortedBy { it.body.length }
    }
}

fun splitTags(raw: String): List<String> {
    return raw.split(",", "，", " ", "、")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
}
