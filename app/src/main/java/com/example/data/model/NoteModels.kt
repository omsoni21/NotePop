package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ChecklistItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isChecked: Boolean = false
)

enum class NoteBodySize(val label: String, val spValue: Float) {
    SMALL("Small", 14f),
    MEDIUM("Medium", 16f),
    LARGE("Large", 19f)
}

data class NoteFormatting(
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val bodySize: NoteBodySize = NoteBodySize.MEDIUM
)

object NoteJsonCodec {

    fun encodeChecklist(items: List<ChecklistItem>): String {
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("text", item.text)
            obj.put("isChecked", item.isChecked)
            array.put(obj)
        }
        return array.toString()
    }

    fun decodeChecklist(json: String): List<ChecklistItem> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        ChecklistItem(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            text = obj.optString("text", ""),
                            isChecked = obj.optBoolean("isChecked", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeStringList(items: List<String>): String {
        val array = JSONArray()
        items.forEach { array.put(it) }
        return array.toString()
    }

    fun decodeStringList(json: String): List<String> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val value = array.optString(i, "")
                    if (value.isNotBlank()) add(value)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeFormatting(formatting: NoteFormatting): String {
        return JSONObject().apply {
            put("isBold", formatting.isBold)
            put("isItalic", formatting.isItalic)
            put("bodySize", formatting.bodySize.name)
        }.toString()
    }

    fun decodeFormatting(json: String): NoteFormatting {
        if (json.isBlank()) return NoteFormatting()
        return runCatching {
            val obj = JSONObject(json)
            val sizeName = obj.optString("bodySize", NoteBodySize.MEDIUM.name)
            val size = NoteBodySize.entries.firstOrNull { it.name == sizeName } ?: NoteBodySize.MEDIUM
            NoteFormatting(
                isBold = obj.optBoolean("isBold", false),
                isItalic = obj.optBoolean("isItalic", false),
                bodySize = size
            )
        }.getOrDefault(NoteFormatting())
    }
}
