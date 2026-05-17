# Jetpack Compose Tutorial

A hands-on Android learning app that demonstrates core Jetpack Compose and modern Android architecture concepts through practical, working examples.

---

## Features

| Screen | Concepts Covered |
|---|---|
| 🏠 **Home** | Navigation, Scaffold, reusable Card composables |
| ➕ **Add User** | Room Database, ViewModel, Form input, Coroutines |
| 👥 **User List** | LazyColumn, swipe-to-delete, LiveData/StateFlow |
| 🔍 **Search** | State hoisting, filtering with `remember` |
| 👤 **Profile** | Composable layout, Material3 components |
| 🎬 **Animations** | 5 animation types: fade, slide, scale, spring, crossfade |
| 🌐 **Posts Feed** | Retrofit, Coroutines, StateFlow, remote API |
| ⚙️ **Settings** | DataStore Preferences, dynamic dark/light theme |

---

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture:** MVVM (ViewModel + Repository)
- **Navigation:** Jetpack Navigation Compose
- **Local Storage:** Room Database
- **Preferences:** DataStore Preferences
- **Networking:** Retrofit 2 + Gson
- **Async:** Kotlin Coroutines + Flow
- **Min SDK:** 24 | **Target SDK:** 36

---

## Project Structure

```
app/src/main/java/com/example/composetutorial/
├── data/
│   ├── database/       # Room DAO & Database
│   ├── model/          # Data classes (User, Post)
│   ├── network/        # Retrofit instance & API service
│   ├── preferences/    # DataStore theme preferences
│   └── repository/     # Repositories (User, Post)
├── ui/
│   ├── navigation/     # NavHost & bottom navigation (MainScreen)
│   ├── screens/        # One package per feature screen
│   ├── theme/          # Material3 Color, Typography, Theme
│   └── viewmodel/      # UserViewModel, PostViewModel
└── MainActivity.kt     # Entry point, theme state hoisting
```

---

## Getting Started

1. Clone the repo and open in **Android Studio Hedgehog** or later.
2. Let Gradle sync complete.
3. Run on an emulator or physical device (API 24+).

No API keys or additional setup required.

---

## Key Concepts Demonstrated

- **Single-Activity architecture** — one `MainActivity`, all screens are composables
- **State hoisting** — theme state lifted to `MainActivity`, passed down the tree
- **Unidirectional data flow** — UI events go up, state flows down via `StateFlow`
- **Room + ViewModel** — local persistence with reactive UI updates
- **Compose Navigation** — type-safe route arguments (`cardDetail/{cardId}`)
- **Edge-to-edge UI** — `enableEdgeToEdge()` with `Scaffold` inset handling
