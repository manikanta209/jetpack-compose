package com.example.composetutorial.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.composetutorial.ui.screens.animations.AnimationsScreen
import com.example.composetutorial.ui.screens.cards.CardDetailScreen
import com.example.composetutorial.ui.screens.home.HomeScreen
import com.example.composetutorial.ui.screens.posts.PostsScreen
import com.example.composetutorial.ui.screens.settings.SettingsScreen
import com.example.composetutorial.ui.screens.user.AddUserScreen
import com.example.composetutorial.ui.screens.user.ProfileScreen
import com.example.composetutorial.ui.screens.user.SearchScreen
import com.example.composetutorial.ui.screens.user.UserListScreen

// ============================================================
// MainScreen.kt — Navigation host + Bottom Navigation Bar
// ============================================================
// This is the ROOT composable of the app. It owns:
//   1. NavController — controls screen navigation
//   2. NavHost     — maps route strings to composable screens
//   3. Scaffold    — provides the bottom navigation bar slot
//
// NAVIGATION CONCEPT:
//   In Compose Navigation, screens are identified by "route" strings
//   (e.g., "home", "userList") instead of Fragment/Activity classes.
//   NavController.navigate("route") pushes a screen onto the back stack.
// ============================================================
@Composable
fun MainScreen() {
    // rememberNavController(): creates and remembers a NavController.
    // NavController manages the back stack and current destination.
    // 'remember' keeps it alive across recompositions.
    val navController = rememberNavController()

    // currentBackStackEntryAsState(): observes the current back stack entry
    // as a Compose State. When the user navigates, this updates and triggers
    // recomposition so the bottom bar knows which tab is selected.
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Only show the bottom bar on top-level screens, not on sub-screens
    // like AddUser or UserList (they are pushed on top of "home").
    val bottomNavRoutes = setOf("home", "search", "profile", "settings")

    // Scaffold: Material3 layout structure with slots for:
    //   topBar, bottomBar, floatingActionButton, snackbarHost, content
    // innerPadding: padding provided by Scaffold to avoid content being
    // hidden behind top/bottom bars. Always pass it to your content.
    Scaffold(
        bottomBar = {
            // Only render NavigationBar when on a main tab screen
            if (currentRoute in bottomNavRoutes) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        selected = currentRoute == "home",
                        onClick = {
                            navController.navigate("home") {
                                // popUpTo: clears back stack up to start destination
                                // so pressing back from any tab goes to Home, not the previous tab.
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                // launchSingleTop: don't create duplicate instances of Home
                                launchSingleTop = true
                                // restoreState: restore saved state when re-selecting a tab
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                        label = { Text("Search") },
                        selected = currentRoute == "search",
                        onClick = {
                            navController.navigate("search") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile") },
                        selected = currentRoute == "profile",
                        onClick = {
                            navController.navigate("profile") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") },
                        selected = currentRoute == "settings",
                        onClick = {
                            navController.navigate("settings") {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        // NavHost: the container that shows the correct screen based on current route.
        // startDestination: the first screen shown when the app opens.
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding) // respect Scaffold's insets
        ) {
            // Each composable() block maps a route string to a screen composable.
            // Simple routes (no arguments):
            composable("home") { HomeScreen(navController = navController) }
            composable("search") { SearchScreen() }
            composable("profile") { ProfileScreen() }
            composable("settings") { SettingsScreen() }
            composable("addUser") { AddUserScreen(navController = navController) }
            composable("userList") { UserListScreen(navController = navController) }
            composable("animations") { AnimationsScreen() }
            composable("posts") { PostsScreen() }

            // Route with arguments: {cardId} is a path parameter.
            // navArgument() declares its type so Navigation can parse it safely.
            // Access it via backStackEntry.arguments?.getInt("cardId")
            composable(
                route = "cardDetail/{cardId}",
                arguments = listOf(navArgument("cardId") { type = NavType.IntType })
            ) { backStackEntry ->
                val cardId = backStackEntry.arguments?.getInt("cardId") ?: 0
                CardDetailScreen(cardId = cardId)
            }
        }
    }
}
