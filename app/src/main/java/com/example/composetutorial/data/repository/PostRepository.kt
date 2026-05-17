package com.example.composetutorial.data.repository

import com.example.composetutorial.data.model.Post
import com.example.composetutorial.data.network.RetrofitInstance

// ============================================================
// PostRepository.kt — Repository Layer (Network)
// ============================================================
// The Repository pattern sits between the ViewModel and data sources
// (network, database, cache). It decides WHERE to get data from.
//
// WHY have a Repository?
//   • ViewModel stays clean — it only calls repository functions,
//     doesn't care if data comes from network or cache.
//   • Easy to switch data source later (e.g., add caching).
//   • Easy to test — mock the repository in unit tests.
//
// All functions are 'suspend' — they must be called from a coroutine.
// The ViewModel calls these from viewModelScope.launch(Dispatchers.IO).
// ============================================================
class PostRepository {

    // Fetches all posts from the network.
    // 'suspend': this function pauses the calling coroutine while
    // the network request is in flight, then resumes with the result.
    // No callbacks, no threads to manage manually.
    suspend fun getPosts(): List<Post> {
        return RetrofitInstance.api.getPosts()
    }

    // Fetches posts belonging to a specific user (filtered by userId).
    // Retrofit adds ?userId=X to the URL query parameters automatically.
    suspend fun getPostsByUser(userId: Int): List<Post> {
        return RetrofitInstance.api.getPostsByUser(userId)
    }
}
