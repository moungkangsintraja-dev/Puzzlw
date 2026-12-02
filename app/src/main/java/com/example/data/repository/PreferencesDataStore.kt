package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.EditorFontChoice
import com.example.data.model.PageColorMode
import com.example.data.model.SintraverseThemeMode
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.sintraDataStore by preferencesDataStore(name = "sintraverse_prefs")

class PreferencesDataStore(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val EDITOR_FONT = stringPreferencesKey("editor_font")
        val FONT_SIZE_SP = intPreferencesKey("font_size_sp")
        val LINE_SPACING = doublePreferencesKey("line_spacing")
        val PARAGRAPH_SPACING = intPreferencesKey("paragraph_spacing")
        val PAGE_COLOR_MODE = stringPreferencesKey("page_color_mode")
        val SHOW_SIDEBAR = booleanPreferencesKey("show_sidebar")
        val PAGE_VIEW = booleanPreferencesKey("page_view")
    }

    val localPreferences: Flow<UserPreferences> = context.sintraDataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE] ?: SintraverseThemeMode.DARK_ACADEMIA.name,
            editorFont = prefs[Keys.EDITOR_FONT] ?: EditorFontChoice.LORA.displayName,
            fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 18).toLong(),
            lineSpacingMultiplier = prefs[Keys.LINE_SPACING] ?: 1.6,
            paragraphSpacingDp = (prefs[Keys.PARAGRAPH_SPACING] ?: 12).toLong(),
            pageColorMode = prefs[Keys.PAGE_COLOR_MODE] ?: PageColorMode.THEME_DEFAULT.name,
            showSidebarOnWide = prefs[Keys.SHOW_SIDEBAR] ?: true,
            pageViewEnabled = prefs[Keys.PAGE_VIEW] ?: true
        )
    }

    suspend fun saveLocal(preferences: UserPreferences) {
        context.sintraDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = preferences.themeMode
            prefs[Keys.EDITOR_FONT] = preferences.editorFont
            prefs[Keys.FONT_SIZE_SP] = preferences.fontSizeSp.toInt()
            prefs[Keys.LINE_SPACING] = preferences.lineSpacingMultiplier
            prefs[Keys.PARAGRAPH_SPACING] = preferences.paragraphSpacingDp.toInt()
            prefs[Keys.PAGE_COLOR_MODE] = preferences.pageColorMode
            prefs[Keys.SHOW_SIDEBAR] = preferences.showSidebarOnWide
            prefs[Keys.PAGE_VIEW] = preferences.pageViewEnabled
        }
    }
}
