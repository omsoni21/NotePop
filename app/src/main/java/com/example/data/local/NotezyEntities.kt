package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val iconKey: String,
    val bgColorHex: Long,
    val iconColorHex: Long,
    val sortOrder: Int = 0
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val content: String,
    val categoryId: Long,
    val isFavorite: Boolean = false,
    val checklistJson: String = "[]",
    val imagePathsJson: String = "[]",
    val sketchPath: String? = null,
    val textStyleJson: String = "{}",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val isCompleted: Boolean = false,
    val categoryId: Long? = null,
    val dueDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
