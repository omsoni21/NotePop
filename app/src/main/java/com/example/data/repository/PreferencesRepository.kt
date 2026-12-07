package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.NotezyPalette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.notezyPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "notezy_settings")

data class UserPreferences(
    val darkMode: Boolean = false,
    val textScale: Float = 1.0f,
    val defaultCategoryId: Long = 1L,
    val palette: NotezyPalette = NotezyPalette.LAVENDER
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val TEXT_SCALE = floatPreferencesKey("text_scale")
        val DEFAULT_CATEGORY_ID = longPreferencesKey("default_category_id")
        val PALETTE = stringPreferencesKey("color_palette")
        val CLEANED_DUMMY_DATA = booleanPreferencesKey("cleaned_dummy_data_v1")
    }

    val preferences: Flow<UserPreferences> = context.notezyPrefsDataStore.data.map { prefs ->
        val paletteName = prefs[Keys.PALETTE] ?: NotezyPalette.LAVENDER.name
        val palette = NotezyPalette.entries.firstOrNull { it.name == paletteName } ?: NotezyPalette.LAVENDER
        UserPreferences(
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            textScale = prefs[Keys.TEXT_SCALE] ?: 1.0f,
            defaultCategoryId = prefs[Keys.DEFAULT_CATEGORY_ID] ?: 1L,
            palette = palette
        )
    }

    suspend fun needsDummyCleanup(): Boolean {
        var needs = true
        context.notezyPrefsDataStore.edit { prefs ->
            needs = !(prefs[Keys.CLEANED_DUMMY_DATA] ?: false)
        }
        return needs
    }

    suspend fun markDummyDataCleaned() {
        context.notezyPrefsDataStore.edit { it[Keys.CLEANED_DUMMY_DATA] = true }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.notezyPrefsDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setTextScale(scale: Float) {
        context.notezyPrefsDataStore.edit { it[Keys.TEXT_SCALE] = scale }
    }

    suspend fun setDefaultCategoryId(categoryId: Long) {
        context.notezyPrefsDataStore.edit { it[Keys.DEFAULT_CATEGORY_ID] = categoryId }
    }

    suspend fun setPalette(palette: NotezyPalette) {
        context.notezyPrefsDataStore.edit { it[Keys.PALETTE] = palette.name }
    }
}
