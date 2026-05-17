package com.example.composetutorial.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// ============================================================
// RetrofitInstance.kt — Retrofit Singleton
// ============================================================
// We need only ONE Retrofit instance for the whole app.
// Creating multiple instances wastes memory and connections.
//
// KEY CONCEPTS:
//   object: Kotlin singleton — only one instance ever exists.
//           Like a static class in Java, but better.
//
//   by lazy { }: the Retrofit instance is created only when
//           'api' is first accessed. If it's never used, it's
//           never created (lazy initialisation = efficient).
//
//   Retrofit.Builder():
//     baseUrl()              — all relative paths in ApiService
//                              are appended to this URL.
//     addConverterFactory()  — Gson converts JSON ↔ Kotlin data classes.
//                              e.g., {"id":1,"title":"..."} → Post(id=1,title="...")
//     build()                — creates the Retrofit instance.
//     .create(ApiService::class.java) — generates the implementation
//                              of our ApiService interface at runtime.
// ============================================================
object RetrofitInstance {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    // 'by lazy': thread-safe lazy initialisation.
    // The first call to RetrofitInstance.api creates the Retrofit instance.
    // Subsequent calls return the same cached instance.
    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // JSON → data class
            .build()
            .create(ApiService::class.java) // generate ApiService implementation
    }
}
