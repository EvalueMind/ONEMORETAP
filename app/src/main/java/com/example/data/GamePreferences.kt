package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "one_more_tap_prefs")

class GamePreferencesRepository(private val context: Context) {
    companion object {
        val THEME_INDEX = intPreferencesKey("theme_index")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val COLORBLIND_MODE = booleanPreferencesKey("colorblind_mode")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val CURRENT_STREAK = intPreferencesKey("current_streak")
        val COLLECTION_UNLOCKED = stringPreferencesKey("collection_unlocked")
        val DAILY_DAY_INDEX = intPreferencesKey("daily_day_index")
        val DAILY_COMPLETED_COUNT = intPreferencesKey("daily_completed_count")
        val DAILY_COMPLETED_TODAY = booleanPreferencesKey("daily_completed_today")
        val UNLOCKED_THEMES = stringPreferencesKey("unlocked_themes")
        val CUSTOM_BG_PATH = stringPreferencesKey("custom_bg_path")
        val CUSTOM_TILE_ON_PATH = stringPreferencesKey("custom_tile_on_path")
        val CUSTOM_TILE_OFF_PATH = stringPreferencesKey("custom_tile_off_path")
    }

    val themeIndex: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[THEME_INDEX] ?: 0
    }

    val soundEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[SOUND_ENABLED] ?: true
    }

    val hapticsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[HAPTICS_ENABLED] ?: true
    }

    val colorblindMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[COLORBLIND_MODE] ?: false
    }

    val bestStreak: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[BEST_STREAK] ?: 0
    }

    val currentStreak: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[CURRENT_STREAK] ?: 0
    }

    val dailyDayIndex: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[DAILY_DAY_INDEX] ?: 1
    }

    val dailyCompletedCount: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[DAILY_COMPLETED_COUNT] ?: 0
    }

    val dailyCompletedToday: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[DAILY_COMPLETED_TODAY] ?: false
    }

    val collectionUnlocked: Flow<Set<Int>> = context.dataStore.data.map { prefs ->
        val str = prefs[COLLECTION_UNLOCKED] ?: ""
        if (str.isEmpty()) emptySet() else str.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    val unlockedThemes: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        val str = prefs[UNLOCKED_THEMES] ?: ""
        if (str.isEmpty()) emptySet() else str.split(",").filter { it.isNotBlank() }.toSet()
    }

    val customBgPath: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[CUSTOM_BG_PATH]
    }

    val customTileOnPath: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[CUSTOM_TILE_ON_PATH]
    }

    val customTileOffPath: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[CUSTOM_TILE_OFF_PATH]
    }

    suspend fun setThemeIndex(index: Int) {
        context.dataStore.edit { prefs -> prefs[THEME_INDEX] = index }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[SOUND_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[HAPTICS_ENABLED] = enabled }
    }

    suspend fun setColorblindMode(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[COLORBLIND_MODE] = enabled }
    }

    suspend fun setBestStreak(streak: Int) {
        context.dataStore.edit { prefs -> prefs[BEST_STREAK] = streak }
    }

    suspend fun setCurrentStreak(streak: Int) {
        context.dataStore.edit { prefs -> prefs[CURRENT_STREAK] = streak }
    }

    suspend fun setDailyProgress(dayIndex: Int, completedCount: Int, completedToday: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[DAILY_DAY_INDEX] = dayIndex
            prefs[DAILY_COMPLETED_COUNT] = completedCount
            prefs[DAILY_COMPLETED_TODAY] = completedToday
        }
    }

    suspend fun unlockCollectionPiece(pieceId: Int) {
        context.dataStore.edit { prefs ->
            val currentStr = prefs[COLLECTION_UNLOCKED] ?: ""
            val set = if (currentStr.isEmpty()) mutableSetOf() else currentStr.split(",").mapNotNull { it.toIntOrNull() }.toMutableSet()
            set.add(pieceId)
            prefs[COLLECTION_UNLOCKED] = set.joinToString(",")
        }
    }

    suspend fun unlockTheme(themeId: String) {
        context.dataStore.edit { prefs ->
            val currentStr = prefs[UNLOCKED_THEMES] ?: ""
            val set = if (currentStr.isEmpty()) mutableSetOf() else currentStr.split(",").filter { it.isNotBlank() }.toMutableSet()
            set.add(themeId)
            prefs[UNLOCKED_THEMES] = set.joinToString(",")
        }
    }

    suspend fun setCustomThemePaths(bgPath: String?, tileOnPath: String?, tileOffPath: String?) {
        context.dataStore.edit { prefs ->
            if (bgPath != null) prefs[CUSTOM_BG_PATH] = bgPath else prefs.remove(CUSTOM_BG_PATH)
            if (tileOnPath != null) prefs[CUSTOM_TILE_ON_PATH] = tileOnPath else prefs.remove(CUSTOM_TILE_ON_PATH)
            if (tileOffPath != null) prefs[CUSTOM_TILE_OFF_PATH] = tileOffPath else prefs.remove(CUSTOM_TILE_OFF_PATH)
        }
    }
}
