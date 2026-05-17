package com.example.composetutorial.data.model

// ============================================================
// Post.kt — Network Data Model (JSON → Kotlin)
// ============================================================
// This data class represents one item from the JSONPlaceholder API:
//   GET https://jsonplaceholder.typicode.com/posts
//
// JSON response looks like:
//   { "id": 1, "userId": 1, "title": "...", "body": "..." }
//
// Gson (the JSON library used with Retrofit) automatically maps
// JSON field names to Kotlin property names by matching the names.
// So "title" in JSON → 'title' property here.
//
// No @Entity annotation here — Post is NOT stored in Room.
// It's only used for in-memory display after fetching from the network.
//
// data class benefits (same as User.kt):
//   - equals() / hashCode() based on field values (useful for list diffing)
//   - toString() for easy debugging
//   - copy() for creating modified versions
// ============================================================

data class Post(
    val id: Int,       // unique post ID
    val userId: Int,   // which user created this post (for filtering)
    val title: String, // post headline
    val body: String   // post content
)
