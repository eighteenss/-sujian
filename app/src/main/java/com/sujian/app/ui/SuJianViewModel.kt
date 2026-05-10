package com.sujian.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sujian.app.data.SentenceEntry
import com.sujian.app.data.SentenceRepository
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
    Note("备注")
}

data class TagItem(
    val name: String,
    val category: String
)

data class SourceItem(
    val name: String,
    val category: String
)

data class EditorState(
    val editing: SentenceEntry? = null,
    val body: String = "",
    val selectedTags: List<TagItem> = emptyList(),
    val source: SourceItem? = null,
    val note: String = "",
    val isFavorite: Boolean = false
) {
    val canSave: Boolean get() = body.isNotBlank()
    val characterCount: Int get() = body.length
}

data class SuJianUiState(
    val allEntries: List<SentenceEntry> = emptyList(),
    val entries: List<SentenceEntry> = emptyList(),
    val query: String = "",
    val searchScope: SearchScope = SearchScope.All,
    val favoritesOnly: Boolean = false,
    val editor: EditorState? = null,
    val tagOptions: List<TagItem> = defaultTagOptions,
    val sourceOptions: List<SourceItem> = defaultSourceOptions,
    val backupPath: String = "",
    val backupStatus: BackupStatus? = null
)

sealed interface BackupStatus {
    data object Running : BackupStatus
    data class Success(val path: String) : BackupStatus
    data class Error(val message: String) : BackupStatus
}

class SuJianViewModel(private val repository: SentenceRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val searchScope = MutableStateFlow(SearchScope.All)
    private val favoritesOnly = MutableStateFlow(false)
    private val editor = MutableStateFlow<EditorState?>(null)
    private val backupPath = MutableStateFlow(repository.getBackupPath())
    private val backupStatus = MutableStateFlow<BackupStatus?>(null)

    private val contentState = combine(
        repository.entries,
        query,
        searchScope,
        favoritesOnly,
        editor
    ) { entries, search, scope, onlyFavorites, editorState ->
        val filtered = entries.filter { entry ->
            val matchesFavorite = !onlyFavorites || entry.isFavorite
            val matchesQuery = search.isBlank() || entry.matchesSearch(search, scope)
            matchesFavorite && matchesQuery
        }

        SuJianUiState(
            allEntries = entries,
            entries = filtered,
            query = search,
            searchScope = scope,
            favoritesOnly = onlyFavorites,
            editor = editorState,
            tagOptions = entries.extractTagOptions(),
            sourceOptions = entries.extractSourceOptions()
        )
    }

    val uiState: StateFlow<SuJianUiState> = combine(
        contentState,
        backupPath,
        backupStatus
    ) { state, path, status ->
        state.copy(backupPath = path, backupStatus = status)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SuJianUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun setSearchScope(value: SearchScope) {
        searchScope.value = value
    }

    fun toggleFavoritesOnly() {
        favoritesOnly.update { !it }
    }

    fun startCreate() {
        editor.value = EditorState()
    }

    fun startEdit(entry: SentenceEntry) {
        editor.value = EditorState(
            editing = entry,
            body = entry.body,
            selectedTags = parseTags(entry.tags, entry.tagCategories),
            source = entry.source.takeIf { it.isNotBlank() }?.let {
                SourceItem(name = it, category = entry.sourceCategory.ifBlank { "摘抄" })
            },
            note = entry.note,
            isFavorite = entry.isFavorite
        )
    }

    fun dismissEditor() {
        editor.value = null
    }

    fun updateEditor(transform: (EditorState) -> EditorState) {
        editor.update { current -> current?.let(transform) }
    }

    fun saveEditor() {
        val current = editor.value ?: return
        if (!current.canSave) return

        viewModelScope.launch {
            repository.save(
                current = current.editing,
                body = current.body,
                tags = current.selectedTags.joinToString(",") { it.name },
                tagCategories = current.selectedTags.joinToString("|") { "${it.name}=${it.category}" },
                source = current.source?.name.orEmpty(),
                sourceCategory = current.source?.category.orEmpty(),
                note = current.note,
                isFavorite = current.isFavorite
            )
            editor.value = null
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

    fun setBackupPath(value: String) {
        repository.setBackupPath(value)
        backupPath.value = repository.getBackupPath()
    }

    fun createBackup(entries: List<SentenceEntry>) {
        if (backupStatus.value == BackupStatus.Running) return
        backupStatus.value = BackupStatus.Running
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                repository.createBackup(entries, backupPath.value)
            }
            backupStatus.value = result.fold(
                onSuccess = { BackupStatus.Success(it.absolutePath) },
                onFailure = { BackupStatus.Error(it.message ?: "备份失败") }
            )
        }
    }

    fun clearBackupStatus() {
        backupStatus.value = null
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
    }
}

fun splitTags(raw: String): List<String> {
    return raw.split(",", "，", " ", "、")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
}
