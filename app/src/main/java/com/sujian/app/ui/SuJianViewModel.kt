package com.sujian.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sujian.app.data.AlbumEntry
import com.sujian.app.data.AlbumSentenceCrossRef
import com.sujian.app.data.SentenceEntry
import com.sujian.app.data.SentenceRepository
import com.sujian.app.data.UserProfile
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
    val favoritesOnly: Boolean = false,
    val editor: EditorState? = null,
    val autoDraftPrompt: AutoDraftPrompt? = null,
    val tagOptions: List<TagItem> = defaultTagOptions,
    val sourceOptions: List<SourceItem> = defaultSourceOptions,
    val backupPath: String = "",
    val backupReminder: BackupReminderState = BackupReminderState(),
    val profile: UserProfile = UserProfile(),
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

private data class RuntimePrefsState(
    val backupPath: String,
    val backupReminder: BackupReminderState,
    val profile: UserProfile,
    val backupStatus: BackupStatus?,
    val importStatus: ImportStatus?
)

class SuJianViewModel(private val repository: SentenceRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val searchScope = MutableStateFlow(SearchScope.All)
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

    private val contentState = combine(
        storedEntries,
        query,
        searchScope,
        favoritesOnly,
        editor
    ) { stored, search, scope, onlyFavorites, editorState ->
        val filtered = stored.entries.filter { entry ->
            val matchesFavorite = !onlyFavorites || entry.isFavorite
            val matchesQuery = if (scope in listOf(SearchScope.Untagged, SearchScope.NoSource)) {
                entry.matchesSearch(search, scope)
            } else {
                search.isBlank() || entry.matchesSearch(search, scope)
            }
            matchesFavorite && matchesQuery
        }

        SuJianUiState(
            allEntries = stored.entries,
            drafts = stored.drafts,
            trash = stored.trash,
            entries = filtered,
            query = search,
            searchScope = scope,
            favoritesOnly = onlyFavorites,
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

    private val runtimePrefsState = combine(
        backupPath,
        backupReminder,
        profile,
        backupStatus,
        importStatus
    ) { path, reminder, profileState, backup, imported ->
        RuntimePrefsState(
            backupPath = path,
            backupReminder = reminder,
            profile = profileState,
            backupStatus = backup,
            importStatus = imported
        )
    }

    val uiState: StateFlow<SuJianUiState> = combine(
        contentWithPrompt,
        runtimePrefsState
    ) { state, runtime ->
        state.copy(
            backupPath = runtime.backupPath,
            backupReminder = runtime.backupReminder,
            profile = runtime.profile,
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
        if (!current.canSave) {
            editor.value = null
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

fun splitTags(raw: String): List<String> {
    return raw.split(",", "，", " ", "、")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
}
