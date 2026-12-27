package com.syd.qcpocket.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "qcpocket_syd_prefs")

enum class ThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Terang"),
    DARK("Gelap")
}

enum class RfiStatus(val label: String) {
    BELUM("Belum"),
    DIAJUKAN("Diajukan"),
    CLEAR("Clear")
}

data class UserPrefs(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val bookmarkedParamIds: Set<String> = emptySet(),
    val rfiStatuses: Map<String, RfiStatus> = emptyMap()
)

class UserPrefsStore(private val context: Context) {

    private val keyTheme = stringPreferencesKey("theme_mode")
    private val keyBookmarks = stringSetPreferencesKey("bookmarked_param_ids")
    private val keyRfiStatuses = stringPreferencesKey("rfi_statuses_packed")

    val prefsFlow: Flow<UserPrefs> = context.dataStore.data.map { prefs ->
        val theme = prefs[keyTheme]?.let {
            runCatching { ThemeMode.valueOf(it) }.getOrDefault(ThemeMode.SYSTEM)
        } ?: ThemeMode.SYSTEM

        val bookmarks = prefs[keyBookmarks] ?: emptySet()

        val rfiMap = buildMap {
            val packed = prefs[keyRfiStatuses].orEmpty()
            if (packed.isNotBlank()) {
                packed.split(";").forEach { entry ->
                    val parts = entry.split("=")
                    if (parts.size == 2) {
                        val st = runCatching { RfiStatus.valueOf(parts[1]) }.getOrNull()
                        if (st != null) put(parts[0], st)
                    }
                }
            }
        }

        UserPrefs(
            themeMode = theme,
            bookmarkedParamIds = bookmarks,
            rfiStatuses = rfiMap
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[keyTheme] = mode.name }
    }

    suspend fun toggleBookmark(paramId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[keyBookmarks]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(paramId)) {
                current.remove(paramId)
            }
            prefs[keyBookmarks] = current
        }
    }

    suspend fun setRfiStatus(rfiId: String, status: RfiStatus) {
        context.dataStore.edit { prefs ->
            val map = mutableMapOf<String, RfiStatus>()
            val packed = prefs[keyRfiStatuses].orEmpty()
            if (packed.isNotBlank()) {
                packed.split(";").forEach { entry ->
                    val parts = entry.split("=")
                    if (parts.size == 2) {
                        runCatching { RfiStatus.valueOf(parts[1]) }.getOrNull()?.let { map[parts[0]] = it }
                    }
                }
            }
            if (status == RfiStatus.BELUM) {
                map.remove(rfiId)
            } else {
                map[rfiId] = status
            }
            prefs[keyRfiStatuses] = map.entries.joinToString(";") { "${it.key}=${it.value.name}" }
        }
    }

    suspend fun resetAllRfiStatuses() {
        context.dataStore.edit { it.remove(keyRfiStatuses) }
    }
}
