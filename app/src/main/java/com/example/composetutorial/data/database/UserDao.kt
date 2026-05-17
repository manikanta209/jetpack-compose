package com.example.composetutorial.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.composetutorial.data.model.User
import kotlinx.coroutines.flow.Flow

// ============================================================
// UserDao.kt — Data Access Object (Room Database Queries)
// ============================================================
// @Dao: marks this interface as a Room DAO.
// Room generates the actual SQL implementation at compile time.
// You write the interface; Room writes the boilerplate SQL code.
//
// KEY CONCEPTS:
//   @Insert   — INSERT INTO users VALUES (...)
//   @Update   — UPDATE users SET ... WHERE id = ?
//   @Delete   — DELETE FROM users WHERE id = ?
//   @Query    — custom SQL query (SELECT, DELETE with conditions)
//
//   suspend fun: must be called from a coroutine. Room runs these
//   on a background thread automatically when called with suspend.
//
//   Flow<List<User>>: Room observes the table and emits a new list
//   every time data changes. Used for getAllUsers() so the UI
//   auto-updates without polling.
// ============================================================
@Dao
interface UserDao {

    // INSERT INTO users VALUES (...) — Room generates this SQL
    @Insert
    suspend fun insertUser(user: User)

    // SELECT * FROM users ORDER BY id DESC
    // Returns Flow — Room re-emits this list every time users table changes.
    // The 'ORDER BY id DESC' shows newest users first.
    // NOT suspend because Flow is already async (it's a stream, not a one-shot call).
    @Query("SELECT * FROM users ORDER BY id DESC")
    fun getAllUsers(): Flow<List<User>>

    // SELECT * FROM users WHERE id = :userId
    // :userId — colon prefix refers to the function parameter 'userId'
    // Returns User? (nullable) — null if no user with that id exists
    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Int): User?

    // UPDATE users SET firstName=?, lastName=?, ... WHERE id=?
    // Room matches by the @PrimaryKey field (id) automatically
    @Update
    suspend fun updateUser(user: User)

    // DELETE FROM users WHERE id=? (matches by @PrimaryKey)
    @Delete
    suspend fun deleteUser(user: User)

    // DELETE FROM users WHERE id = :userId
    // Custom delete by ID (useful when you only have the ID, not the full User object)
    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUserById(userId: Int)

    // SELECT COUNT(*) FROM users — returns total number of rows
    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int
}
