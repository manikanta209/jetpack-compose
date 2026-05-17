package com.example.composetutorial.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// ============================================================
// ThemePreferences.kt — DataStore for persistent preferences
// ============================================================
// DataStore is Google's modern replacement for SharedPreferences.
// Advantages over SharedPreferences:
//   ✅ Coroutine/Flow based — async and non-blocking
//   ✅ Type-safe keys (booleanPreferencesKey, stringPreferencesKey, etc.)
//   ✅ Handles data consistency and errors safely
//   ✅ Kotlin-first (no Java legacy baggage)
//
// KEY CONCEPTS:
//   preferencesDataStore(name): creates a DataStore<Preferences> that
//     is tied to the Context. The 'name' is the filename used on disk.
//   booleanPreferencesKey: a typed key for storing a Boolean value.
//   context.dataStore.data: a Flow<Preferences> that emits the current
//     preferences every time they change.
//   context.dataStore.edit { }: a suspend transaction to safely write values.
// ============================================================

// Extension property on Context:
// This creates a SINGLE DataStore instance per app (singleton via delegate).
// The 'by preferencesDataStore(name = "settings")' delegate ensures
// only one instance is created no matter how many times this is accessed.
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class ThemePreferences(private val context: Context) {

    companion object {
        // booleanPreferencesKey: a typed key for a Boolean preference.
        // "dark_theme" is the key name stored in the preferences file.
        // Other key types: stringPreferencesKey, intPreferencesKey, floatPreferencesKey
        val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
    }

    // context.dataStore.data: a Flow<Preferences> that emits every time
    // the DataStore file changes. We use .map { } to extract just the
    // boolean we care about. Default is false (light theme) if not set yet.
    // The UI collects this Flow and recomposes whenever the value changes.
    val isDarkTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[DARK_THEME_KEY] ?: false // default to light theme
    }

    // suspend fun: must be called from a coroutine (e.g., scope.launch { })
    // context.dataStore.edit { }: atomically reads and writes preferences.
    // The lambda receives a MutablePreferences to safely modify values.
    suspend fun setDarkTheme(isDark: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[DARK_THEME_KEY] = isDark
        }
    }
}
