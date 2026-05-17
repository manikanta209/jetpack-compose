package com.example.composetutorial.ui.screens.user

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.composetutorial.data.model.User
import com.example.composetutorial.ui.viewmodel.UserViewModel
import com.example.composetutorial.ui.viewmodel.UserViewModelFactory
import kotlinx.coroutines.launch

// ============================================================
// UserListScreen.kt — Demonstrates advanced list features
// ============================================================
// KEY CONCEPTS SHOWN HERE:
//   • collectAsStateWithLifecycle — lifecycle-aware state
//   • TopAppBar with enterAlwaysScrollBehavior — collapses on scroll
//   • Scaffold (nested) — for TopAppBar + SnackbarHost
//   • nestedScroll — connects scroll of TopAppBar with LazyColumn
//   • SwipeToDismissBox — swipe left to delete a list item
//   • animateColorAsState — smooth color animation on swipe
//   • LaunchedEffect — side-effect when dismiss state changes
//   • rememberCoroutineScope — manual coroutine for Snackbar
//   • SnackbarHostState — shows Snackbar with Undo action
// ============================================================

// @OptIn(ExperimentalMaterial3Api::class):
// Some Material3 APIs are still marked experimental (may change).
// This annotation opts in to using them without a compile warning.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserListScreen(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val viewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(context.applicationContext as android.app.Application)
    )

    // collectAsStateWithLifecycle():
    // Converts StateFlow → Compose State, lifecycle-aware.
    // Collection pauses when the screen is in the background,
    // saving CPU/battery. Preferred over .collectAsState() in UI.
    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

    // SnackbarHostState: controls the Snackbar shown at the bottom.
    // remember { } keeps the same instance across recompositions.
    val snackbarHostState = remember { SnackbarHostState() }

    // rememberCoroutineScope():
    // Gives a CoroutineScope tied to this composable's lifecycle.
    // Use this when you need to launch a coroutine from an event
    // (like a button click), NOT automatically on composition.
    // The scope is cancelled when the composable leaves composition.
    val scope = rememberCoroutineScope()

    // TopAppBarDefaults.enterAlwaysScrollBehavior():
    // Creates a scroll behavior where the TopAppBar collapses (hides)
    // when the user scrolls down, and re-appears when scrolling up.
    // Must be connected via nestedScroll modifier on the Scaffold.
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    // Nested Scaffold: UserListScreen has its own Scaffold (inside MainScreen's Scaffold)
    // to own the TopAppBar and SnackbarHost independently.
    Scaffold(
        // nestedScroll: connects the TopAppBar collapse behavior with
        // the LazyColumn's scroll events. Without this, the TopAppBar
        // won't respond to the list scrolling.
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("All Users (${users.size})") },
                scrollBehavior = scrollBehavior // link the scroll behavior
            )
        },
        // SnackbarHost: the slot where Snackbars appear (usually bottom).
        // Pass snackbarHostState to connect it with showSnackbar() calls.
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding) // always apply Scaffold's innerPadding
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Show error message if any ViewModel operation failed
            errorMessage?.let { message ->
                Text(
                    text = "Error: $message",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth().padding(8.dp)
                )
            }

            // CircularProgressIndicator: Material3 loading spinner
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }

            if (users.isEmpty() && !isLoading) {
                // Empty state UI
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No Users Added Yet", style = MaterialTheme.typography.headlineMedium)
                    Spacer(modifier = Modifier.padding(16.dp))
                    Text("Click on Add User to add a new user", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.padding(16.dp))
                    Button(onClick = { navController.navigate("addUser") }) {
                        Text("Add First User")
                    }
                }
            } else {
                // LazyColumn: only renders visible items (virtual/recycled list).
                // This is Compose's equivalent of RecyclerView — much simpler to use.
                // key = { user.id }: stable key so Compose can animate add/remove
                // and avoid unnecessary recompositions of unchanged items.
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = users,
                        key = { user -> user.id }
                    ) { user ->
                        SwipeableUserCard(
                            user = user,
                            onDelete = {
                                // Delete from database via ViewModel
                                viewModel.deleteUser(user)
                                // scope.launch: manually start a coroutine on user action.
                                // We need a coroutine because showSnackbar() is a suspend function.
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = "${user.fullName} deleted",
                                        actionLabel = "Undo",       // action button text
                                        duration = SnackbarDuration.Short // auto-dismiss after ~4s
                                    )
                                    // SnackbarResult.ActionPerformed: user tapped "Undo"
                                    if (result == SnackbarResult.ActionPerformed) {
                                        // Re-insert with id=0 so Room auto-generates a new ID
                                        viewModel.addUser(user.copy(id = 0))
                                    }
                                    // SnackbarResult.Dismissed: user ignored it — do nothing
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------
// SwipeableUserCard: wraps UserCard with swipe-to-delete.
// Separating swipe logic from card content keeps each
// composable small and focused (Single Responsibility).
// -------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableUserCard(
    user: User,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    // rememberSwipeToDismissBoxState():
    // Holds the swipe position/direction state for this item.
    // confirmValueChange: a callback that decides whether to confirm
    // the dismiss. Return true to allow, false to cancel.
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                // EndToStart = swiped from right → left (delete gesture)
                onDelete()
                true // confirm the dismiss
            } else {
                false // StartToEnd swipes are not handled — cancel them
            }
        }
    )

    // LaunchedEffect(key):
    // Runs a coroutine side-effect when the 'key' changes.
    // Here: when dismissState.currentValue changes (item was fully swiped),
    // we reset the swipe position so the item doesn't stay in a half-swiped state.
    // The ViewModel has already deleted the item, so the list will update
    // automatically — but we reset the visual state cleanly.
    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            dismissState.reset() // snap back to settled position
        }
    }

    // SwipeToDismissBox: wraps content with swipe gesture detection.
    // backgroundContent: shown BEHIND the card as it's being swiped
    //                    (the red delete background with trash icon).
    // The main content (UserCard) sits on top of backgroundContent.
    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        backgroundContent = {
            // animateColorAsState:
            // Smoothly animates between Color.Transparent (not swiping)
            // and errorContainer color (actively swiping to delete).
            // targetValue changes based on swipe direction.
            val color by animateColorAsState(
                targetValue = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    Color.Transparent
                },
                label = "swipe background color"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color)
                    .padding(end = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
    ) {
        // The actual card content shown on top of the background
        UserCard(user = user, onDelete = onDelete)
    }
}

// Plain user info card — no swipe logic here (kept separate intentionally).
@Composable
fun UserCard(
    user: User,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(vertical = 2.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        // CardDefaults.cardColors: customize the card's background color
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    // Modifier.weight(1f): takes remaining space after the icon
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete User",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            UserDetailRow(label = "Date of Birth", value = user.dateOfBirth)
            UserDetailRow(label = "Address", value = user.address)
            UserDetailRow(label = "Gender", value = user.gender)
        }
    }
}

// Reusable label-value row composable.
// Extracting small UI pieces like this is encouraged in Compose —
// it makes the parent composable cleaner and pieces reusable.
@Composable
fun UserDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(120.dp) // fixed width for alignment
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f) // takes remaining space
        )
    }
}
