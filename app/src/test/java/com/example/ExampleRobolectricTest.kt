package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.NoteEntity
import com.example.data.local.NotezyDatabase
import com.example.data.model.ChecklistItem
import com.example.data.model.NoteJsonCodec
import com.example.data.repository.NotezyRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name is NotePop`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("NotePop", appName)
    }

    @Test
    fun `repository seeds starter categories and saves new note`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, NotezyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = NotezyRepository(db.categoryDao(), db.noteDao(), db.todoDao())
            repo.ensureSeeded()

            val categories = repo.categories.first()
            assertTrue(categories.any { it.name == "Personal" })
            assertTrue(categories.any { it.name == "Work" })
            assertTrue(categories.any { it.name == "Study" })
            assertTrue(categories.any { it.name == "Ideas" })
            assertTrue(categories.any { it.name == "Health" })

            val checklist = listOf(ChecklistItem(text = "Review outline", isChecked = true))
            val savedId = repo.saveNote(
                NoteEntity(
                    title = "Sprint Planning",
                    content = "Finalize deliverables",
                    categoryId = 2L,
                    isFavorite = true,
                    checklistJson = NoteJsonCodec.encodeChecklist(checklist)
                )
            )
            val loaded = repo.getNoteById(savedId)
            assertEquals("Sprint Planning", loaded?.title)
            assertTrue(loaded?.isFavorite == true)
            assertEquals(1, NoteJsonCodec.decodeChecklist(loaded?.checklistJson ?: "").size)
        } finally {
            db.close()
        }
    }
}
