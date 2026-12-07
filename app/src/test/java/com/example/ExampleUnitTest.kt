package com.example

import com.example.data.model.ChecklistItem
import com.example.data.model.NoteBodySize
import com.example.data.model.NoteFormatting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `checklist item defaults to unchecked`() {
        val item = ChecklistItem(text = "Review notes")
        assertEquals("Review notes", item.text)
        assertFalse(item.isChecked)
        assertTrue(item.id.isNotBlank())
    }

    @Test
    fun `note formatting defaults to medium regular text`() {
        val formatting = NoteFormatting()
        assertFalse(formatting.isBold)
        assertFalse(formatting.isItalic)
        assertEquals(NoteBodySize.MEDIUM, formatting.bodySize)
    }
}
