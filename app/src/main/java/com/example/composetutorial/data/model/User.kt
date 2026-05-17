package com.example.composetutorial.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// ============================================================
// User.kt — Room Database Entity (Data Model)
// ============================================================
// @Entity(tableName = "users"):
//   - Marks this data class as a Room database TABLE.
//   - Room generates the SQL CREATE TABLE statement automatically.
//   - 'tableName' is the actual SQL table name (defaults to class name if omitted).
//
// data class:
//   - Kotlin feature that auto-generates: equals(), hashCode(), toString(), copy()
//   - Perfect for data models because == compares field values, not object references
//   - 'copy()' is used in UserListScreen for Snackbar undo (user.copy(id = 0))
//
// @PrimaryKey(autoGenerate = true):
//   - Marks 'id' as the primary key for the SQL table
//   - autoGenerate = true: Room auto-assigns unique IDs (like AUTOINCREMENT in SQL)
//   - Default value 'id: Int = 0' → Room treats 0 as "no ID yet, please generate one"
//   - When you want to INSERT a new row, pass id = 0 (or use copy(id = 0))
// ============================================================

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,          // 0 = "auto-generate ID on insert"
    val firstName: String,
    val lastName: String,
    val dateOfBirth: String,
    val address: String,
    val gender: String
) {
    // Computed property: NOT stored in the database (no @ColumnInfo annotation).
    // Room only persists constructor parameters that are annotated or match column names.
    // 'get()' is a Kotlin property getter — calculated on every access.
    val fullName: String
        get() = "$firstName $lastName"
}

// Gender enum: used for a dropdown in AddUserScreen.
// Stored as a String in Room (the name() of the enum: "MALE", "FEMALE", "OTHER").
enum class Gender {
    MALE, FEMALE, OTHER
}
