package com.dongian.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dongian.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "dongian_prefs")

data class PinnedWidgetQuote(
    val title: String,
    val line: String
)

class UserPreferencesStore(private val context: Context) {
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val anchorBoldKey = booleanPreferencesKey("anchor_bold_enabled")
    private val pinnedTitleKey = stringPreferencesKey("pinned_widget_title")
    private val pinnedLineKey = stringPreferencesKey("pinned_widget_line")

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[themeModeKey] ?: ThemeMode.SYSTEM.name
        runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    val anchorBoldEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[anchorBoldKey] ?: true
    }

    val pinnedWidgetQuote: Flow<PinnedWidgetQuote?> = context.dataStore.data.map { prefs ->
        val title = prefs[pinnedTitleKey]
        val line = prefs[pinnedLineKey]
        if (!title.isNullOrBlank() && !line.isNullOrBlank()) {
            PinnedWidgetQuote(title = title, line = line)
        } else {
            null
        }
    }

    suspend fun getPinnedWidgetQuoteOnce(): PinnedWidgetQuote? = pinnedWidgetQuote.first()

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[themeModeKey] = mode.name
        }
    }

    suspend fun setAnchorBoldEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[anchorBoldKey] = enabled
        }
    }

    suspend fun pinToWidget(title: String, line: String) {
        context.dataStore.edit { prefs ->
            prefs[pinnedTitleKey] = title.trim()
            prefs[pinnedLineKey] = line.trim()
        }
    }

    suspend fun clearWidgetPin() {
        context.dataStore.edit { prefs ->
            prefs.remove(pinnedTitleKey)
            prefs.remove(pinnedLineKey)
        }
    }
}
