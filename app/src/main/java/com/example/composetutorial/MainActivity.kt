package com.example.composetutorial

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.composetutorial.data.preferences.ThemePreferences
import com.example.composetutorial.ui.navigation.MainScreen
import com.example.composetutorial.ui.theme.ComposeTutorialTheme

// ============================================================
// MainActivity.kt — Entry point of the entire app
// ============================================================
// In Jetpack Compose, you only need ONE Activity.
// Instead of XML layouts, you call setContent { } and put
// your @Composable functions directly inside it.
// ============================================================
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // enableEdgeToEdge(): makes the app draw behind system bars
        // (status bar + navigation bar), giving a full-screen modern look.
        // You handle insets via Scaffold's padding so content isn't hidden.
        enableEdgeToEdge()

        // Create a ThemePreferences instance using applicationContext.
        // We use applicationContext (not 'this') to avoid memory leaks —
        // the Application lives as long as the app, but Activity can be destroyed.
        val themePreferences = ThemePreferences(applicationContext)

        // setContent { } is the Compose equivalent of setContentView(R.layout.xxx).
        // Everything inside is a @Composable lambda — the UI tree starts here.
        setContent {
            // collectAsState(initial): converts a Flow into Compose State.
            // Every time DataStore emits a new value (user toggles theme),
            // isDarkTheme updates and Compose automatically recomposes
            // ComposeTutorialTheme with the new value.
            // 'initial = false' is used while the first DataStore value is loading.
            val isDarkTheme by themePreferences.isDarkTheme.collectAsState(initial = false)

            // ComposeTutorialTheme: wraps the entire app in Material3 theming.
            // Passing darkTheme here means the whole app switches theme instantly
            // whenever the DataStore preference changes — no restart needed!
            ComposeTutorialTheme(darkTheme = isDarkTheme) {
                // MainScreen is the root composable that owns navigation.
                MainScreen()
            }
        }
    }
}
