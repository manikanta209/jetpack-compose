package com.example.composetutorial.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

// ============================================================
// HomeScreen.kt — Navigation Hub / Dashboard
// ============================================================
// This is the first screen the user sees after launch.
// Key concepts demonstrated:
//
// NavController (passed as parameter):
//   - Controls navigation throughout the app
//   - navController.navigate("route") pushes a new destination onto the back stack
//   - NavController is created in MainScreen.kt and passed down
//   - You should NOT create a NavController inside a child composable
//
// Slot API via CardItem:
//   - CardItem accepts an 'onClick: () -> Unit' lambda
//   - The caller decides what navigation happens on click
//   - This keeps CardItem reusable across different screens
//
// Layout:
//   - Column + Row + Arrangement.SpaceEvenly for a grid-like dashboard
//   - Each card navigates to a different learning feature in the app
// ============================================================

@Composable
fun HomeScreen(navController: NavController, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Compose Tutorial",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Row 1: User management screens
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // navController.navigate("addUser") pushes AddUserScreen onto the back stack
            CardItem(title = "➕ Add User", subtitle = "Room + ViewModel") {
                navController.navigate("addUser")
            }
            CardItem(title = "👥 View Users", subtitle = "Swipe to delete") {
                navController.navigate("userList")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Row 2: UI & Settings screens
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CardItem(title = "🎬 Animations", subtitle = "5 animation types") {
                navController.navigate("animations")
            }
            CardItem(title = "⚙️ Settings", subtitle = "DataStore theme") {
                navController.navigate("settings")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Row 3: Network screen (centered)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            CardItem(title = "🌐 Posts Feed", subtitle = "Retrofit + Coroutines") {
                navController.navigate("posts")
            }
        }
    }
}

// CardItem: a reusable tappable card for the dashboard grid.
//
// 'onClick: () -> Unit' is a simple lambda (NOT composable) — the caller provides
// the navigation action. This is the standard way to handle events in Compose.
//
// .clickable { onClick() } on the Modifier makes the entire Card tappable.
// Modifier order matters: clickable should come before padding/size modifiers
// to ensure the full card area is tappable.
@Composable
fun CardItem(title: String, subtitle: String = "", onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .size(150.dp)
            .clickable { onClick() }, // make the whole card respond to taps
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center
                )
                // Only show subtitle if it's not empty (conditional composable content)
                if (subtitle.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
