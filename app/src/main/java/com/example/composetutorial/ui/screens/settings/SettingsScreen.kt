package com.example.composetutorial.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.composetutorial.data.preferences.ThemePreferences
import com.example.composetutorial.data.preferences.dataStore
import kotlinx.coroutines.launch

// ============================================================
// SettingsScreen.kt — DataStore + rememberCoroutineScope Demo
// ============================================================
// Key concepts demonstrated here:
//
// DataStore (Preferences DataStore):
//   - Modern replacement for SharedPreferences
//   - Stores key-value pairs asynchronously using Kotlin Flow
//   - NEVER blocks the main thread (unlike SharedPreferences.commit())
//   - Data persists across app restarts
//   - Two variants: PreferencesDataStore (key-value) and ProtoDataStore (typed proto schema)
//   - Declared as an extension property on Context (see ThemePreferences.kt)
//
// rememberCoroutineScope():
//   - Returns a CoroutineScope bound to the COMPOSABLE's lifecycle
//   - Cancelled when the composable leaves the composition
//   - USE THIS when you need to launch a coroutine in response to a user event (click, etc.)
//   - CONTRAST with LaunchedEffect: LaunchedEffect auto-runs when key changes;
//     rememberCoroutineScope gives you manual control via scope.launch { }
//
// collectAsStateWithLifecycle(initialValue):
//   - Collects from a Flow and converts it to Compose State<T>
//   - Lifecycle-aware: stops collecting when the screen is in the background
//   - 'initialValue' is used before the first emission arrives from DataStore
// ============================================================

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    // LocalContext: CompositionLocal that provides the current Android Context.
    // You access it with LocalContext.current — no need to pass Context as a param.
    val context = LocalContext.current

    // Create ThemePreferences instance. 'remember' ensures it's created only once,
    // not on every recomposition. It wraps the DataStore for clean API access.
    val themePreferences = remember { ThemePreferences(context) }

    // collectAsStateWithLifecycle: converts the Flow<Boolean> from DataStore into
    // a Compose State<Boolean>. 'isDarkTheme' will auto-recompose the UI when it changes.
    val isDarkTheme by themePreferences.isDarkTheme.collectAsStateWithLifecycle(initialValue = false)

    // rememberCoroutineScope: get a CoroutineScope tied to this composable.
    // We use this to call the suspend function setDarkTheme() when the Switch is toggled.
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        // Theme Toggle card — a reusable SettingItem with a Switch control
        SettingItem(
            title = "Dark Theme",
            subtitle = "Switch between light and dark mode",
            control = {
                Switch(
                    checked = isDarkTheme,   // current state from DataStore Flow
                    onCheckedChange = { isDark ->
                        // Switch was toggled → launch a coroutine to persist the new value.
                        // scope.launch { } runs the suspend function off the main thread
                        // (DataStore handles its own dispatcher internally).
                        scope.launch {
                            themePreferences.setDarkTheme(isDark)
                        }
                    }
                )
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Info card explaining DataStore concepts visually in the UI itself
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("💾 DataStore", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    // This text is surfaced in the UI as a learning note for the developer
                    "DataStore is the modern replacement for SharedPreferences. " +
                        "It uses Kotlin Flow + Coroutines for safe, async data persistence. " +
                        "Your theme preference is saved here and survives app restarts.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Info card explaining rememberCoroutineScope
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("🔁 rememberCoroutineScope", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "rememberCoroutineScope() gives you a CoroutineScope tied to the composable lifecycle. " +
                        "Unlike LaunchedEffect (auto-runs), this scope lets you launch coroutines manually on user events like button clicks.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// SettingItem: a reusable composable using the "slot API" pattern.
// 'control: @Composable () -> Unit' is a composable lambda — the caller
// decides what control to render (Switch, Checkbox, Button, etc.).
// This makes SettingItem flexible without needing to know about specific controls.
@Composable
fun SettingItem(
    title: String,
    subtitle: String,
    control: @Composable () -> Unit, // slot for the right-side control
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            control()
        }
    }
}
