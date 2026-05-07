package com.sujian.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sujian.app.data.SentenceEntry
import com.sujian.app.data.SentenceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditorState(
    val editing: SentenceEntry? = null,
    val body: String = "",
    val tags: String = "",
    val source: String = "",
    val note: String = "",
    val isFavorite: Boolean = false
) {
    val canSave: Boolean get() = body.isNotBlank()
}

data class SuJianUiState(
    val entries: List<SentenceEntry> = emptyList(),
    val query: String = "",
    val favoritesOnly: Boolean = false,
    val editor: EditorState? = null
)

class SuJianViewModel(private val repository: SentenceRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val favoritesOnly = MutableStateFlow(false)
    private val editor = MutableStateFlow<EditorState?>(null)

    val uiState: StateFlow<SuJianUiState> = combine(
        repository.entries,
        query,
        favoritesOnly,
        editor
    ) { entries, search, onlyFavorites, editorState ->
        val filtered = entries.filter { entry ->
            val matchesFavorite = !onlyFavorites || entry.isFavorite
            val matchesQuery = search.isBlank() ||
                entry.body.contains(search, ignoreCase = true) ||
                entry.tags.contains(search, ignoreCase = true) ||
                entry.source.contains(search, ignoreCase = true) ||
                entry.note.contains(search, ignoreCase = true)
            matchesFavorite && matchesQuery
        }
        SuJianUiState(
            entries = filtered,
            query = search,
            favoritesOnly = onlyFavorites,
            editor = editorState
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SuJianUiState())

    fun setQuery(value: String) {
        query.value = value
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
            tags = entry.tags,
            source = entry.source,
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
                tags = current.tags,
                source = current.source,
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
}

class SuJianViewModelFactory(
    private val repository: SentenceRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SuJianViewModel(repository) as T
    }
}
