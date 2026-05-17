package com.example.composetutorial.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.composetutorial.data.database.UserDatabase
import com.example.composetutorial.data.model.User
import com.example.composetutorial.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ============================================================
// UserViewModel.kt — ViewModel with StateFlow + Coroutines
// ============================================================
// KEY CONCEPTS SHOWN HERE:
//   • AndroidViewModel — ViewModel with Application context access
//   • MutableStateFlow / StateFlow — reactive observable state
//   • viewModelScope.launch — coroutine tied to ViewModel lifecycle
//   • combine() — merges multiple Flows into one derived Flow
//   • stateIn() — converts a Flow into a StateFlow
//   • SharingStarted.WhileSubscribed — stops sharing when no observers
//   • try/catch/finally — safe error handling in coroutines
//   • ViewModelProvider.Factory — required when ViewModel needs args
// ============================================================

// -------------------------------------------------------
// AndroidViewModel vs ViewModel:
//   ViewModel: no access to Android framework.
//   AndroidViewModel: receives Application context in constructor.
//   Use AndroidViewModel when you need Application context
//   (e.g., to get a database instance).
//   NEVER pass Activity/Fragment context to a ViewModel.
// -------------------------------------------------------
class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val userRepository: UserRepository

    // -------------------------------------------------------
    // MutableStateFlow / StateFlow pattern (Encapsulation):
    //   _allUsers  (private MutableStateFlow) — only THIS class can write
    //   allUsers   (public StateFlow)         — UI can only READ
    //
    //   This prevents the UI from accidentally mutating ViewModel state.
    //   Naming convention: private mutable = underscore prefix.
    // -------------------------------------------------------
    private val _allUsers = MutableStateFlow<List<User>>(emptyList())
    val allUsers: StateFlow<List<User>> = _allUsers.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Search query typed by the user on SearchScreen
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // -------------------------------------------------------
    // combine():
    //   Merges two Flows into one. Every time EITHER _allUsers
    //   or _searchQuery emits a new value, the lambda runs and
    //   produces a new filtered list.
    //
    // stateIn():
    //   Converts a cold Flow into a hot StateFlow.
    //   - viewModelScope: the scope that keeps this active
    //   - SharingStarted.WhileSubscribed(5000): stops the upstream
    //     flow 5 seconds after the last subscriber leaves.
    //     This saves resources when the screen is in background.
    //   - emptyList(): initial value before first emission
    // -------------------------------------------------------
    val filteredUsers: StateFlow<List<User>> = combine(_allUsers, _searchQuery) { users, query ->
        if (query.isBlank()) users
        else users.filter {
            it.fullName.contains(query, ignoreCase = true) ||
                it.address.contains(query, ignoreCase = true) ||
                it.gender.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // init block: runs when the ViewModel is first created.
        // Set up the database and start collecting the user list Flow.
        val userDatabase = UserDatabase.getDatabase(application)
        val userDao = userDatabase.userDao()
        userRepository = UserRepository(userDao)

        // viewModelScope.launch: start collecting the database Flow.
        // This coroutine runs as long as the ViewModel is alive.
        // Every time the 'users' table changes, Room emits a new list
        // here, and we update _allUsers → UI auto-recomposes.
        viewModelScope.launch {
            userRepository.allUsers.collect { users ->
                _allUsers.value = users
                _isLoading.value = false
            }
        }
    }

    // Updates the search query — triggers filteredUsers to recompute via combine()
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addUser(user: User) {
        // viewModelScope.launch (no dispatcher specified = Main dispatcher).
        // Room's suspend functions internally switch to IO dispatcher,
        // so it's safe to call them from the Main dispatcher here.
        viewModelScope.launch {
            try {
                _isLoading.value = true
                userRepository.insertUser(user)
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Error adding user: ${e.message}"
            } finally {
                // 'finally' always runs — even if an exception was thrown.
                // Good place to reset loading state.
                _isLoading.value = false
            }
        }
    }

    fun deleteUser(user: User) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                userRepository.deleteUser(user)
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Error deleting user: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteUserById(userId: Int) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                userRepository.deleteUserById(userId)
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Error deleting user: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateUser(user: User) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                userRepository.updateUser(user)
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Error updating user: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }
}

// -------------------------------------------------------
// ViewModelProvider.Factory:
//   Required when your ViewModel has constructor parameters
//   (here: Application). Compose's viewModel() function uses
//   this factory to create the ViewModel correctly.
//   Without it, Compose can't provide the Application argument.
// -------------------------------------------------------
class UserViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            UserViewModel(application) as T
        } else {
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
