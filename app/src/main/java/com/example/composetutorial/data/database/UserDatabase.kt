package com.example.composetutorial.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.composetutorial.data.model.User

// ============================================================
// UserDatabase.kt — Room Database Definition
// ============================================================
// @Database: marks this as the Room database class.
//   entities: list of all @Entity (table) classes in this DB.
//   version: database schema version. Increment when you change
//            the schema (add/remove columns). Room needs a
//            Migration to upgrade existing installations.
//   exportSchema: false — don't save schema to a JSON file
//                 (set true in production for migration tracking).
//
// RoomDatabase: base class that Room generates the full
// implementation for at compile time.
//
// abstract fun userDao(): UserDao — Room generates an implementation
// that returns a UserDao backed by this database.
// ============================================================
@Database(
    entities = [User::class], // table(s) in this database
    version = 1,
    exportSchema = false
)
abstract class UserDatabase : RoomDatabase() {
    // Abstract DAO accessor — Room generates the implementation
    abstract fun userDao(): UserDao

    companion object {
        // @Volatile: ensures this field is always read from main memory,
        // not from a CPU cache. Required for thread-safe singleton pattern.
        @Volatile
        private var Instance: UserDatabase? = null

        // Singleton pattern with double-checked locking:
        // Returns the existing instance, or creates one if it doesn't exist.
        // synchronized(this): only one thread can execute this block at a time,
        // preventing two threads from creating two different instances.
        fun getDatabase(context: Context): UserDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext, // use app context to avoid leaks
                    UserDatabase::class.java,
                    "user_database"             // database file name on disk
                ).build().also { Instance = it }
            }
        }
    }
}
