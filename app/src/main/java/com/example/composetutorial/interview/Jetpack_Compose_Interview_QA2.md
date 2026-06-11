# Jetpack Compose – Complete Interview Q&A Guide
> **For Beginners | Detailed Explanations with Examples**

---

## Table of Contents

1. [Jetpack Compose vs Android View System](#1-jetpack-compose-vs-android-view-system)
2. [Declarative UI in Jetpack Compose](#2-declarative-ui-in-jetpack-compose)
3. [Declarative UI vs Imperative UI](#3-declarative-ui-vs-imperative-ui)
4. [What are Composable Functions?](#4-what-are-composable-functions)
5. [What is Recomposition?](#5-what-is-recomposition)
6. [What is State in Compose?](#6-what-is-state-in-compose)
7. [How does State Management work in Jetpack Compose?](#7-how-does-state-management-work-in-jetpack-compose)
8. [Stateful vs Stateless Composable](#8-stateful-vs-stateless-composable)
9. [What are Side Effects?](#9-what-are-side-effects)
10. [Difference between LaunchedEffect and DisposableEffect](#10-difference-between-launchedeffect-and-disposableeffect)
11. [rememberCoroutineScope and its Use Cases](#11-remembercoroutinescope-and-its-use-cases)
12. [How to Observe Flows and LiveData in Compose UI?](#12-how-to-observe-flows-and-livedata-in-compose-ui)
13. [Handling Asynchronous Operations in Jetpack Compose](#13-handling-asynchronous-operations-in-jetpack-compose)
14. [Converting Non-Compose State into Compose State](#14-converting-non-compose-state-into-compose-state)
15. [Explain derivedStateOf](#15-explain-derivedstateof)
16. [Explain rememberUpdatedState](#16-explain-rememberupdatedstate)
17. [Difference between remember and rememberSaveable](#17-difference-between-remember-and-remembersaveable)
18. [Lifecycle of a Composable in Jetpack Compose](#18-lifecycle-of-a-composable-in-jetpack-compose)
19. [Handling Lifecycle Events in Compose Functions](#19-handling-lifecycle-events-in-compose-functions)
20. [Best Practices for Performance Optimization](#20-best-practices-for-performance-optimization)
21. [Using Jetpack Compose and Android View Together](#21-using-jetpack-compose-and-android-view-together)
22. [What is State Hoisting?](#22-what-is-state-hoisting)
23. [Explain CompositionLocal](#23-explain-compositionlocal)
24. [Jetpack Compose Phases](#24-jetpack-compose-phases)
25. [The Role of Modifier in Jetpack Compose](#25-the-role-of-modifier-in-jetpack-compose)
26. [What are Semantics?](#26-what-are-semantics)
27. [Handling User Input and Events in Jetpack Compose](#27-handling-user-input-and-events-in-jetpack-compose)
28. [Handling Navigation in Jetpack Compose](#28-handling-navigation-in-jetpack-compose)
29. [Handling Orientation Changes in Jetpack Compose](#29-handling-orientation-changes-in-jetpack-compose)
30. [Unidirectional Data Flow in Jetpack Compose](#30-unidirectional-data-flow-in-jetpack-compose)
31. [Creating Custom Layouts in Compose](#31-creating-custom-layouts-in-compose)

---

## 1. Jetpack Compose vs Android View System

### What is the Android View System?
The traditional Android UI toolkit is called the **View System** (also called the XML-based UI system). It has been around since the very beginning of Android development.

In the View System:
- UI is defined in **XML layout files** (e.g., `activity_main.xml`)
- You inflate those XML files in your Activity/Fragment
- You find views using `findViewById()` or View Binding
- You manually update the UI by calling methods on views (e.g., `textView.text = "Hello"`)

### What is Jetpack Compose?
Jetpack Compose is a **modern, fully Kotlin-based UI toolkit** introduced by Google. It replaces XML with Kotlin functions to build UI directly in code.

### Key Differences

| Feature | Android View System | Jetpack Compose |
|---|---|---|
| **Language** | XML + Java/Kotlin | 100% Kotlin |
| **UI Style** | Imperative (manual updates) | Declarative (describe what to show) |
| **Code Volume** | More boilerplate code | Significantly less code |
| **View Hierarchy** | Deep nested hierarchies (RelativeLayout inside LinearLayout etc.) | Flatter, more efficient hierarchy |
| **State Management** | Manual (setText, setVisibility) | Automatic via `State` |
| **Interoperability** | Native | Can use Views via `AndroidView` |
| **Animations** | Complex (ObjectAnimator, etc.) | Simple APIs (animate*AsState) |
| **Testing** | Espresso / UI Automator | Compose Testing APIs |
| **Reusability** | Fragments / Custom Views | Composable functions (lightweight) |
| **Preview** | Android Studio layout editor | `@Preview` annotation in code |

### Code Example — Showing a Button Counter

**Old View System (XML + Kotlin):**
```xml
<!-- activity_main.xml -->
<LinearLayout ...>
    <TextView android:id="@+id/tvCount" android:text="0" />
    <Button android:id="@+id/btnIncrement" android:text="Increment" />
</LinearLayout>
```
```kotlin
// MainActivity.kt
var count = 0
val tvCount = findViewById<TextView>(R.id.tvCount)
val btnIncrement = findViewById<Button>(R.id.btnIncrement)

btnIncrement.setOnClickListener {
    count++
    tvCount.text = count.toString() // Manual UI update!
}
```

**Jetpack Compose:**
```kotlin
@Composable
fun CounterScreen() {
    var count by remember { mutableStateOf(0) }

    Column {
        Text(text = "Count: $count")
        Button(onClick = { count++ }) {
            Text("Increment")
        }
    }
}
```

In Compose, when `count` changes, the UI **automatically** updates. No `findViewById`, no `setText`. Much cleaner!

---

## 2. Declarative UI in Jetpack Compose

### What does "Declarative" mean?
Declarative UI means you **describe WHAT the UI should look like** for a given state, and the framework takes care of HOW to render it.

Think of it this way:
- You are like a **designer** telling the system: "If the user is logged in, show their name. If not, show a login button."
- You don't say: "Go find the TextView, set its visibility to VISIBLE, set its text to the username."

### How Compose implements Declarative UI
In Compose, your UI is a **function of state**:
```
UI = f(State)
```
When the state changes, Compose **re-runs (recomposes) those functions** and produces an updated UI automatically.

### Real World Analogy
Think of a website built with React or a TV screen. When you change a channel on your remote (state change), the TV (framework) automatically shows the new channel (UI update). You didn't manually draw the pixels on the TV. You just described "I want to see Channel 5" and it happened.

### Example

```kotlin
@Composable
fun WelcomeScreen(isLoggedIn: Boolean, userName: String) {
    // We just "declare" what should be shown.
    // Compose figures out how to render it.
    if (isLoggedIn) {
        Text(text = "Welcome back, $userName!")
    } else {
        Text(text = "Please log in.")
        Button(onClick = { /* navigate to login */ }) {
            Text("Login")
        }
    }
}
```

You are **describing the UI based on state** (`isLoggedIn`). You never manually hide/show views.

---

## 3. Declarative UI vs Imperative UI

### Imperative UI (Traditional Android Way)
In imperative programming, you tell the computer **step by step HOW to do something**.

You manually control every UI change:
```kotlin
// Imperative approach
if (isLoggedIn) {
    welcomeTextView.visibility = View.VISIBLE
    loginButton.visibility = View.GONE
    welcomeTextView.text = "Welcome, $userName"
} else {
    welcomeTextView.visibility = View.GONE
    loginButton.visibility = View.VISIBLE
}
```

Problems:
- Easy to forget to update some view
- Code becomes complex as app grows
- State and UI can get out of sync (a very common bug source!)

### Declarative UI (Compose Way)
You tell the computer **WHAT the result should look like**, not how to get there.

```kotlin
// Declarative approach
@Composable
fun LoginStatusScreen(isLoggedIn: Boolean, userName: String) {
    if (isLoggedIn) {
        Text("Welcome, $userName")
    } else {
        Button(onClick = {}) { Text("Login") }
    }
}
```

Every time `isLoggedIn` changes, Compose re-runs this function and updates only the parts that changed. The UI is **always in sync** with the state.

### Summary Table

| Aspect | Imperative (View System) | Declarative (Compose) |
|---|---|---|
| **Focus** | HOW to update UI | WHAT the UI should look like |
| **State sync** | Manual, error-prone | Automatic |
| **Code style** | Step-by-step commands | Descriptive functions |
| **Example** | `textView.text = name` | `Text(name)` |
| **Bug risk** | High (stale UI state) | Low (UI mirrors state) |

---

## 4. What are Composable Functions?

### Definition
A **Composable function** is a special Kotlin function annotated with `@Composable` that describes a piece of UI. It is the **fundamental building block** of Jetpack Compose.

Think of it like a LEGO brick — you write small composable functions and assemble them together to build a complete screen.

### Rules of Composable Functions
1. Must be annotated with `@Composable`
2. Can only be called from other `@Composable` functions
3. Their name should start with a **capital letter** (PascalCase) — it's a convention
4. They don't return a value (they emit UI)
5. They can call other composable functions inside them

### Simple Example
```kotlin
@Composable
fun Greeting(name: String) {
    Text(text = "Hello, $name!")
}
```

### Composing (combining) Composable Functions
```kotlin
@Composable
fun UserCard(user: User) {
    Column(modifier = Modifier.padding(16.dp)) {
        UserAvatar(imageUrl = user.avatarUrl)   // Another composable
        UserName(name = user.name)               // Another composable
        UserBio(bio = user.bio)                  // Another composable
    }
}

@Composable
fun UserAvatar(imageUrl: String) {
    // Display an image
    AsyncImage(model = imageUrl, contentDescription = "Avatar")
}

@Composable
fun UserName(name: String) {
    Text(text = name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
}

@Composable
fun UserBio(bio: String) {
    Text(text = bio, color = Color.Gray)
}
```

### Key Characteristics
- **Idempotent**: Calling the same composable with the same inputs always produces the same UI
- **Side-effect free** (ideally): They should only read state, not modify it directly
- **Can have state**: Using `remember` and `mutableStateOf`
- **Lightweight**: Much cheaper to create than Android Views

---

## 5. What is Recomposition?

### Definition
**Recomposition** is the process where Compose **re-runs composable functions** when the state they read changes, to update the UI.

This is Compose's way of "refreshing" the UI automatically when data changes.

### How it Works — Step by Step
1. You define a composable that reads some state
2. The user does something (clicks a button)
3. The state changes
4. Compose **detects** that the state changed
5. Compose **re-runs** (recomposes) only the composables that read that specific state
6. The UI is updated

### Example
```kotlin
@Composable
fun CounterExample() {
    var count by remember { mutableStateOf(0) }
    // ^ This is the STATE

    Column {
        Text(text = "Count: $count")
        // ^ This reads the state — will recompose when count changes

        Text(text = "I never change!")
        // ^ This does NOT read the state — Compose may SKIP recomposing this

        Button(onClick = { count++ }) {
            Text("Increment")
        }
    }
}
```

When you click the button:
- `count` changes from `0` to `1`
- Only `Text(text = "Count: $count")` recomposes because it reads `count`
- `Text(text = "I never change!")` is **skipped** — Compose is smart!

### Important Properties of Recomposition
- **Smart / Intelligent**: Compose only recomposes what's necessary (skips unchanged parts)
- **Can happen many times**: Recomposition can occur frequently, even many times per second
- **Composable functions must be fast**: Don't do heavy work directly in a composable
- **Can happen in any order**: Don't rely on the order of composable execution

### What can trigger recomposition?
- `mutableStateOf` value changing
- `StateFlow` emitting a new value
- `LiveData` posting a new value

```kotlin
// WRONG: Expensive work in composable body
@Composable
fun BadExample() {
    val data = loadDataFromDatabase() // This runs on every recomposition! BAD!
    Text(data)
}

// CORRECT: Use side effects or ViewModels
@Composable
fun GoodExample(viewModel: MyViewModel = viewModel()) {
    val data by viewModel.data.collectAsState()
    Text(data)
}
```

---

## 6. What is State in Compose?

### Definition
**State** in Compose is any value that can change over time and when it changes, the UI needs to update. State is the **source of truth** for your UI.

Think of it as a variable that Compose "watches." When its value changes, Compose automatically updates the parts of the UI that use it.

### Creating State in Compose
The primary way to create state in Compose is using `mutableStateOf()` wrapped in `remember {}`:

```kotlin
val count = remember { mutableStateOf(0) }
// Access: count.value
// Update: count.value = 5
```

Or using the **delegate syntax** (more convenient):
```kotlin
var count by remember { mutableStateOf(0) }
// Access: count
// Update: count = 5
```

### Types of State in Compose

#### 1. `mutableStateOf` — For single values
```kotlin
@Composable
fun NameInput() {
    var name by remember { mutableStateOf("") }

    Column {
        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Enter your name") }
        )
        Text("Hello, $name!")
    }
}
```

#### 2. `mutableStateListOf` — For lists
```kotlin
@Composable
fun TodoList() {
    val todos = remember { mutableStateListOf("Buy groceries", "Do laundry") }

    Column {
        todos.forEach { todo ->
            Text(text = todo)
        }
        Button(onClick = { todos.add("New Task") }) {
            Text("Add Task")
        }
    }
}
```

#### 3. `mutableStateMapOf` — For maps (key-value pairs)
```kotlin
val scores = remember { mutableStateMapOf("Alice" to 10, "Bob" to 20) }
```

### How Compose Tracks State
Compose uses a system called **Snapshot State** internally. When you call `mutableStateOf()`, Compose registers this state. When the value changes, all composables that **read** this state are automatically scheduled for recomposition.

---

## 7. How does State Management work in Jetpack Compose?

### Overview
State management in Compose is about **where you store state, how you update it, and how the UI reacts to it**. Good state management makes your app predictable, testable, and maintainable.

### Levels of State Management

#### Level 1: Local State (inside a single composable)
Use this for UI-only state that doesn't need to be shared.
```kotlin
@Composable
fun ExpandableCard(title: String, content: String) {
    var isExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.clickable { isExpanded = !isExpanded }) {
        Text(text = title, fontWeight = FontWeight.Bold)
        if (isExpanded) {
            Text(text = content)
        }
    }
}
```

#### Level 2: Hoisted State (shared between composables)
When multiple composables need the same state, lift it up to a common parent.
```kotlin
@Composable
fun ParentScreen() {
    var searchQuery by remember { mutableStateOf("") }
    // State is here in parent

    Column {
        SearchBar(
            query = searchQuery,
            onQueryChange = { searchQuery = it } // Pass state down
        )
        SearchResults(query = searchQuery) // Pass state down
    }
}

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    TextField(value = query, onValueChange = onQueryChange)
}
```

#### Level 3: ViewModel State (survives configuration changes)
Use `ViewModel` for state that should persist across configuration changes (like screen rotation).

```kotlin
// ViewModel
class CounterViewModel : ViewModel() {
    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count.asStateFlow()

    fun increment() { _count.value++ }
}

// Composable
@Composable
fun CounterScreen(viewModel: CounterViewModel = viewModel()) {
    val count by viewModel.count.collectAsState()

    Column {
        Text("Count: $count")
        Button(onClick = { viewModel.increment() }) {
            Text("Increment")
        }
    }
}
```

### The Golden Rule of State Management in Compose
> **State should flow down, events should flow up.**

- **State flows down**: Parent passes state to child composables
- **Events flow up**: Child composables notify parents via callback lambdas

---

## 8. Stateful vs Stateless Composable

### Stateful Composable
A composable that **owns and manages its own state** internally. It creates and holds the state inside itself.

```kotlin
// STATEFUL — owns its state internally
@Composable
fun StatefulCounter() {
    var count by remember { mutableStateOf(0) } // State is INSIDE this composable

    Column {
        Text("Count: $count")
        Button(onClick = { count++ }) { Text("Increment") }
    }
}
```

**When to use Stateful?**
- When the state is purely UI-related and doesn't need to be shared
- For simple local interactions like expanding/collapsing

**Downsides:**
- Harder to test (can't pass in state from outside)
- Can't be reused with different initial states
- Not reusable in different contexts

### Stateless Composable
A composable that **does NOT own any state**. It receives everything it needs via parameters (state + callbacks).

```kotlin
// STATELESS — doesn't own state, receives everything from outside
@Composable
fun StatelessCounter(
    count: Int,           // State passed IN
    onIncrement: () -> Unit  // Event passed OUT via callback
) {
    Column {
        Text("Count: $count")
        Button(onClick = onIncrement) { Text("Increment") }
    }
}
```

**Calling Stateless from Stateful:**
```kotlin
@Composable
fun StatefulCounterWrapper() {
    var count by remember { mutableStateOf(0) }

    StatelessCounter(
        count = count,
        onIncrement = { count++ }
    )
}
```

### Comparison Table

| Aspect | Stateful | Stateless |
|---|---|---|
| **State ownership** | Owns state internally | Receives state as parameter |
| **Testability** | Harder (state hidden) | Easy (pass any state) |
| **Reusability** | Limited | High |
| **Composability** | Less flexible | Very flexible |
| **Use case** | Local UI state | Shared/reusable components |

### Best Practice
> **Prefer Stateless composables for reusable components**. Use State Hoisting to push state up to the caller. Only the top-level composables or ViewModel-connected composables should be stateful.

---

## 9. What are Side Effects?

### Definition
A **side effect** in Compose is any operation that **affects state or behavior outside the scope of a composable function**. Since composables can recompose many times, you need special APIs to handle side effects **safely and predictably**.

### Why do we need side effect APIs?
Composable functions should ideally be **pure functions** — no side effects. But real apps need to:
- Make network calls
- Start/stop background work
- Log analytics
- Show Snackbars
- Subscribe to events

If you do these directly in a composable body, they'll run on **every recomposition**, causing bugs.

### The Side Effect APIs in Compose

#### 1. `LaunchedEffect` — Run a coroutine when key changes
```kotlin
@Composable
fun UserScreen(userId: String) {
    var user by remember { mutableStateOf<User?>(null) }

    // This coroutine launches when userId changes, and cancels+relaunches if userId changes again
    LaunchedEffect(key1 = userId) {
        user = fetchUser(userId) // suspend function
    }

    user?.let { Text("Hello, ${it.name}") } ?: Text("Loading...")
}
```

#### 2. `DisposableEffect` — Cleanup when composable leaves
```kotlin
@Composable
fun LocationTracker(locationManager: LocationManager) {
    DisposableEffect(locationManager) {
        val listener = LocationListener { /* update location */ }
        locationManager.addListener(listener)

        onDispose {
            locationManager.removeListener(listener) // Cleanup!
        }
    }
}
```

#### 3. `SideEffect` — Sync Compose state with non-Compose code
Runs on **every successful recomposition**.
```kotlin
@Composable
fun AnalyticsTracker(screenName: String) {
    SideEffect {
        // This runs after every successful recomposition
        analytics.trackScreen(screenName)
    }
}
```

#### 4. `rememberCoroutineScope` — Launch coroutines from event handlers
```kotlin
@Composable
fun SnackbarExample(scaffoldState: ScaffoldState) {
    val scope = rememberCoroutineScope()

    Button(onClick = {
        scope.launch {
            scaffoldState.snackbarHostState.showSnackbar("Hello!")
        }
    }) {
        Text("Show Snackbar")
    }
}
```

#### 5. `produceState` — Convert non-Compose state to Compose state
```kotlin
@Composable
fun loadUser(userId: String): State<User?> = produceState<User?>(initialValue = null, userId) {
    value = userRepository.fetchUser(userId)
}
```

---

## 10. Difference between LaunchedEffect and DisposableEffect

Both are side effect APIs, but they serve different purposes.

### `LaunchedEffect`
- **Purpose**: Launch a **coroutine** tied to the composable's lifecycle
- **Use when**: You need to do async work (network calls, delays, animations)
- **Key behavior**: Launches on enter, cancels on leave, relaunches when key changes
- **Has cleanup?**: No (but coroutine is cancelled automatically)

```kotlin
@Composable
fun TimerScreen() {
    var timeLeft by remember { mutableStateOf(60) }

    LaunchedEffect(key1 = Unit) { // key = Unit means run once on first composition
        while (timeLeft > 0) {
            delay(1000) // suspend — waits 1 second
            timeLeft--
        }
    }

    Text("Time left: $timeLeft seconds")
}
```

```kotlin
// Relaunches when userId changes
LaunchedEffect(key1 = userId) {
    val result = api.fetchUser(userId)
    updateState(result)
}
```

### `DisposableEffect`
- **Purpose**: Register/unregister listeners, observers, or callbacks
- **Use when**: You need **cleanup** logic when the composable leaves composition
- **Key behavior**: Runs setup on enter, runs `onDispose` block on leave or key change
- **Has cleanup?**: YES — mandatory `onDispose { }` block

```kotlin
@Composable
fun LifecycleObserverExample(lifecycleOwner: LifecycleOwner = LocalLifecycleOwner.current) {
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> println("Resumed")
                Lifecycle.Event.ON_PAUSE  -> println("Paused")
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer) // Cleanup!
        }
    }
}
```

### Key Comparison Table

| Feature | `LaunchedEffect` | `DisposableEffect` |
|---|---|---|
| **Type of work** | Coroutine / async work | Listener / callback registration |
| **Cleanup** | Coroutine auto-cancelled | Manual `onDispose { }` block |
| **Use case** | API calls, timers, animations | Lifecycle observers, event listeners |
| **Kotlin coroutines** | Yes | No (but can use scope inside) |
| **Mandatory cleanup** | No | Yes (`onDispose` required) |

### Example Side by Side
```kotlin
// LaunchedEffect: Fetch data when screen opens
LaunchedEffect(Unit) {
    val data = repository.fetchData()
    updateUI(data)
}

// DisposableEffect: Register a broadcast receiver
DisposableEffect(Unit) {
    val receiver = MyBroadcastReceiver()
    context.registerReceiver(receiver, IntentFilter("MY_ACTION"))

    onDispose {
        context.unregisterReceiver(receiver)
    }
}
```

---

## 11. rememberCoroutineScope and its Use Cases

### What is `rememberCoroutineScope`?
`rememberCoroutineScope` gives you a **CoroutineScope** that is tied to the composable's lifecycle. The scope is cancelled when the composable **leaves the composition**.

It is used when you need to launch a coroutine **in response to a user event** (like a button click), not automatically on composition.

### Why not use `LaunchedEffect` for button clicks?
`LaunchedEffect` runs **automatically** based on keys. For user-driven actions (clicks), you need to trigger coroutines manually — that's where `rememberCoroutineScope` shines.

### Syntax
```kotlin
val scope = rememberCoroutineScope()
```

### Use Case 1: Showing a Snackbar on button click
```kotlin
@Composable
fun SnackbarDemo() {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Button(
            modifier = Modifier.padding(padding),
            onClick = {
                // User clicked — launch coroutine in response
                scope.launch {
                    snackbarHostState.showSnackbar("Button was clicked!")
                }
            }
        ) {
            Text("Show Snackbar")
        }
    }
}
```

### Use Case 2: Submit a form and show result
```kotlin
@Composable
fun LoginScreen(viewModel: LoginViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column {
        TextField(value = email, onValueChange = { email = it }, label = { Text("Email") })
        TextField(value = password, onValueChange = { password = it }, label = { Text("Password") })

        Button(onClick = {
            scope.launch {
                viewModel.login(email, password) // Suspend function
            }
        }) {
            Text("Login")
        }
    }
}
```

### Use Case 3: Scroll to position on button click
```kotlin
@Composable
fun ScrollExample() {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val items = (1..100).toList()

    Column {
        Button(onClick = {
            scope.launch {
                listState.animateScrollToItem(0) // Scroll to top
            }
        }) {
            Text("Scroll to Top")
        }

        LazyColumn(state = listState) {
            items(items) { item ->
                Text("Item $item", modifier = Modifier.padding(8.dp))
            }
        }
    }
}
```

### Key Rule
> Use `rememberCoroutineScope` when you need to **manually trigger a coroutine from an event handler** (like onClick). Use `LaunchedEffect` when you need to **automatically launch work when state changes or on composition**.

---

## 12. How to Observe Flows and LiveData in Compose UI?

### Observing `StateFlow` / `Flow`

#### `collectAsState()` — for StateFlow
This is the most common way to observe a `StateFlow` in Compose.

```kotlin
// ViewModel
class UserViewModel : ViewModel() {
    private val _userName = MutableStateFlow("Loading...")
    val userName: StateFlow<String> = _userName.asStateFlow()

    init {
        viewModelScope.launch {
            val name = repository.fetchName()
            _userName.value = name
        }
    }
}

// Composable
@Composable
fun UserScreen(viewModel: UserViewModel = viewModel()) {
    val userName by viewModel.userName.collectAsState()
    // ^ Automatically recomposes when userName changes

    Text("Hello, $userName!")
}
```

#### `collectAsStateWithLifecycle()` — lifecycle-aware collection (Recommended)
This is the **recommended** approach because it stops collecting when the lifecycle is paused (saves battery/resources).

```kotlin
// Add dependency: androidx.lifecycle:lifecycle-runtime-compose
@Composable
fun UserScreen(viewModel: UserViewModel = viewModel()) {
    val userName by viewModel.userName.collectAsStateWithLifecycle()

    Text("Hello, $userName!")
}
```

#### Observing a regular `Flow` (cold flow)
```kotlin
// ViewModel
val numberStream: Flow<Int> = flow {
    var i = 0
    while (true) {
        emit(i++)
        delay(1000)
    }
}

// Composable
@Composable
fun NumberStream(viewModel: MyViewModel = viewModel()) {
    val number by viewModel.numberStream.collectAsState(initial = 0)
    Text("Current number: $number")
}
```

### Observing `LiveData`

#### `observeAsState()` — for LiveData
```kotlin
// Add dependency: androidx.compose.runtime:runtime-livedata
import androidx.compose.runtime.livedata.observeAsState

// ViewModel
class MyViewModel : ViewModel() {
    val message = MutableLiveData("Hello from LiveData!")
}

// Composable
@Composable
fun LiveDataExample(viewModel: MyViewModel = viewModel()) {
    val message by viewModel.message.observeAsState(initial = "Loading...")
    // ^ Automatically recomposes when LiveData changes

    Text(message)
}
```

### Comparison

| Data Source | Extension | Notes |
|---|---|---|
| `StateFlow` | `.collectAsState()` | Common, always collecting |
| `StateFlow` | `.collectAsStateWithLifecycle()` | **Recommended**, lifecycle-aware |
| `Flow` (cold) | `.collectAsState(initial = ...)` | Needs initial value |
| `LiveData` | `.observeAsState(initial = ...)` | Needs `runtime-livedata` dependency |

---

## 13. Handling Asynchronous Operations in Jetpack Compose

Jetpack Compose itself is synchronous — composable functions run on the main thread. Async operations (network, database, file I/O) must be handled carefully.

### Approach 1: Using ViewModel + Coroutines (Recommended)
This is the **best practice** for most cases.

```kotlin
// ViewModel handles async work
class ProductViewModel : ViewModel() {
    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadProducts() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _products.value = repository.getProducts()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
}

// Composable observes state
@Composable
fun ProductScreen(viewModel: ProductViewModel = viewModel()) {
    val products by viewModel.products.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadProducts()
    }

    when {
        isLoading -> CircularProgressIndicator()
        error != null -> Text("Error: $error", color = Color.Red)
        else -> LazyColumn {
            items(products) { product ->
                Text(product.name)
            }
        }
    }
}
```

### Approach 2: Using `LaunchedEffect` for local async work
```kotlin
@Composable
fun DataFetcher(itemId: String) {
    var data by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(itemId) {
        isLoading = true
        data = withContext(Dispatchers.IO) {
            repository.fetchData(itemId)
        }
        isLoading = false
    }

    if (isLoading) CircularProgressIndicator()
    else data?.let { Text(it) }
}
```

### Approach 3: Using `produceState`
```kotlin
@Composable
fun rememberUserData(userId: String): State<Result<User>> = produceState(
    initialValue = Result.Loading,
    key1 = userId
) {
    value = try {
        Result.Success(repository.getUser(userId))
    } catch (e: Exception) {
        Result.Error(e)
    }
}

@Composable
fun UserProfile(userId: String) {
    val userState by rememberUserData(userId)

    when (val state = userState) {
        is Result.Loading -> CircularProgressIndicator()
        is Result.Success -> Text(state.data.name)
        is Result.Error -> Text("Error: ${state.exception.message}")
    }
}
```

### Golden Rules
1. **Never block the main thread** inside a composable
2. **Use ViewModel** for app-level async work that needs to survive recomposition
3. **Use `LaunchedEffect`** for composable-scoped async work
4. Always handle loading and error states

---

## 14. Converting Non-Compose State into Compose State

Sometimes you have state from non-Compose sources (callbacks, listeners, RxJava, etc.) that you need to use in Compose. There are APIs to bridge this gap.

### Method 1: `produceState` — Convert any async data source
`produceState` launches a coroutine and lets you update the Compose `State` from inside it.

```kotlin
// Converting a callback-based API to Compose state
@Composable
fun rememberNetworkStatus(): State<Boolean> = produceState(initialValue = true) {
    val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) { value = true }
        override fun onLost(network: Network) { value = false }
    }

    connectivityManager.registerDefaultNetworkCallback(networkCallback)

    awaitDispose {
        connectivityManager.unregisterNetworkCallback(networkCallback)
    }
}

@Composable
fun NetworkStatusBanner() {
    val isOnline by rememberNetworkStatus()

    if (!isOnline) {
        Text("No internet connection", color = Color.Red, modifier = Modifier.background(Color.Yellow))
    }
}
```

### Method 2: `snapshotFlow` — Convert Compose State to Flow
Goes the other direction — converts a Compose state into a Flow so you can use Flow operators.

```kotlin
@Composable
fun SearchScreen() {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf(emptyList<String>()) }

    // Convert compose state (query) to a Flow, then debounce it
    LaunchedEffect(Unit) {
        snapshotFlow { query }
            .debounce(300) // Wait 300ms after user stops typing
            .filter { it.length > 2 }
            .distinctUntilChanged()
            .collect { searchQuery ->
                results = repository.search(searchQuery)
            }
    }

    Column {
        TextField(value = query, onValueChange = { query = it }, label = { Text("Search") })
        results.forEach { Text(it) }
    }
}
```

### Method 3: `mutableStateOf` with manual update in callback
```kotlin
@Composable
fun SensorDataDisplay() {
    var temperature by remember { mutableStateOf(0f) }

    DisposableEffect(Unit) {
        val listener = TemperatureSensor.Listener { temp ->
            temperature = temp // Update Compose state from callback
        }
        TemperatureSensor.register(listener)

        onDispose { TemperatureSensor.unregister(listener) }
    }

    Text("Temperature: $temperature°C")
}
```

---

## 15. Explain derivedStateOf

### What is `derivedStateOf`?
`derivedStateOf` is used to create a state that is **computed/derived from other states**. It avoids unnecessary recompositions by only recomputing and triggering recomposition when the **result** actually changes, not every time the input state changes.

### The Problem Without `derivedStateOf`
```kotlin
// WRONG APPROACH — causes excessive recomposition
@Composable
fun TodoList() {
    val todos = remember { mutableStateListOf<String>() }
    val hasTodos = todos.isNotEmpty() // This runs on EVERY recomposition!
    // Even if hasTodos result doesn't change (still true), it still recomposes everything

    if (hasTodos) {
        Text("You have ${todos.size} todos")
    }
}
```

### The Solution With `derivedStateOf`
```kotlin
// CORRECT APPROACH
@Composable
fun TodoList() {
    val todos = remember { mutableStateListOf<String>() }

    val hasTodos by remember { derivedStateOf { todos.isNotEmpty() } }
    // ^ Only recomposes dependents when hasTodos actually changes (false -> true, or true -> false)
    // If you add 5 items, it only triggers recomposition once (when first item is added)

    if (hasTodos) {
        Text("You have ${todos.size} todos")
    }
}
```

### Real-World Example — Show "Scroll to Top" button
```kotlin
@Composable
fun ArticleScreen() {
    val listState = rememberLazyListState()

    // Only recomposes when the result of (firstVisibleItemIndex > 0) changes
    // i.e., when user scrolls past first item or comes back to it
    val showScrollToTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 }
    }

    Box {
        LazyColumn(state = listState) {
            items(100) { index ->
                Text("Article paragraph $index", modifier = Modifier.padding(8.dp))
            }
        }

        if (showScrollToTop) {
            FloatingActionButton(
                onClick = { /* scroll to top */ },
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Scroll to top")
            }
        }
    }
}
```

Without `derivedStateOf`, every single scroll pixel would cause the entire composable to recompose because `listState` changes constantly. With `derivedStateOf`, only the actual transition (below first item ↔ above first item) triggers recomposition.

### When to use `derivedStateOf`
- When computation depends on frequently-changing state (scroll position, text input)
- When the derived result changes much less frequently than the input
- When the computation itself is expensive

---

## 16. Explain rememberUpdatedState

### What is `rememberUpdatedState`?
`rememberUpdatedState` is used when you want a **long-running side effect** (like `LaunchedEffect` with `key = Unit`) to always use the **latest version of a value or lambda**, without restarting the effect when that value changes.

### The Problem Without `rememberUpdatedState`

Imagine you have a splash screen timer that calls an `onTimeout` lambda after 5 seconds:

```kotlin
// WRONG — might call the OLD onTimeout if it changes during the 5-second wait
@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    LaunchedEffect(Unit) { // Won't restart when onTimeout changes
        delay(5000)
        onTimeout() // This captures the onTimeout from when effect FIRST launched!
    }
}
```

If `onTimeout` changes (e.g., it's a new lambda on recomposition), the `LaunchedEffect` still has a reference to the **old** lambda.

### The Solution With `rememberUpdatedState`

```kotlin
// CORRECT — always uses the latest onTimeout
@Composable
fun SplashScreen(onTimeout: () -> Unit) {
    val currentOnTimeout by rememberUpdatedState(onTimeout)
    // ^ Whenever onTimeout changes, currentOnTimeout is updated to the latest version
    // but the LaunchedEffect does NOT restart

    LaunchedEffect(Unit) { // Effect runs only once
        delay(5000)
        currentOnTimeout() // Always calls the LATEST onTimeout
    }

    // Show splash screen UI
    Box(modifier = Modifier.fillMaxSize()) {
        Text("Welcome!", modifier = Modifier.align(Alignment.Center))
    }
}
```

### Another Example — Event listener that shouldn't restart

```kotlin
@Composable
fun UserActivityTracker(onUserActive: (Long) -> Unit) {
    val latestCallback by rememberUpdatedState(onUserActive)

    DisposableEffect(Unit) {
        val tracker = ActivityTracker { timestamp ->
            latestCallback(timestamp) // Always uses latest callback
        }
        tracker.start()

        onDispose { tracker.stop() }
    }
}
```

### When to use `rememberUpdatedState`
- When you have a `LaunchedEffect(Unit)` (runs once) or long-lived effect
- But you want it to reference the **latest version** of a lambda/value
- Without restarting the entire effect

---

## 17. Difference between remember and rememberSaveable

### `remember`
Stores a value in memory **across recompositions** but **loses the value** when the composable is removed from composition (e.g., navigation, screen rotation).

```kotlin
@Composable
fun CounterWithRemember() {
    var count by remember { mutableStateOf(0) }
    // ⚠️ count resets to 0 on screen rotation!

    Column {
        Text("Count: $count")
        Button(onClick = { count++ }) { Text("Increment") }
    }
}
```

### `rememberSaveable`
Stores a value **across recompositions AND across configuration changes** (screen rotation, system-initiated process death). It saves state to the **Bundle** (same mechanism as `onSaveInstanceState`).

```kotlin
@Composable
fun CounterWithRememberSaveable() {
    var count by rememberSaveable { mutableStateOf(0) }
    // ✅ count survives screen rotation!

    Column {
        Text("Count: $count")
        Button(onClick = { count++ }) { Text("Increment") }
    }
}
```

### What types can `rememberSaveable` save automatically?
Types that can be stored in a Bundle:
- `Int`, `Long`, `Float`, `Double`, `Boolean`, `String`
- `Parcelable` objects
- Serializable objects

### Saving custom/complex types with `Saver`
For types not supported by Bundle, you provide a custom `Saver`:

```kotlin
data class Point(val x: Int, val y: Int)

val PointSaver = run {
    val xKey = "x"
    val yKey = "y"
    mapSaver(
        save = { mapOf(xKey to it.x, yKey to it.y) },
        restore = { Point(it[xKey] as Int, it[yKey] as Int) }
    )
}

@Composable
fun PointExample() {
    var point by rememberSaveable(stateSaver = PointSaver) {
        mutableStateOf(Point(0, 0))
    }
    Text("Point: (${point.x}, ${point.y})")
}
```

### Comparison Table

| Feature | `remember` | `rememberSaveable` |
|---|---|---|
| Survives recomposition | ✅ Yes | ✅ Yes |
| Survives screen rotation | ❌ No | ✅ Yes |
| Survives process death | ❌ No | ✅ Yes (Bundle) |
| Storage | In-memory | Bundle (saved state) |
| Custom types | Any type | Need Saver for non-Bundle types |
| Use case | Temp UI state | State user shouldn't lose |

### When to use which?
- `remember` → for temporary UI state (animation values, focus state, scroll position that resets are okay)
- `rememberSaveable` → for state the user explicitly set (text input, toggle selection, form data)

---

## 18. Lifecycle of a Composable in Jetpack Compose

### The Three Events
A composable has three lifecycle events:
1. **Enter Composition** — the composable is created and appears in the UI tree
2. **Recomposition** — the composable re-runs due to state changes (can happen many times)
3. **Leave Composition** — the composable is removed from the UI tree

```
┌─────────────────────────────────────────────────────┐
│                  Composable Lifecycle                │
│                                                      │
│  [Enter Composition]                                 │
│         │                                            │
│         ▼                                            │
│  [Recomposition] ←─ state changes ─→ [Recomposition]│
│         │                                            │
│         ▼                                            │
│  [Leave Composition]                                 │
└─────────────────────────────────────────────────────┘
```

### How Side Effect APIs Map to Lifecycle

| Lifecycle Event | API | When it runs |
|---|---|---|
| Enter Composition | `LaunchedEffect` | Runs when composable enters |
| Enter Composition | `DisposableEffect` | Runs when composable enters |
| Every recomposition | `SideEffect` | After each successful recomposition |
| Leave Composition | `DisposableEffect { onDispose }` | When composable leaves |
| Leave Composition | `LaunchedEffect` cancels | Coroutine is automatically cancelled |

### Code Example Demonstrating All Events
```kotlin
@Composable
fun LifecycleDemoComposable(id: String) {
    // Enters and Leaves with the composable
    LaunchedEffect(key1 = id) {
        println("Entered composition or id changed: $id")
        // This coroutine is cancelled when composable leaves
    }

    DisposableEffect(key1 = id) {
        println("DisposableEffect started for: $id")

        onDispose {
            println("Left composition for: $id") // Cleanup
        }
    }

    SideEffect {
        // Runs after EVERY successful recomposition
        println("Recomposed!")
    }

    Text("Composable: $id")
}
```

### Understanding Composition Keys
Every composable in the tree is identified by its **call site** (where it appears in code) and optionally by a **key**. Compose uses this to determine if a composable is the same one across recompositions.

```kotlin
@Composable
fun ItemList(items: List<String>) {
    items.forEach { item ->
        key(item) { // Explicit key — tells Compose these are unique composables
            ItemRow(item)
        }
    }
}
```

---

## 19. Handling Lifecycle Events in Compose Functions

### Using `LocalLifecycleOwner` and `DisposableEffect`

This is the standard way to observe Android lifecycle events (ON_CREATE, ON_START, ON_RESUME, ON_PAUSE, ON_STOP, ON_DESTROY) from within a composable.

```kotlin
@Composable
fun LifecycleAwareComposable(
    onResume: () -> Unit = {},
    onPause: () -> Unit = {}
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    // Use rememberUpdatedState to always use latest callbacks
    val currentOnResume by rememberUpdatedState(onResume)
    val currentOnPause by rememberUpdatedState(onPause)

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> currentOnResume()
                Lifecycle.Event.ON_PAUSE  -> currentOnPause()
                else -> {}
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}

// Usage
@Composable
fun VideoPlayerScreen() {
    val player = remember { VideoPlayer() }

    LifecycleAwareComposable(
        onResume = { player.play() },
        onPause  = { player.pause() }
    )

    // Player UI...
}
```

### Creating a Reusable Lifecycle Observer Composable

```kotlin
@Composable
fun OnLifecycleEvent(onEvent: (owner: LifecycleOwner, event: Lifecycle.Event) -> Unit) {
    val eventHandler by rememberUpdatedState(onEvent)
    val lifecycleOwner = rememberUpdatedState(LocalLifecycleOwner.current)

    DisposableEffect(lifecycleOwner) {
        val lifecycle = lifecycleOwner.value.lifecycle
        val observer = LifecycleEventObserver { owner, event ->
            eventHandler(owner, event)
        }

        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
}

// Usage
@Composable
fun MyScreen() {
    OnLifecycleEvent { owner, event ->
        when (event) {
            Lifecycle.Event.ON_RESUME -> println("Screen Resumed")
            Lifecycle.Event.ON_STOP   -> println("Screen Stopped")
            else -> {}
        }
    }
}
```

---

## 20. Best Practices for Performance Optimization in Jetpack Compose

### 1. Use `derivedStateOf` for derived computations
Already covered in detail — prevents excessive recomposition when input changes faster than output.

### 2. Use `key()` in `LazyColumn`/`LazyRow`
Helps Compose identify items uniquely and avoid unnecessary recomposition.
```kotlin
LazyColumn {
    items(
        items = products,
        key = { product -> product.id } // Stable key!
    ) { product ->
        ProductCard(product)
    }
}
```

### 3. Make Lambdas Stable
Lambdas created inline can cause recomposition. Use `remember` for lambdas if needed.
```kotlin
// WRONG: New lambda on every recomposition
LazyColumn {
    items(products) { product ->
        ProductCard(
            product = product,
            onClick = { viewModel.select(product) } // New lambda each time!
        )
    }
}

// BETTER: Use key-based approach or remember the lambda
@Composable
fun ProductList(products: List<Product>, onSelect: (Product) -> Unit) {
    LazyColumn {
        items(products, key = { it.id }) { product ->
            val onClick = remember(product.id) { { onSelect(product) } }
            ProductCard(product = product, onClick = onClick)
        }
    }
}
```

### 4. Avoid Reading State in Outer Scope When Possible
Move state reads as close as possible to where they're used.
```kotlin
// WRONG: Entire Column recomposes on every scroll
@Composable
fun BadExample() {
    val scrollState = rememberScrollState()
    val color = if (scrollState.value > 100) Color.Red else Color.White
    // ^ Reading scrollState here means the whole Column recomposes on scroll!
    Column(modifier = Modifier.background(color)) {
        ExpensiveContent() // This also recomposes on every scroll scroll!
    }
}

// BETTER: Only the Box recomposes
@Composable
fun GoodExample() {
    val scrollState = rememberScrollState()
    Column {
        Box(modifier = Modifier.background(
            // Lambda defers reading — Box recomposes, not Column
            color = if (scrollState.value > 100) Color.Red else Color.White
        )) { }
        ExpensiveContent() // Does NOT recompose on scroll!
    }
}
```

### 5. Use `@Stable` and `@Immutable` Annotations
Help Compose know that a class won't change unexpectedly, enabling smart skipping.
```kotlin
@Immutable // Compose can safely skip recomposing if this instance is the same
data class User(val id: String, val name: String, val email: String)

@Stable // Compose knows changes will be notified via state
class UserState(name: String) {
    var name by mutableStateOf(name)
}
```

### 6. Use `LazyColumn` / `LazyRow` for Long Lists
Never use a regular `Column` with `forEach` for large lists.
```kotlin
// WRONG for large lists
Column {
    items.forEach { item -> ItemCard(item) } // All items composed at once!
}

// CORRECT
LazyColumn {
    items(items, key = { it.id }) { item -> ItemCard(item) } // Only visible items!
}
```

### 7. Avoid Heavy Work in Composable Bodies
Composable bodies run on the main thread during recomposition.
```kotlin
// WRONG
@Composable
fun BadScreen() {
    val data = loadFromDatabase() // Blocks main thread! Runs on every recomposition!
    Text(data)
}

// CORRECT
@Composable
fun GoodScreen(viewModel: MyViewModel = viewModel()) {
    val data by viewModel.data.collectAsState()
    Text(data ?: "Loading...")
}
```

### 8. Use `remember` Correctly
Cache expensive calculations with `remember`.
```kotlin
@Composable
fun FilteredList(items: List<Item>, searchQuery: String) {
    // Filtered result is remembered and only recalculated when inputs change
    val filteredItems = remember(items, searchQuery) {
        items.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    LazyColumn {
        items(filteredItems, key = { it.id }) { item ->
            Text(item.name)
        }
    }
}
```

---

## 21. Using Jetpack Compose and Android View Together

Yes, you absolutely can use both in the same app! Google provides interoperability APIs for this.

### Embedding Android Views in Compose: `AndroidView`

Use `AndroidView` composable to include traditional Android Views inside Compose.

```kotlin
@Composable
fun WebViewExample(url: String) {
    AndroidView(
        factory = { context ->
            // Create the View here — called only once
            WebView(context).apply {
                settings.javaScriptEnabled = true
                loadUrl(url)
            }
        },
        update = { webView ->
            // Called on recomposition — update the view
            webView.loadUrl(url)
        },
        modifier = Modifier.fillMaxSize()
    )
}
```

### Another Example: Using `MapView` (Google Maps)
```kotlin
@Composable
fun MapViewComposable() {
    val context = LocalContext.current
    val mapView = remember { MapView(context) }

    AndroidView(
        factory = { mapView },
        modifier = Modifier.fillMaxSize()
    )

    // Manage MapView lifecycle with DisposableEffect
    DisposableEffect(Unit) {
        mapView.onStart()
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }
}
```

### Embedding Compose in Android Views: `ComposeView`

Use `ComposeView` to include Compose UI inside traditional XML layouts or Fragments.

**In XML:**
```xml
<LinearLayout ...>
    <TextView android:id="@+id/title" ... />

    <!-- Compose UI embedded here -->
    <androidx.compose.ui.platform.ComposeView
        android:id="@+id/composeView"
        android:layout_width="match_parent"
        android:layout_height="wrap_content" />
</LinearLayout>
```

**In Fragment/Activity:**
```kotlin
class MyFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_my, container, false)

        view.findViewById<ComposeView>(R.id.composeView).setContent {
            MaterialTheme {
                // Compose UI here!
                ProductCard(product = sampleProduct)
            }
        }

        return view
    }
}
```

### Strategy for Migrating from Views to Compose
Google recommends an **incremental migration** approach:
1. Wrap existing screens with `ComposeView`
2. Convert screens one by one, starting with simpler ones
3. Share ViewModels and business logic (no need to change)
4. Eventually phase out all XML layouts

---

## 22. What is State Hoisting?

### Definition
**State Hoisting** is a pattern where you **move (hoist) state upward** from a child composable to its parent. The child becomes stateless — it just receives state and events via parameters.

The pattern follows: **"State flows down, events flow up."**

### Why Hoist State?
1. **Reusability** — a stateless composable can be reused anywhere with any state
2. **Testability** — easy to test by providing different state values
3. **Single Source of Truth** — state lives in one place
4. **Shareability** — multiple composables can share the same state

### Before State Hoisting (Stateful — not reusable)
```kotlin
@Composable
fun EmailInput() {
    var email by remember { mutableStateOf("") } // State lives INSIDE

    TextField(
        value = email,
        onValueChange = { email = it },
        label = { Text("Email") }
    )
}
// Problem: You can't read the email value from outside!
// Problem: Can't validate the email in a parent composable!
```

### After State Hoisting (Stateless — reusable)
```kotlin
// Child is now STATELESS
@Composable
fun EmailInput(
    email: String,           // State passed IN (flows down)
    onEmailChange: (String) -> Unit // Event passed OUT (flows up)
) {
    TextField(
        value = email,
        onValueChange = onEmailChange,
        label = { Text("Email") }
    )
}

// Parent holds the state
@Composable
fun SignUpScreen() {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column {
        EmailInput(
            email = email,
            onEmailChange = { email = it } // Event from child, handled in parent
        )
        PasswordInput(
            password = password,
            onPasswordChange = { password = it }
        )
        Button(
            onClick = { submit(email, password) },
            enabled = email.isNotBlank() && password.length >= 6
        ) {
            Text("Sign Up")
        }
    }
}
```

Now the parent has access to both `email` and `password` and can validate and submit them.

### State Hoisting with ViewModel
For screens where state needs to survive rotation:
```kotlin
@Composable
fun ProfileScreen(viewModel: ProfileViewModel = viewModel()) {
    val name by viewModel.name.collectAsState()

    ProfileNameEditor(
        name = name,
        onNameChange = { viewModel.updateName(it) }
    )
}

@Composable
fun ProfileNameEditor(name: String, onNameChange: (String) -> Unit) {
    TextField(value = name, onValueChange = onNameChange)
}
```

---

## 23. Explain CompositionLocal

### What is `CompositionLocal`?
`CompositionLocal` is a way to **pass data implicitly** down the composition tree without having to pass it explicitly through every composable function's parameters.

Think of it like a "scoped global variable" that is automatically available to all composables in a subtree.

### The Problem Without CompositionLocal

Imagine you need to pass a `Theme` object to deeply nested composables:
```kotlin
// Without CompositionLocal — "prop drilling" problem
@Composable
fun Screen(theme: Theme) {
    Column(theme = theme) {
        Header(theme = theme) {
            Title(theme = theme) // Just needs the color, but receives entire theme!
        }
    }
}
```
Every composable must accept and pass `theme` even if they don't use it directly. This is called **prop drilling**.

### With CompositionLocal
```kotlin
// Define a CompositionLocal
val LocalAppTheme = compositionLocalOf<AppTheme> { AppTheme.Default }

// Provide a value at a certain level
@Composable
fun MyApp() {
    CompositionLocalProvider(LocalAppTheme provides DarkAppTheme) {
        // Everything inside this block can access LocalAppTheme
        Screen()
    }
}

// Consume it anywhere deep in the tree — no prop drilling!
@Composable
fun DeepNestedTitle() {
    val theme = LocalAppTheme.current // Access the current value
    Text("Title", color = theme.titleColor)
}
```

### Built-in CompositionLocals in Compose
Compose provides many pre-built `CompositionLocal` values:

```kotlin
val context = LocalContext.current              // Android Context
val lifecycle = LocalLifecycleOwner.current    // LifecycleOwner
val density = LocalDensity.current             // Screen density for dp/px conversion
val configuration = LocalConfiguration.current // Screen configuration
val navController = LocalNavController... (from NavHost)
```

### `compositionLocalOf` vs `staticCompositionLocalOf`

| Feature | `compositionLocalOf` | `staticCompositionLocalOf` |
|---|---|---|
| **Change behavior** | Only recomposes composables that *read* it | Recomposes **entire** subtree |
| **Use when** | Value changes frequently | Value rarely/never changes |
| **Example** | User preferences, theme | App-level context, managers |

```kotlin
// Changes rarely — use staticCompositionLocalOf
val LocalImageLoader = staticCompositionLocalOf<ImageLoader> {
    error("No ImageLoader provided")
}

// Changes more often (dark/light mode) — use compositionLocalOf
val LocalThemeMode = compositionLocalOf { ThemeMode.LIGHT }
```

### Custom CompositionLocal Example
```kotlin
// 1. Define
val LocalUserSession = compositionLocalOf<UserSession?> { null }

// 2. Provide (in your root composable or after login)
@Composable
fun AuthenticatedApp(userSession: UserSession) {
    CompositionLocalProvider(LocalUserSession provides userSession) {
        AppNavigation()
    }
}

// 3. Consume (anywhere in the app)
@Composable
fun ProfileHeader() {
    val session = LocalUserSession.current
    Text("Logged in as: ${session?.userName ?: "Guest"}")
}
```

---

## 24. Jetpack Compose Phases

Jetpack Compose renders UI in **three distinct phases** in order:

### Phase 1: Composition
- Compose runs your `@Composable` functions
- Builds a **UI tree** (also called the composition tree) of composable nodes
- Determines WHAT to show (but not where or how it looks yet)

```kotlin
@Composable
fun MyScreen() {
    Column { // Phase 1: "I am a Column"
        Text("Hello") // Phase 1: "I am a Text with 'Hello'"
        Button(onClick = {}) { // Phase 1: "I am a Button"
            Text("Click me") // Phase 1: "I am a Text with 'Click me'"
        }
    }
}
```

### Phase 2: Layout
- Compose **measures** each node (how big it wants to be)
- Then **places** each node (where it goes on screen)
- Runs in two sub-steps: Measure → Place
- Uses a single-pass measurement (unlike the View system which could measure multiple times)

### Phase 3: Drawing
- Compose actually **draws** each node onto the canvas
- Text is drawn, backgrounds are painted, borders are rendered

```
┌────────────────────────────────────────────────────────┐
│                   Compose Render Pipeline               │
│                                                        │
│  Phase 1: COMPOSITION                                  │
│  "What to show?" — Run composable functions            │
│  Output: UI Tree                                       │
│                  │                                     │
│                  ▼                                     │
│  Phase 2: LAYOUT                                       │
│  "Where to show?" — Measure & Place nodes              │
│  Output: Sized and positioned nodes                    │
│                  │                                     │
│                  ▼                                     │
│  Phase 3: DRAWING                                      │
│  "How to show?" — Draw to canvas                       │
│  Output: Pixels on screen                              │
└────────────────────────────────────────────────────────┘
```

### Why This Matters for Performance
Each phase reads state. If state only affects **drawing** (e.g., color), Compose can skip Composition and Layout and only re-run Drawing. This makes animations very efficient.

```kotlin
// This only triggers the Drawing phase on each animation frame (very efficient!)
val animatedAlpha by animateFloatAsState(targetValue = if (visible) 1f else 0f)

Box(modifier = Modifier.graphicsLayer { alpha = animatedAlpha }) {
    Text("Fading text")
}
```

### Modifier.drawBehind and Phase-Specific Work
```kotlin
// Modifier that defers reading to ONLY the Drawing phase
Box(
    modifier = Modifier.drawBehind {
        // This lambda runs ONLY in the Drawing phase
        // Reading state here won't trigger Composition or Layout
        drawCircle(color = backgroundColor, radius = size.minDimension / 2)
    }
)
```

---

## 25. The Role of Modifier in Jetpack Compose

### What is a Modifier?
A `Modifier` is a way to **decorate or add behavior** to a composable. It can change the composable's size, appearance, and behavior. Modifiers are applied in a **chain** and order matters.

Think of it like wrapping paper — you wrap a composable with layers of modifiers.

### Why Modifiers Instead of Parameters?
In the View system, you had hundreds of XML attributes (`android:padding`, `android:background`, `android:clickable`, etc.). In Compose, all of this is handled uniformly through `Modifier`.

### Common Modifier Functions

#### Size and Layout
```kotlin
Modifier
    .fillMaxSize()          // Fill the entire parent
    .fillMaxWidth()         // Fill parent width
    .fillMaxHeight()        // Fill parent height
    .width(200.dp)          // Fixed width
    .height(100.dp)         // Fixed height
    .size(50.dp)            // Width and height equal
    .wrapContentSize()      // Size wraps its content
    .padding(16.dp)         // Padding on all sides
    .padding(horizontal = 16.dp, vertical = 8.dp) // Directional padding
```

#### Appearance
```kotlin
Modifier
    .background(Color.Blue)
    .background(brush = Brush.horizontalGradient(listOf(Color.Red, Color.Blue)))
    .border(width = 2.dp, color = Color.Gray, shape = RoundedCornerShape(8.dp))
    .clip(RoundedCornerShape(12.dp))  // Clip to rounded corners
    .alpha(0.5f)                       // Transparency
    .shadow(elevation = 4.dp)
```

#### Interaction
```kotlin
Modifier
    .clickable { /* handle click */ }
    .combinedClickable(
        onClick = { /* single click */ },
        onLongClick = { /* long click */ }
    )
    .draggable(...)
    .scrollable(...)
```

#### Positioning
```kotlin
Modifier
    .offset(x = 10.dp, y = 20.dp)
    .align(Alignment.Center) // Inside Box
    .weight(1f)               // Inside Row/Column (like layout_weight)
```

### Modifier Order Matters!
```kotlin
// These produce DIFFERENT results!

// Example 1: Padding OUTSIDE clickable
// Click area = the content area (inside padding)
Text(
    "Click me",
    modifier = Modifier
        .padding(16.dp)       // Padding first
        .clickable { }        // Then clickable — padding NOT part of click area
)

// Example 2: Clickable OUTSIDE padding
// Click area = content + padding area
Text(
    "Click me",
    modifier = Modifier
        .clickable { }        // Clickable first
        .padding(16.dp)       // Then padding — padding IS part of click area
)
```

### Chaining Modifiers
```kotlin
@Composable
fun StyledCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .padding(16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, Color.LightGray, RoundedCornerShape(16.dp))
            .clickable { /* Handle click */ },
        contentAlignment = Alignment.Center
    ) {
        Text("Styled Card")
    }
}
```

### Creating Custom Modifiers
```kotlin
// Extension function on Modifier
fun Modifier.coloredShadow(
    color: Color,
    borderRadius: Dp = 0.dp,
    shadowRadius: Dp = 20.dp,
    offsetY: Dp = 0.dp,
    offsetX: Dp = 0.dp,
) = this.drawBehind {
    drawIntoCanvas { canvas ->
        val paint = Paint()
        // ... shadow drawing logic
    }
}

// Usage
Box(modifier = Modifier.coloredShadow(color = Color.Blue))
```

---

## 26. What are Semantics?

### Definition
**Semantics** in Jetpack Compose describe the **meaning of UI elements** to non-visual systems like:
- **Accessibility services** (TalkBack for visually impaired users)
- **UI Testing frameworks** (Compose test APIs)
- **Autofill**

Without semantics, TalkBack would just say "Button" when a user taps a button. With semantics, it can say "Submit button. Double tap to submit your form."

### How Semantics Work
Compose automatically generates semantic information from built-in composables. But you can also add or modify semantics manually.

### Built-in Semantics
Most composables have semantics automatically:
```kotlin
// Text has contentDescription automatically = its text
Text("Submit Form")

// Button has semantics from its content
Button(onClick = {}) {
    Text("Login") // TalkBack says "Login, button"
}
```

### Adding Custom Semantics with `Modifier.semantics`
```kotlin
@Composable
fun ProfileImage(userName: String, profileUrl: String) {
    AsyncImage(
        model = profileUrl,
        contentDescription = null, // Don't use default contentDescription
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .semantics {
                contentDescription = "Profile picture of $userName" // Explicit description
            }
    )
}
```

### Merging Semantics
```kotlin
// semantics(mergeDescendants = true) combines all descendants into one accessibility node
Row(
    modifier = Modifier
        .semantics(mergeDescendants = true) {} // TalkBack reads entire row as one unit
        .clickable { }
) {
    Icon(Icons.Default.Email, contentDescription = null) // Ignored (merged)
    Text("john@email.com") // Becomes the description
}
// TalkBack reads: "john@email.com. Double tap to activate."
```

### Semantics in Testing
Semantics are used to find composables in tests:
```kotlin
@Test
fun testLoginButton() {
    composeTestRule.setContent {
        LoginScreen()
    }

    // Find by semantics
    composeTestRule.onNodeWithText("Login").assertIsDisplayed()
    composeTestRule.onNodeWithContentDescription("Profile picture").assertIsDisplayed()
    composeTestRule.onNodeWithText("Submit").performClick()
}
```

### Common Semantic Properties
```kotlin
Modifier.semantics {
    contentDescription = "Close dialog button"
    role = Role.Button
    onClick(label = "dismiss") { /* action */ true }
    heading()                  // Mark as a section heading
    disabled()                 // Mark as disabled
    stateDescription = "Checked" // For toggle states
}
```

---

## 27. Handling User Input and Events in Jetpack Compose

### 1. Click Events
```kotlin
@Composable
fun ClickableCard() {
    Box(
        modifier = Modifier
            .size(200.dp)
            .background(Color.Blue)
            .clickable { println("Card clicked!") }
    ) {
        Text("Click me!", color = Color.White)
    }
}
```

### 2. Long Click, Double Click
```kotlin
Box(
    modifier = Modifier.combinedClickable(
        onClick = { println("Single click") },
        onLongClick = { println("Long click") },
        onDoubleClick = { println("Double click") }
    )
)
```

### 3. Text Input
```kotlin
@Composable
fun FormScreen() {
    var name by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                isError = it.isBlank()
            },
            label = { Text("Full Name") },
            isError = isError,
            supportingText = {
                if (isError) Text("Name cannot be empty", color = MaterialTheme.colorScheme.error)
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { /* hide keyboard and submit */ }
            ),
            singleLine = true
        )
    }
}
```

### 4. Gesture Detection
```kotlin
@Composable
fun DraggableBox() {
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    Box(
        modifier = Modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .size(100.dp)
            .background(Color.Red)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX += dragAmount.x
                    offsetY += dragAmount.y
                }
            }
    )
}
```

### 5. Keyboard Events
```kotlin
@Composable
fun KeyEventExample() {
    Box(
        modifier = Modifier
            .focusable()
            .onKeyEvent { keyEvent ->
                if (keyEvent.key == Key.Enter && keyEvent.type == KeyEventType.KeyDown) {
                    println("Enter pressed!")
                    true // Consumed
                } else {
                    false // Not consumed
                }
            }
    )
}
```

### 6. Focus Management
```kotlin
@Composable
fun FocusExample() {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    Column {
        OutlinedTextField(
            value = "",
            onValueChange = {},
            modifier = Modifier.focusRequester(focusRequester)
        )
        Button(onClick = { focusRequester.requestFocus() }) {
            Text("Focus TextField")
        }
        Button(onClick = { focusManager.clearFocus() }) {
            Text("Clear Focus")
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus() // Auto-focus on launch
    }
}
```

### 7. Swipe to Dismiss
```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDeleteItem(item: String, onDelete: () -> Unit) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = {
            if (it == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
            }
            true
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Red),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
            }
        }
    ) {
        Card { Text(item, modifier = Modifier.padding(16.dp)) }
    }
}
```

---

## 28. Handling Navigation in Jetpack Compose

### Setup
Add the dependency:
```gradle
implementation("androidx.navigation:navigation-compose:2.7.x")
```

### Basic Navigation Setup
```kotlin
// Define routes (use a sealed class for safety)
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Profile : Screen("profile/{userId}") {
        fun createRoute(userId: String) = "profile/$userId"
    }
    object Settings : Screen("settings")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Home.route) {

        composable(route = Screen.Home.route) {
            HomeScreen(
                onNavigateToProfile = { userId ->
                    navController.navigate(Screen.Profile.createRoute(userId))
                }
            )
        }

        composable(
            route = Screen.Profile.route,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            ProfileScreen(
                userId = userId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = Screen.Settings.route) {
            SettingsScreen()
        }
    }
}
```

### Navigation Between Screens
```kotlin
// Navigate to a route
navController.navigate(Screen.Profile.createRoute("user123"))

// Navigate and clear backstack (e.g., after login)
navController.navigate(Screen.Home.route) {
    popUpTo(Screen.Login.route) { inclusive = true }
}

// Go back
navController.popBackStack()

// Go back with result
navController.previousBackStackEntry
    ?.savedStateHandle
    ?.set("result", "some_value")
navController.popBackStack()
```

### Passing Data Between Screens
```kotlin
// String arguments (in route)
composable("profile/{userId}/{tabIndex}") { backStackEntry ->
    val userId = backStackEntry.arguments?.getString("userId") ?: ""
    val tabIndex = backStackEntry.arguments?.getInt("tabIndex") ?: 0
}

// Optional arguments (with default value)
composable(
    route = "search?query={query}",
    arguments = listOf(navArgument("query") {
        type = NavType.StringType
        defaultValue = ""
        nullable = true
    })
) { backStackEntry ->
    val query = backStackEntry.arguments?.getString("query") ?: ""
    SearchScreen(query = query)
}
```

### Bottom Navigation with Compose Navigation
```kotlin
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                val items = listOf(Screen.Home, Screen.Profile, Screen.Settings)
                items.forEach { screen ->
                    NavigationBarItem(
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.label) }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            // composable definitions...
        }
    }
}
```

---

## 29. Handling Orientation Changes in Jetpack Compose

### How Compose Handles Orientation Changes Automatically
Unlike the View system where you manually save/restore state in `onSaveInstanceState`, Compose handles this more gracefully.

### Method 1: `rememberSaveable` (Best for UI state)
Already covered in detail — it automatically saves and restores state across configuration changes.

```kotlin
@Composable
fun OrientationAwareForm() {
    var inputText by rememberSaveable { mutableStateOf("") }
    // ✅ inputText survives rotation!

    TextField(
        value = inputText,
        onValueChange = { inputText = it }
    )
}
```

### Method 2: ViewModel (Best for data/business state)
ViewModels survive configuration changes by design.

```kotlin
class FormViewModel : ViewModel() {
    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    fun updateEmail(value: String) { email = value }
    fun updatePassword(value: String) { password = value }
}

@Composable
fun LoginForm(viewModel: FormViewModel = viewModel()) {
    // State in ViewModel — survives ALL configuration changes
    Column {
        TextField(value = viewModel.email, onValueChange = { viewModel.updateEmail(it) })
        TextField(value = viewModel.password, onValueChange = { viewModel.updatePassword(it) })
    }
}
```

### Method 3: Detect Orientation and Adapt Layout
```kotlin
@Composable
fun AdaptiveScreen() {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {
        LandscapeLayout()
    } else {
        PortraitLayout()
    }
}

@Composable
fun LandscapeLayout() {
    Row { // Side by side in landscape
        FormSection(modifier = Modifier.weight(1f))
        PreviewSection(modifier = Modifier.weight(1f))
    }
}

@Composable
fun PortraitLayout() {
    Column { // Stacked in portrait
        FormSection()
        PreviewSection()
    }
}
```

### Method 4: WindowSizeClass (Adaptive layouts — Recommended for modern apps)
```kotlin
// Add dependency: androidx.compose.material3:material3-window-size-class
@Composable
fun AdaptiveApp(windowSizeClass: WindowSizeClass) {
    when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Compact -> {
            // Phone portrait — single pane
            SinglePaneLayout()
        }
        WindowWidthSizeClass.Medium -> {
            // Tablet portrait — two pane
            TwoPaneLayout()
        }
        WindowWidthSizeClass.Expanded -> {
            // Tablet landscape — full layout
            ExpandedLayout()
        }
    }
}
```

---

## 30. Unidirectional Data Flow in Jetpack Compose

### What is Unidirectional Data Flow (UDF)?
**Unidirectional Data Flow** means data flows in **one direction** only:
- **State flows downward** (from ViewModel/parent to composables)
- **Events flow upward** (from composables to ViewModel/parent)

This makes the app predictable, debuggable, and easier to test.

```
┌─────────────────────────────────────────────────┐
│              Unidirectional Data Flow            │
│                                                 │
│  ViewModel / State Holder                       │
│       │                    ▲                    │
│       │ State (flows down) │ Events (flow up)   │
│       ▼                    │                    │
│   Composable UI ──── User Actions ───►          │
│                                                 │
└─────────────────────────────────────────────────┘
```

### The Full Pattern

```kotlin
// ViewModel — Single Source of Truth
class ShoppingCartViewModel : ViewModel() {
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _totalPrice = MutableStateFlow(0.0)
    val totalPrice: StateFlow<Double> = _totalPrice.asStateFlow()

    // Events come IN as function calls
    fun addItem(item: CartItem) {
        _cartItems.update { currentList -> currentList + item }
        _totalPrice.value = _cartItems.value.sumOf { it.price * it.quantity }
    }

    fun removeItem(itemId: String) {
        _cartItems.update { currentList -> currentList.filter { it.id != itemId } }
        _totalPrice.value = _cartItems.value.sumOf { it.price * it.quantity }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _totalPrice.value = 0.0
    }
}

// Composable — Only displays state, sends events up
@Composable
fun ShoppingCartScreen(viewModel: ShoppingCartViewModel = viewModel()) {
    // State flows DOWN into the composable
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val totalPrice by viewModel.totalPrice.collectAsStateWithLifecycle()

    Column {
        Text("Total: $${"%.2f".format(totalPrice)}")

        LazyColumn {
            items(cartItems, key = { it.id }) { item ->
                CartItemRow(
                    item = item,
                    // Events flow UP via lambdas
                    onRemove = { viewModel.removeItem(item.id) }
                )
            }
        }

        Button(onClick = { viewModel.clearCart() }) {
            Text("Clear Cart")
        }
    }
}

// Leaf composable — purely stateless, just renders and sends events
@Composable
fun CartItemRow(
    item: CartItem,
    onRemove: () -> Unit  // Event callback (flows up)
) {
    Row(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Text(item.name, modifier = Modifier.weight(1f))
        Text("$${item.price}")
        IconButton(onClick = onRemove) {  // User action triggers event upward
            Icon(Icons.Default.Delete, contentDescription = "Remove")
        }
    }
}
```

### Benefits of UDF
1. **Predictable**: State always flows in one direction — no surprises
2. **Debuggable**: Easy to trace where state changes originate
3. **Testable**: Each layer is independent and can be tested separately
4. **Consistent**: UI always represents the current state

---

## 31. Creating Custom Layouts in Compose

### Why Custom Layouts?
Sometimes built-in layouts (Row, Column, Box) don't meet your needs. Custom layouts let you position and size children exactly as needed.

### Method 1: Using `Layout` Composable (Full Control)
`Layout` is the most powerful way to create custom layouts.

```kotlin
@Composable
fun CustomColumn(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        // Step 1: Measure all children
        val placeables = measurables.map { measurable ->
            measurable.measure(constraints)
        }

        // Step 2: Calculate total height
        val totalHeight = placeables.sumOf { it.height }
        val maxWidth = placeables.maxOf { it.width }

        // Step 3: Set the layout size
        layout(
            width = maxWidth,
            height = totalHeight.coerceIn(constraints.minHeight, constraints.maxHeight)
        ) {
            // Step 4: Place each child
            var yOffset = 0
            placeables.forEach { placeable ->
                placeable.placeRelative(x = 0, y = yOffset)
                yOffset += placeable.height
            }
        }
    }
}

// Usage
CustomColumn {
    Text("Item 1")
    Text("Item 2")
    Text("Item 3")
}
```

### Method 2: Staggered Grid Layout (Real-World Example)
```kotlin
@Composable
fun StaggeredGrid(
    modifier: Modifier = Modifier,
    rows: Int = 3,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        val rowWidths = IntArray(rows) { 0 }
        val rowHeights = IntArray(rows) { 0 }

        // Measure each child and assign to rows
        val placeables = measurables.mapIndexed { index, measurable ->
            val row = index % rows
            val placeable = measurable.measure(constraints)
            rowWidths[row] += placeable.width
            rowHeights[row] = maxOf(rowHeights[row], placeable.height)
            placeable
        }

        val width = rowWidths.maxOrNull()?.coerceIn(constraints.minWidth, constraints.maxWidth) ?: constraints.minWidth
        val height = rowHeights.sumOf { it }.coerceIn(constraints.minHeight, constraints.maxHeight)

        val rowYOffsets = IntArray(rows) { 0 }
        for (i in 1 until rows) {
            rowYOffsets[i] = rowYOffsets[i - 1] + rowHeights[i - 1]
        }

        layout(width, height) {
            val rowXOffsets = IntArray(rows) { 0 }
            placeables.forEachIndexed { index, placeable ->
                val row = index % rows
                placeable.placeRelative(
                    x = rowXOffsets[row],
                    y = rowYOffsets[row]
                )
                rowXOffsets[row] += placeable.width
            }
        }
    }
}
```

### Method 3: Using `SubcomposeLayout` (for dynamic measurements)
When a child's size depends on another child's measured size.

```kotlin
@Composable
fun SizeMatchingLayout(
    smallContent: @Composable () -> Unit,
    largeContent: @Composable (minSize: DpSize) -> Unit,
    modifier: Modifier = Modifier
) {
    SubcomposeLayout(modifier = modifier) { constraints ->
        // First, measure the small content to know its size
        val smallPlaceable = subcompose("small", smallContent)
            .map { it.measure(constraints) }
            .firstOrNull()

        val smallWidth = smallPlaceable?.width ?: 0
        val smallHeight = smallPlaceable?.height ?: 0

        // Now measure large content that knows the small content size
        val largePlaceable = subcompose("large") {
            largeContent(DpSize(smallWidth.toDp(), smallHeight.toDp()))
        }.map { it.measure(constraints) }.firstOrNull()

        layout(
            width = maxOf(smallWidth, largePlaceable?.width ?: 0),
            height = smallHeight + (largePlaceable?.height ?: 0)
        ) {
            smallPlaceable?.placeRelative(0, 0)
            largePlaceable?.placeRelative(0, smallHeight)
        }
    }
}
```

### Method 4: Custom Layout using `Modifier.layout`
For simpler per-composable layout modifications:

```kotlin
fun Modifier.firstBaselineToTop(firstBaselineToTop: Dp) = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)

    // Check the composable has a first baseline
    check(placeable[FirstBaseline] != AlignmentLine.Unspecified)
    val firstBaseline = placeable[FirstBaseline]

    // Height of the composable with top padding
    val placeableY = firstBaselineToTop.roundToPx() - firstBaseline
    val height = placeable.height + placeableY

    layout(placeable.width, height) {
        placeable.placeRelative(0, placeableY)
    }
}

// Usage
Text(
    "Hello World",
    modifier = Modifier.firstBaselineToTop(32.dp)
)
```

---

## Quick Reference Summary

| Topic | Key Takeaway |
|---|---|
| Compose vs View System | Compose = Declarative, Kotlin-only, less code |
| Declarative UI | Describe WHAT, not HOW |
| Composable Functions | `@Composable` annotated Kotlin functions that emit UI |
| Recomposition | Auto re-run of composables when state changes |
| State | `mutableStateOf` + `remember` = reactive state |
| State Management | Local → Hoisted → ViewModel |
| Stateful vs Stateless | Prefer Stateless for reusability |
| Side Effects | `LaunchedEffect`, `DisposableEffect`, `SideEffect` |
| LaunchedEffect vs DisposableEffect | Async work vs Resource cleanup |
| rememberCoroutineScope | Coroutine from event handlers |
| Observe Flow/LiveData | `collectAsStateWithLifecycle()`, `observeAsState()` |
| Async Operations | ViewModel + coroutines (best), `LaunchedEffect` (local) |
| Non-Compose to Compose | `produceState`, `snapshotFlow`, callbacks with `mutableStateOf` |
| derivedStateOf | Avoid recomposition — derive state from other states |
| rememberUpdatedState | Use latest lambda in long-running effects |
| remember vs rememberSaveable | rememberSaveable survives rotation |
| Composable Lifecycle | Enter → (Recompose)* → Leave |
| Lifecycle Events | `DisposableEffect` + `LifecycleEventObserver` |
| Performance | derivedStateOf, keys in LazyColumn, @Stable, defer reads |
| Interop | `AndroidView` (View in Compose), `ComposeView` (Compose in View) |
| State Hoisting | Move state up; state ↓, events ↑ |
| CompositionLocal | Implicit data passing down the tree |
| Compose Phases | Composition → Layout → Drawing |
| Modifier | Decorate/transform composables; order matters |
| Semantics | Accessibility + Testing descriptions |
| User Input | `clickable`, `TextField`, `pointerInput` |
| Navigation | `NavHost`, `NavController`, `rememberNavController` |
| Orientation | `rememberSaveable`, ViewModel, `LocalConfiguration` |
| UDF | State down, Events up — single source of truth |
| Custom Layouts | `Layout`, `SubcomposeLayout`, `Modifier.layout` |

---

*Document created for Android Jetpack Compose beginners — covers all major interview topics with detailed explanations and code examples.*
