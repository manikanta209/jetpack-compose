package com.example.composetutorial.ui.screens.user

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composetutorial.data.model.User
import com.example.composetutorial.ui.viewmodel.UserViewModel
import com.example.composetutorial.ui.viewmodel.UserViewModelFactory

// ============================================================
// SearchScreen.kt — Demonstrates key Compose state APIs
// ============================================================
// KEY CONCEPTS SHOWN HERE:
//   • rememberSaveable  — state that survives rotation
//   • derivedStateOf    — computed state, avoids extra recompositions
//   • AnimatedVisibility — animate show/hide of UI sections
//   • FilterChip        — toggleable chip buttons
//   • collectAsStateWithLifecycle — lifecycle-aware Flow collection
// ============================================================
@Composable
fun SearchScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    // viewModel(): gets or creates a ViewModel scoped to this screen.
    // UserViewModelFactory is needed because our ViewModel requires Application context.
    val viewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(context.applicationContext as android.app.Application)
    )

    // -------------------------------------------------------
    // rememberSaveable vs remember:
    //
    // remember { }         — survives recompositions only.
    //                        Lost on screen rotation / process death.
    //
    // rememberSaveable { } — survives recompositions AND
    //                        configuration changes (rotation, language change).
    //                        Uses Bundle under the hood (like savedInstanceState).
    //
    // Rule of thumb: use rememberSaveable for any state the user
    // would be annoyed to lose when rotating the device.
    // -------------------------------------------------------
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    var selectedGenderFilter by rememberSaveable { mutableStateOf("All") }

    // -------------------------------------------------------
    // collectAsStateWithLifecycle():
    //   Converts a StateFlow/Flow into Compose State.
    //   LIFECYCLE-AWARE: automatically pauses collection when
    //   the composable goes to background (e.g., user switches app).
    //   This saves battery and CPU vs collectAsState() which
    //   keeps collecting even when the UI is not visible.
    // -------------------------------------------------------
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()

    // -------------------------------------------------------
    // derivedStateOf { }:
    //   Creates a State that is DERIVED (computed) from other states.
    //   The lambda only re-runs when the values it READS actually change.
    //
    //   Why not just compute filteredUsers directly inline?
    //   If this composable recomposes for any OTHER reason (e.g., a
    //   completely unrelated state changes), the filter would run
    //   again unnecessarily. derivedStateOf prevents that waste.
    //
    //   Wrap in remember { } so the derivedState object itself
    //   is not recreated on every recomposition.
    // -------------------------------------------------------
    val filteredUsers by remember {
        derivedStateOf {
            allUsers.filter { user ->
                val matchesQuery = searchQuery.isBlank() ||
                    user.fullName.contains(searchQuery, ignoreCase = true) ||
                    user.address.contains(searchQuery, ignoreCase = true)
                val matchesGender = selectedGenderFilter == "All" ||
                    user.gender.equals(selectedGenderFilter, ignoreCase = true)
                matchesQuery && matchesGender
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Search Users", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(12.dp))

        // OutlinedTextField: Material3 text input with outlined border.
        // value + onValueChange = controlled input (state drives the UI).
        // leadingIcon: icon inside the field on the left side.
        // trailingIcon: icon inside the field on the right (clear button here).
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it           // update local rememberSaveable state
                viewModel.setSearchQuery(it) // also push to ViewModel for other screens
            },
            label = { Text("Search by name or address") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                // Only show clear button when there is text
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = {
                        searchQuery = ""
                        viewModel.setSearchQuery("")
                    }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // derivedStateOf result: filteredUsers.size is always up-to-date
            Text(
                "${filteredUsers.size} result(s)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // Toggle the filter panel visibility
            TextButton(onClick = { showFilters = !showFilters }) {
                Icon(
                    imageVector = if (showFilters) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (showFilters) "Hide Filters" else "Show Filters")
            }
        }

        // -------------------------------------------------------
        // AnimatedVisibility:
        //   Shows or hides content with an animation.
        //   'visible' parameter controls show/hide.
        //   'enter' = animation when content APPEARS.
        //   'exit'  = animation when content DISAPPEARS.
        //
        //   expandVertically(): expands from top to bottom (height grows).
        //   shrinkVertically(): collapses from bottom to top (height shrinks).
        //   fadeIn() / fadeOut(): opacity 0→1 / 1→0.
        //   You can combine animations with '+'.
        // -------------------------------------------------------
        AnimatedVisibility(
            visible = showFilters,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "Filter by Gender",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // FilterChip: a toggleable chip.
                        // 'selected' drives visual state (filled vs outlined).
                        // Clicking a chip updates selectedGenderFilter, which
                        // triggers derivedStateOf to recompute filteredUsers.
                        listOf("All", "MALE", "FEMALE", "OTHER").forEach { gender ->
                            FilterChip(
                                selected = selectedGenderFilter == gender,
                                onClick = { selectedGenderFilter = gender },
                                label = { Text(gender) }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when {
            allUsers.isEmpty() -> {
                // Empty state: no users have been added yet
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No users yet. Add some from Home!", style = MaterialTheme.typography.bodyLarge)
                }
            }
            filteredUsers.isEmpty() -> {
                // Search returned no matches
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No results match your search.", style = MaterialTheme.typography.bodyLarge)
                }
            }
            else -> {
                // LazyColumn: efficient scrollable list (only renders visible items).
                // key = { it.id }: stable key helps Compose track items during
                // add/remove/reorder operations without full list recomposition.
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredUsers, key = { it.id }) { user ->
                        SearchUserCard(user = user)
                    }
                }
            }
        }
    }
}

// A simple read-only card showing user info in search results.
// Extracted as a separate composable for reusability and readability —
// this is the "composition over inheritance" principle in Compose.
@Composable
fun SearchUserCard(user: User, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                user.fullName, // computed property on User data class
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "${user.gender} · Born: ${user.dateOfBirth}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                user.address,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
