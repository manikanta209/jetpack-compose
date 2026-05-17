package com.example.composetutorial.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composetutorial.data.model.Post
import com.example.composetutorial.data.repository.PostRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ============================================================
// PostViewModel.kt — ViewModel + Coroutines + sealed UiState
// ============================================================
// KEY CONCEPTS SHOWN HERE:
//   • sealed class — models all possible UI states exhaustively
//   • ViewModel — survives configuration changes (rotation)
//   • viewModelScope — CoroutineScope tied to ViewModel lifecycle
//   • Dispatchers.IO — background thread pool for network/disk work
//   • MutableStateFlow — observable mutable state container
//   • StateFlow — read-only observable state (exposed to UI)
//   • try/catch — handle network errors gracefully
// ============================================================

// -------------------------------------------------------
// sealed class PostUiState:
//   Represents EVERY possible state the Posts UI can be in.
//   Sealed = all subclasses must be in the same file.
//   This gives us exhaustive 'when' checks — the compiler
//   forces the UI to handle ALL cases (no missed states).
//
//   IDLE    → screen just loaded, no fetch started yet
//   LOADING → coroutine running, waiting for response
//   SUCCESS → data received, ready to display
//   ERROR   → something went wrong, show message + retry
//
//   data object: like 'object' but with proper equals/toString.
//   data class: holds data (posts list, error message).
// -------------------------------------------------------
sealed class PostUiState {
    data object Idle : PostUiState()
    data object Loading : PostUiState()
    data class Success(val posts: List<Post>) : PostUiState()
    data class Error(val message: String) : PostUiState()
}

// -------------------------------------------------------
// ViewModel:
//   Survives configuration changes (e.g., screen rotation).
//   Without ViewModel, your data would be lost every time
//   the user rotates their phone.
//   Never hold a reference to Context or Activity in ViewModel
//   (it would cause memory leaks).
// -------------------------------------------------------
class PostViewModel : ViewModel() {

    private val repository = PostRepository()

    // -------------------------------------------------------
    // StateFlow pattern:
    //   _uiState (MutableStateFlow): private, only ViewModel can change it.
    //   uiState (StateFlow): public read-only view exposed to the UI.
    //   This is the "encapsulation" pattern — UI can observe but not mutate.
    //
    //   MutableStateFlow<T>(initialValue): holds the current value.
    //   .asStateFlow(): wraps it as read-only StateFlow.
    // -------------------------------------------------------
    private val _uiState = MutableStateFlow<PostUiState>(PostUiState.Idle)
    val uiState: StateFlow<PostUiState> = _uiState.asStateFlow()

    // Tracks which userId filter is currently active (null = show all)
    private val _selectedUserId = MutableStateFlow<Int?>(null)
    val selectedUserId: StateFlow<Int?> = _selectedUserId.asStateFlow()

    fun fetchPosts(userId: Int? = null) {
        // -------------------------------------------------------
        // viewModelScope.launch:
        //   Starts a coroutine in the ViewModel's own CoroutineScope.
        //   This coroutine is AUTOMATICALLY CANCELLED when the ViewModel
        //   is cleared (e.g., user navigates away permanently).
        //   No manual cleanup needed — no memory leaks.
        //
        // Dispatchers.IO:
        //   Runs the coroutine on a background thread pool optimised
        //   for I/O operations (network calls, database reads/writes).
        //   NEVER do network/DB work on the Main (UI) thread — it would
        //   freeze the app and throw a NetworkOnMainThreadException.
        //
        //   Dispatchers.Main  → UI thread (update Compose state)
        //   Dispatchers.IO    → Background I/O (network, file, DB)
        //   Dispatchers.Default → CPU-intensive work (sorting, parsing)
        // -------------------------------------------------------
        viewModelScope.launch(Dispatchers.IO) {
            // Update state to Loading — UI immediately shows the spinner.
            // StateFlow updates are thread-safe, so this is safe from IO dispatcher.
            _uiState.value = PostUiState.Loading
            _selectedUserId.value = userId

            try {
                // 'suspend fun' call: suspends THIS coroutine without blocking the thread.
                // Other coroutines can run on the same thread while this one waits.
                // Retrofit automatically handles thread switching for suspend funs.
                val posts = if (userId != null) {
                    repository.getPostsByUser(userId)
                } else {
                    repository.getPosts()
                }
                // Network call succeeded → update to Success state
                // Compose will automatically recompose PostsScreen with the new state
                _uiState.value = PostUiState.Success(posts)
            } catch (e: Exception) {
                // Network error, timeout, or any other exception →
                // update to Error state so UI shows the retry button
                _uiState.value = PostUiState.Error(e.message ?: "Unknown error occurred")
            }
        }
    }

    // Retry: re-runs fetchPosts with the same userId that was active before the error
    fun retry() {
        fetchPosts(_selectedUserId.value)
    }

    // Reset: go back to Idle state (clears data and filter)
    fun reset() {
        _uiState.value = PostUiState.Idle
        _selectedUserId.value = null
    }
}
