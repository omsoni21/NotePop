package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CategoryEntity
import com.example.data.local.NoteEntity
import com.example.data.local.NotezyDatabase
import com.example.data.local.TodoEntity
import com.example.data.model.ChecklistItem
import com.example.data.model.NoteFormatting
import com.example.data.model.NoteJsonCodec
import com.example.data.repository.NotezyRepository
import com.example.data.repository.PreferencesRepository
import com.example.data.repository.UserPreferences
import com.example.notification.TodoNotificationScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TodoFilter { ALL, ACTIVE, DONE }

data class NotezyUiState(
    val notes: List<NoteEntity> = emptyList(),
    val filteredNotes: List<NoteEntity> = emptyList(),
    val favoriteNotes: List<NoteEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val todos: List<TodoEntity> = emptyList(),
    val filteredTodos: List<TodoEntity> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryId: Long? = null,
    val todoFilter: TodoFilter = TodoFilter.ALL,
    val preferences: UserPreferences = UserPreferences(),
    val isLoading: Boolean = true
)

class NotezyViewModel(application: Application) : AndroidViewModel(application) {

    private val database = NotezyDatabase.getInstance(application)
    private val repository = NotezyRepository(
        categoryDao = database.categoryDao(),
        noteDao = database.noteDao(),
        todoDao = database.todoDao()
    )
    private val prefsRepository = PreferencesRepository(application)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Long?>(null)
    val selectedCategoryId: StateFlow<Long?> = _selectedCategoryId.asStateFlow()

    private val _todoFilter = MutableStateFlow(TodoFilter.ALL)

    init {
        viewModelScope.launch {
            val shouldClean = prefsRepository.needsDummyCleanup()
            repository.ensureSeeded(
                cleanLegacyDummyData = shouldClean,
                onDummyDataCleaned = { prefsRepository.markDummyDataCleaned() }
            )
        }
    }

    val uiState: StateFlow<NotezyUiState> = combine(
        repository.notes,
        repository.categories,
        repository.todos,
        prefsRepository.preferences,
        combine(_searchQuery, _selectedCategoryId, _todoFilter) { q, cat, filter ->
            Triple(q, cat, filter)
        }
    ) { notes, categories, todos, prefs, filters ->
        val (query, selectedCatId, todoFilter) = filters
        val trimmedQuery = query.trim().lowercase()

        val filteredNotes = notes.filter { note ->
            val matchesCat = selectedCatId == null || note.categoryId == selectedCatId
            val matchesQuery = trimmedQuery.isEmpty() ||
                note.title.lowercase().contains(trimmedQuery) ||
                note.content.lowercase().contains(trimmedQuery)
            matchesCat && matchesQuery
        }

        val favoriteNotes = notes.filter { note ->
            note.isFavorite && (
                trimmedQuery.isEmpty() ||
                    note.title.lowercase().contains(trimmedQuery) ||
                    note.content.lowercase().contains(trimmedQuery)
                )
        }

        val filteredTodos = when (todoFilter) {
            TodoFilter.ALL -> todos
            TodoFilter.ACTIVE -> todos.filter { !it.isCompleted }
            TodoFilter.DONE -> todos.filter { it.isCompleted }
        }

        NotezyUiState(
            notes = notes,
            filteredNotes = filteredNotes,
            favoriteNotes = favoriteNotes,
            categories = categories,
            todos = todos,
            filteredTodos = filteredTodos,
            searchQuery = query,
            selectedCategoryId = selectedCatId,
            todoFilter = todoFilter,
            preferences = prefs,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotezyUiState()
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(categoryId: Long?) {
        _selectedCategoryId.value = if (_selectedCategoryId.value == categoryId) null else categoryId
    }

    fun setTodoFilter(filter: TodoFilter) {
        _todoFilter.value = filter
    }

    suspend fun getNoteById(id: Long): NoteEntity? = repository.getNoteById(id)

    fun saveNote(
        id: Long,
        title: String,
        content: String,
        categoryId: Long,
        isFavorite: Boolean,
        checklist: List<ChecklistItem>,
        imagePaths: List<String>,
        sketchPath: String?,
        formatting: NoteFormatting,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val cleanTitle = title.trim().ifEmpty { "Untitled note" }
            val entity = NoteEntity(
                id = id,
                title = cleanTitle,
                content = content.trimEnd(),
                categoryId = categoryId,
                isFavorite = isFavorite,
                checklistJson = NoteJsonCodec.encodeChecklist(checklist.filter { it.text.isNotBlank() }),
                imagePathsJson = NoteJsonCodec.encodeStringList(imagePaths),
                sketchPath = sketchPath,
                textStyleJson = NoteJsonCodec.encodeFormatting(formatting)
            )
            val savedId = repository.saveNote(entity)
            onSaved(savedId)
        }
    }

    fun toggleFavorite(noteId: Long, currentlyFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(noteId, !currentlyFavorite)
        }
    }

    fun deleteNote(noteId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
            onDeleted()
        }
    }

    fun createCategory(name: String, iconKey: String, bgColorHex: Long, iconColorHex: Long) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createCategory(name, iconKey, bgColorHex, iconColorHex)
        }
    }

    fun updateCategory(category: CategoryEntity) {
        if (category.name.isBlank()) return
        viewModelScope.launch {
            repository.updateCategory(category)
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            if (_selectedCategoryId.value == category.id) {
                _selectedCategoryId.value = null
            }
            repository.deleteCategory(category)
        }
    }

    fun addTodo(title: String, categoryId: Long? = null, dueDate: Long? = null) {
        viewModelScope.launch {
            val id = repository.addTodo(title, categoryId, dueDate)
            if (id > 0L && dueDate != null && dueDate > System.currentTimeMillis()) {
                TodoNotificationScheduler.scheduleNotification(
                    context = getApplication(),
                    todoId = id,
                    title = title.trim(),
                    dueDateMillis = dueDate
                )
            }
        }
    }

    fun updateTodo(todo: TodoEntity) {
        viewModelScope.launch {
            repository.updateTodo(todo)
            if (todo.isCompleted || todo.dueDate == null || todo.dueDate <= System.currentTimeMillis()) {
                TodoNotificationScheduler.cancelNotification(getApplication(), todo.id)
            } else {
                TodoNotificationScheduler.scheduleNotification(
                    context = getApplication(),
                    todoId = todo.id,
                    title = todo.title,
                    dueDateMillis = todo.dueDate
                )
            }
        }
    }

    fun toggleTodo(todo: TodoEntity) {
        viewModelScope.launch {
            val updated = todo.copy(isCompleted = !todo.isCompleted)
            repository.toggleTodo(todo)
            if (updated.isCompleted || updated.dueDate == null || updated.dueDate <= System.currentTimeMillis()) {
                TodoNotificationScheduler.cancelNotification(getApplication(), updated.id)
            } else {
                TodoNotificationScheduler.scheduleNotification(
                    context = getApplication(),
                    todoId = updated.id,
                    title = updated.title,
                    dueDateMillis = updated.dueDate
                )
            }
        }
    }

    fun deleteTodo(todoId: Long) {
        viewModelScope.launch {
            repository.deleteTodo(todoId)
            TodoNotificationScheduler.cancelNotification(getApplication(), todoId)
        }
    }

    fun clearCompletedTodos() {
        viewModelScope.launch {
            repository.clearCompletedTodos()
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepository.setDarkMode(enabled)
        }
    }

    fun setTextScale(scale: Float) {
        viewModelScope.launch {
            prefsRepository.setTextScale(scale)
        }
    }

    fun setDefaultCategoryId(categoryId: Long) {
        viewModelScope.launch {
            prefsRepository.setDefaultCategoryId(categoryId)
        }
    }

    fun setPalette(palette: com.example.ui.theme.NotezyPalette) {
        viewModelScope.launch {
            prefsRepository.setPalette(palette)
        }
    }

    fun buildPlainTextExport(): String {
        val state = uiState.value
        val categoryMap = state.categories.associateBy { it.id }
        val sb = StringBuilder()
        sb.appendLine("=== NOTEPOP BACKUP ===")
        sb.appendLine()
        state.notes.forEach { note ->
            val catName = categoryMap[note.categoryId]?.name ?: "Personal"
            sb.appendLine("## ${note.title} [$catName]${if (note.isFavorite) " ★" else ""}")
            if (note.content.isNotBlank()) {
                sb.appendLine(note.content)
            }
            val checklist = NoteJsonCodec.decodeChecklist(note.checklistJson)
            checklist.forEach { item ->
                sb.appendLine("  [${if (item.isChecked) "x" else " "}] ${item.text}")
            }
            sb.appendLine()
        }
        if (state.todos.isNotEmpty()) {
            sb.appendLine("=== TO-DOS ===")
            state.todos.forEach { todo ->
                sb.appendLine("- [${if (todo.isCompleted) "x" else " "}] ${todo.title}")
            }
        }
        return sb.toString()
    }
}
