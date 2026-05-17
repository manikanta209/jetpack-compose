package com.example.composetutorial.ui.screens.posts

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composetutorial.data.model.Post
import com.example.composetutorial.ui.viewmodel.PostUiState
import com.example.composetutorial.ui.viewmodel.PostViewModel

// ============================================================
// PostsScreen.kt — Real network call with Coroutines + Retrofit
// ============================================================
// KEY CONCEPTS SHOWN HERE:
//   • sealed class UiState — models all async states (Idle/Loading/Success/Error)
//   • LaunchedEffect(Unit) — auto-fetch data when screen opens
//   • collectAsStateWithLifecycle — lifecycle-aware Flow → State
//   • AnimatedContent — smooth transition between UI states
//   • CircularProgressIndicator — loading spinner
//   • FilterChip — refetch with different parameters
//   • LazyColumn with key — efficient scrollable list
// ============================================================
@Composable
fun PostsScreen(modifier: Modifier = Modifier) {
    // viewModel() without a factory: PostViewModel has no constructor args,
    // so Compose can create it automatically using the default factory.
    val viewModel: PostViewModel = viewModel()

    // Convert StateFlow → Compose State (lifecycle-aware)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedUserId by viewModel.selectedUserId.collectAsStateWithLifecycle()

    // -------------------------------------------------------
    // LaunchedEffect(Unit):
    //   Runs once when PostsScreen enters the composition.
    //   Triggers the initial network fetch automatically —
    //   the user sees data loading without pressing any button.
    //
    //   Why not call viewModel.fetchPosts() directly in the body?
    //   The composable body runs on EVERY recomposition (which can
    //   happen many times). LaunchedEffect ensures this runs only
    //   once (when Unit is the key, it never changes).
    // -------------------------------------------------------
    LaunchedEffect(Unit) {
        viewModel.fetchPosts()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Posts Feed", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Data from jsonplaceholder.typicode.com",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Filter chips: tapping fetches posts for a specific user.
        // Each tap calls fetchPosts() → sets Loading state → makes API call.
        // FlowRow wraps chips to the next line if they don't fit horizontally.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedUserId == null, // "All" is selected when userId is null
                onClick = { viewModel.fetchPosts(null) },
                label = { Text("All") }
            )
            listOf(1, 2, 3).forEach { userId ->
                FilterChip(
                    selected = selectedUserId == userId,
                    onClick = { viewModel.fetchPosts(userId) },
                    label = { Text("User $userId") }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // -------------------------------------------------------
        // AnimatedContent(targetState):
        //   When uiState changes (e.g., Loading → Success),
        //   AnimatedContent cross-fades between the old and new content.
        //   transitionSpec defines ENTER and EXIT animations.
        //   'fadeIn() togetherWith fadeOut()' = old fades out while
        //   new fades in simultaneously.
        //   label: used in Animation Inspector.
        // -------------------------------------------------------
        AnimatedContent(
            targetState = uiState,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "posts state transition"
        ) { state ->
            // 'when' on a sealed class: exhaustive (compiler forces you to
            // handle ALL cases). This is why sealed class is perfect for UI state.
            when (state) {

                // IDLE: screen just opened, not fetching yet.
                // (LaunchedEffect above will move us to Loading almost immediately)
                is PostUiState.Idle -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Button(onClick = { viewModel.fetchPosts() }) {
                            Text("Fetch Posts")
                        }
                    }
                }

                // LOADING: coroutine is running, waiting for API response.
                // CircularProgressIndicator: Material3 spinning wheel.
                is PostUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                "Fetching posts...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // SUCCESS: API call returned data. state.posts holds the list.
                // Smart cast: inside 'is PostUiState.Success', Kotlin knows
                // 'state' is Success, so state.posts is directly accessible.
                is PostUiState.Success -> {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${state.posts.size} posts loaded",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            // Refresh button: triggers another fetch (shows Loading again)
                            OutlinedButton(onClick = { viewModel.fetchPosts(selectedUserId) }) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = "Refresh",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Refresh")
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        // key = { it.id }: stable key for efficient list updates
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.posts, key = { it.id }) { post ->
                                PostCard(post = post)
                            }
                        }
                    }
                }

                // ERROR: exception was thrown during the API call.
                // state.message holds the exception message.
                // User can tap Retry to try again (calls fetchPosts() again).
                is PostUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                "Something went wrong",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                state.message, // error message from the exception
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(onClick = { viewModel.retry() }) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Retry")
                            }
                        }
                    }
                }
            }
        }
    }
}

// Individual post card composable.
// maxLines + TextOverflow.Ellipsis: truncates long text with "..." instead
// of wrapping to many lines (keeps list items compact).
@Composable
fun PostCard(post: Post, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "#${post.id}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "User ${post.userId}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // replaceFirstChar: capitalises the first letter of the title
            Text(
                text = post.title.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = post.body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
