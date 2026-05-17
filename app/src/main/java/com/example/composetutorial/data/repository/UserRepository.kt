package com.example.composetutorial.data.repository

import com.example.composetutorial.data.database.UserDao
import com.example.composetutorial.data.model.User
import kotlinx.coroutines.flow.Flow

// ============================================================
// UserRepository.kt — Repository Layer (Room Database)
// ============================================================
// Repository bridges the ViewModel and the Room database (UserDao).
// All functions are 'suspend' except getAllUsers() which returns a Flow.
//
// WHY return Flow<List<User>> instead of List<User> for getAllUsers?
//   Flow is a stream that emits new values whenever the database changes.
//   When you insert/delete a user, Room automatically emits the updated
//   list. The ViewModel collects this Flow and the UI auto-updates.
//   This is REACTIVE programming — no need to manually refresh the list!
// ============================================================
class UserRepository(private val userDao: UserDao) {

    // Flow<List<User>>: reactive stream that emits a new list every time
    // the 'users' table changes (insert/update/delete).
    // The ViewModel collects this and updates its StateFlow.
    val allUsers: Flow<List<User>> = userDao.getAllUsers()

    // suspend: must be called from a coroutine (e.g., viewModelScope.launch)
    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }

    suspend fun getUserById(userId: Int): User? {
        return userDao.getUserById(userId)
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
    }

    suspend fun deleteUser(user: User) {
        userDao.deleteUser(user)
    }

    suspend fun deleteUserById(userId: Int) {
        userDao.deleteUserById(userId)
    }

    suspend fun getUserCount(): Int {
        return userDao.getUserCount()
    }
}
