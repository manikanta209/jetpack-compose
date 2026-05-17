package com.example.composetutorial.data.network

import com.example.composetutorial.data.model.Post
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// ============================================================
// ApiService.kt — Retrofit Interface (Network Contract)
// ============================================================
// Retrofit turns this interface into a fully working HTTP client.
// You define WHAT requests to make; Retrofit handles HOW.
//
// KEY CONCEPTS:
//   @GET("path")     — HTTP GET request to BASE_URL + "path"
//   suspend fun      — makes the function coroutine-compatible.
//                      No callbacks needed! Just call it like normal code.
//   @Path("id")      — replaces {id} in the URL with the parameter value
//   @Query("key")    — adds ?key=value to the URL (query parameter)
//
// Before Kotlin coroutines, you needed callbacks:
//   fun getPosts(callback: Callback<List<Post>>)
// With suspend fun, it's simply:
//   suspend fun getPosts(): List<Post>
// Much cleaner and no callback hell!
// ============================================================
interface ApiService {

    // GET https://jsonplaceholder.typicode.com/posts
    // Returns ALL posts (up to 100) as a List<Post>.
    // Retrofit + Gson automatically parses the JSON array into the list.
    @GET("posts")
    suspend fun getPosts(): List<Post>

    // GET https://jsonplaceholder.typicode.com/posts/5
    // @Path("id"): substitutes the value into {id} in the URL path.
    // e.g., getPostById(5) → GET /posts/5
    @GET("posts/{id}")
    suspend fun getPostById(@Path("id") id: Int): Post

    // GET https://jsonplaceholder.typicode.com/posts?userId=1
    // @Query("userId"): appends ?userId=1 to the URL.
    // e.g., getPostsByUser(2) → GET /posts?userId=2
    @GET("posts")
    suspend fun getPostsByUser(@Query("userId") userId: Int): List<Post>
}
