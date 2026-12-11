package com.example.data.repository

import com.example.data.local.CategoryDao
import com.example.data.local.CategoryEntity
import com.example.data.local.NoteDao
import com.example.data.local.NoteEntity
import com.example.data.local.TodoDao
import com.example.data.local.TodoEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class NotezyRepository(
    private val categoryDao: CategoryDao,
    private val noteDao: NoteDao,
    private val todoDao: TodoDao
) {
    private val seedMutex = Mutex()
    private var seededChecked = false

    val categories: Flow<List<CategoryEntity>> = categoryDao.observeAll()
    val notes: Flow<List<NoteEntity>> = noteDao.observeAll()
    val favoriteNotes: Flow<List<NoteEntity>> = noteDao.observeFavorites()
    val todos: Flow<List<TodoEntity>> = todoDao.observeAll()

    suspend fun ensureSeeded(cleanLegacyDummyData: Boolean = false, onDummyDataCleaned: suspend () -> Unit = {}) {
        if (seededChecked) return
        seedMutex.withLock {
            if (seededChecked) return
            if (categoryDao.count() == 0) {
                val defaultCategories = listOf(
                    CategoryEntity(
                        id = 1L,
                        name = "Personal",
                        iconKey = "person",
                        bgColorHex = 0xFFEDE4FD,
                        iconColorHex = 0xFF6B35B8,
                        sortOrder = 0
                    ),
                    CategoryEntity(
                        id = 2L,
                        name = "Work",
                        iconKey = "work",
                        bgColorHex = 0xFFD9F3E7,
                        iconColorHex = 0xFF1C7A50,
                        sortOrder = 1
                    ),
                    CategoryEntity(
                        id = 3L,
                        name = "Study",
                        iconKey = "study",
                        bgColorHex = 0xFFFFECC6,
                        iconColorHex = 0xFFA36300,
                        sortOrder = 2
                    ),
                    CategoryEntity(
                        id = 4L,
                        name = "Ideas",
                        iconKey = "ideas",
                        bgColorHex = 0xFFDCEEFF,
                        iconColorHex = 0xFF2262B5,
                        sortOrder = 3
                    ),
                    CategoryEntity(
                        id = 5L,
                        name = "Health",
                        iconKey = "health",
                        bgColorHex = 0xFFFFDFE4,
                        iconColorHex = 0xFFB83046,
                        sortOrder = 4
                    )
                )
                categoryDao.insertAll(defaultCategories)
            }

            if (cleanLegacyDummyData) {
                noteDao.deleteByTitles(
                    listOf(
                        "Team meeting",
                        "Weekly grocery & home list",
                        "Reading & study highlights",
                        "Creative project ideas",
                        "Wellness & stretch routine"
                    )
                )
                todoDao.deleteByTitles(
                    listOf(
                        "Prepare presentation outline",
                        "Book dentist checkup",
                        "Organize study folder"
                    )
                )
                onDummyDataCleaned()
            }

            seededChecked = true
        }
    }

    suspend fun getNoteById(id: Long): NoteEntity? = noteDao.getById(id)

    suspend fun saveNote(note: NoteEntity): Long {
        val now = System.currentTimeMillis()
        return if (note.id == 0L) {
            noteDao.insert(note.copy(createdAt = now, updatedAt = now))
        } else {
            noteDao.update(note.copy(updatedAt = now))
            note.id
        }
    }

    suspend fun toggleFavorite(noteId: Long, isFavorite: Boolean) {
        noteDao.setFavorite(noteId, isFavorite)
    }

    suspend fun deleteNote(noteId: Long) {
        noteDao.deleteById(noteId)
    }

    suspend fun createCategory(name: String, iconKey: String, bgColorHex: Long, iconColorHex: Long): Long {
        val currentCount = categoryDao.count()
        return categoryDao.insert(
            CategoryEntity(
                name = name.trim(),
                iconKey = iconKey,
                bgColorHex = bgColorHex,
                iconColorHex = iconColorHex,
                sortOrder = currentCount
            )
        )
    }

    suspend fun updateCategory(category: CategoryEntity) {
        categoryDao.update(category)
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        if (category.id == 1L) return
        noteDao.reassignCategory(deletedCategoryId = category.id, fallbackCategoryId = 1L)
        categoryDao.delete(category)
    }

    suspend fun addTodo(title: String, categoryId: Long? = null, dueDate: Long? = null): Long {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return 0L
        return todoDao.insert(TodoEntity(title = trimmed, categoryId = categoryId, dueDate = dueDate))
    }

    suspend fun updateTodo(todo: TodoEntity) {
        todoDao.update(todo)
    }

    suspend fun toggleTodo(todo: TodoEntity) {
        todoDao.update(todo.copy(isCompleted = !todo.isCompleted))
    }

    suspend fun deleteTodo(todoId: Long) {
        todoDao.deleteById(todoId)
    }

    suspend fun clearCompletedTodos() {
        todoDao.clearCompleted()
    }
}
