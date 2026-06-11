# Jetpack Compose Interview Questions & Answers

---

## 🔵 Basics

**Q1. What is Jetpack Compose?**
> Jetpack Compose is Android's modern **declarative UI toolkit** that simplifies UI development using Kotlin functions (`@Composable`) instead of XML layouts.

---

**Q2. What is a `@Composable` function?**
> A function annotated with `@Composable` that describes UI. It can be called only from other composable functions.
```kotlin
@Composable
fun Greeting(name: String) {
    Text(text = "Hello, $name!")
}
```

---

**Q3. What is recomposition?**
> When **state changes**, Compose re-executes only the composables that depend on that state — this is called **recomposition**.

---

## 🟡 State Management

**Q4. What is `remember` and `mutableStateOf`?**
> `remember` retains value across recompositions; `mutableStateOf` creates observable state.
```kotlin
var count by remember { mutableStateOf(0) }
```

**Q5. Difference between `remember` vs `rememberSaveable`?**
| `remember` | `rememberSaveable` |
|---|---|
| Survives recomposition | Survives recomposition + process death/rotation |

---

## 🟠 Layouts

**Q6. What are the basic layout composables?**
> - `Column` – vertical arrangement
> - `Row` – horizontal arrangement
> - `Box` – stacked/overlapping

**Q7. What is `Modifier`?**
> A chain of UI decoration/behavior instructions (padding, size, click, background, etc.)
```kotlin
Text("Hi", modifier = Modifier.padding(16.dp).background(Color.Blue))
```

---

## 🔴 Advanced

**Q8. What is `LaunchedEffect`?**
> Runs a coroutine scoped to a composable's lifecycle. Re-triggers when `key` changes.
```kotlin
LaunchedEffect(userId) { fetchUser(userId) }
```

**Q9. What is `SideEffect` vs `DisposableEffect`?**
> - **`SideEffect`** – runs after every successful recomposition
> - **`DisposableEffect`** – runs on entry + provides cleanup on exit/key change

**Q10. What is `derivedStateOf`?**
> Optimizes recomposition — computes a value only when its dependencies change.
```kotlin
val isEnabled by remember { derivedStateOf { list.size > 0 } }
```

---

## 🟣 ViewModel & Navigation

**Q11. How do you use ViewModel in Compose?**
```kotlin
val viewModel: MyViewModel = viewModel()
val uiState by viewModel.uiState.collectAsState()
```

**Q12. How does Navigation work in Compose?**
```kotlin
val navController = rememberNavController()
NavHost(navController, startDestination = "home") {
    composable("home") { HomeScreen(navController) }
    composable("detail/{id}") { backStackEntry ->
        DetailScreen(backStackEntry.arguments?.getString("id"))
    }
}
```

---

## ⚪ Performance

**Q13. How to avoid unnecessary recompositions?**
> - Use `remember` / `derivedStateOf`
> - Pass **stable types** (immutable data classes)
> - Annotate with `@Stable` or `@Immutable`
> - Use `key()` in lists

**Q14. What is `LazyColumn`?**
> Compose equivalent of `RecyclerView` — renders only visible items.
```kotlin
LazyColumn {
    items(dataList) { item -> ItemCard(item) }
}
```

---

## 🔷 Theming

**Q15. How is theming done in Compose?**
> Using `MaterialTheme` with `ColorScheme`, `Typography`, and `Shapes`.
```kotlin
MaterialTheme(colorScheme = myColors, typography = myTypography) {
    MyApp()
}
```

---

## 🔵 Basics (Continued)

**Q16. What is the difference between Compose and the traditional View system?**
| Compose | View System |
|---|---|
| Declarative (describe what UI should look like) | Imperative (manually update UI) |
| Kotlin only | XML + Kotlin/Java |
| No `findViewById` | Requires view binding/inflation |
| Automatic recomposition | Manual `invalidate()` / `notifyDataSetChanged()` |

---

**Q17. What is `setContent {}`?**
> Entry point of Compose UI inside an Activity. Replaces `setContentView(R.layout.xxx)`.
```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApp()
        }
    }
}
```

---

**Q18. What are the phases of a Compose frame?**
> Compose renders UI in **3 phases**:
> 1. **Composition** – runs `@Composable` functions, builds UI tree
> 2. **Layout** – measures and places each element
> 3. **Drawing** – renders pixels on screen

---

**Q19. What is `Slot API` in Compose?**
> A pattern where composables accept `content: @Composable () -> Unit` lambdas as parameters, allowing callers to inject custom UI into predefined slots.
```kotlin
@Composable
fun Card(header: @Composable () -> Unit, body: @Composable () -> Unit) {
    Column { header(); body() }
}
```

---

**Q20. What is `CompositionLocal`?**
> A way to pass data implicitly down the composable tree without passing it as parameters.
```kotlin
val LocalUser = compositionLocalOf<User> { error("No user provided") }

// Provide
CompositionLocalProvider(LocalUser provides currentUser) { ChildComposable() }

// Consume
val user = LocalUser.current
```

---

## 🟡 State Management (Continued)

**Q21. What is State Hoisting?**
> Moving state **up** to a parent composable so that child composables become stateless and reusable. The child receives state as a parameter and emits events via callbacks.
```kotlin
// Stateless child
@Composable
fun Counter(count: Int, onIncrement: () -> Unit) {
    Button(onClick = onIncrement) { Text("Count: $count") }
}

// Stateful parent
@Composable
fun CounterScreen() {
    var count by remember { mutableStateOf(0) }
    Counter(count = count, onIncrement = { count++ })
}
```

---

**Q22. What is `collectAsState()` and `collectAsStateWithLifecycle()`?**
> - `collectAsState()` – collects a `Flow`/`StateFlow` and converts it to Compose `State`
> - `collectAsStateWithLifecycle()` – same but **lifecycle-aware** (stops collection when app is in background — preferred for production)

---

**Q23. What is `produceState`?**
> Launches a coroutine to produce a Compose `State` from non-Compose sources (e.g., callbacks, flows).
```kotlin
val result by produceState<Result>(initialValue = Result.Loading) {
    value = repository.fetchData()
}
```

---

**Q24. What is `snapshotFlow`?**
> Converts Compose `State` into a `Flow`, useful for observing state changes outside Compose.
```kotlin
snapshotFlow { scrollState.value }
    .filter { it > 100 }
    .collect { /* do something */ }
```

---

## 🟠 Layouts (Continued)

**Q25. What is `ConstraintLayout` in Compose?**
> Allows positioning composables relative to each other using references and constraints (similar to XML ConstraintLayout).
```kotlin
ConstraintLayout {
    val (button, text) = createRefs()
    Button(onClick = {}, modifier = Modifier.constrainAs(button) {
        top.linkTo(parent.top)
    }) { Text("Click") }
}
```

---

**Q26. What is `BoxWithConstraints`?**
> A `Box` that exposes `maxWidth` and `maxHeight` of the available space, allowing **adaptive/responsive layouts**.
```kotlin
BoxWithConstraints {
    if (maxWidth < 400.dp) SmallLayout() else LargeLayout()
}
```

---

**Q27. What are `LazyRow`, `LazyVerticalGrid`, and `LazyStaggeredGrid`?**
> - `LazyRow` – horizontally scrolling list
> - `LazyVerticalGrid` – grid layout with fixed or adaptive columns
> - `LazyVerticalStaggeredGrid` – Pinterest-style staggered grid

---

**Q28. What is `Scaffold`?**
> A layout structure implementing Material Design visual layout structure — provides slots for `topBar`, `bottomBar`, `floatingActionButton`, `snackbarHost`, and `content`.
```kotlin
Scaffold(
    topBar = { TopAppBar(title = { Text("Home") }) },
    floatingActionButton = { FloatingActionButton(onClick = {}) { Icon(Icons.Default.Add, null) } }
) { padding ->
    Content(Modifier.padding(padding))
}
```

---

## 🔴 Advanced (Continued)

**Q29. What is `rememberCoroutineScope`?**
> Provides a `CoroutineScope` tied to the composable's lifecycle. Used to launch coroutines from event handlers (like button clicks).
```kotlin
val scope = rememberCoroutineScope()
Button(onClick = { scope.launch { doWork() } }) { Text("Start") }
```

---

**Q30. What is the difference between `LaunchedEffect` and `rememberCoroutineScope`?**
| `LaunchedEffect` | `rememberCoroutineScope` |
|---|---|
| Auto-launched when composable enters composition | Manually launched from events/callbacks |
| Cancelled when composable leaves | Scope cancelled when composable leaves |
| Used for one-time or key-driven side effects | Used for user-triggered actions |

---

**Q31. What is `key()` composable?**
> Forces Compose to treat an item as a **new instance** when the key changes, resetting its state. Commonly used in `LazyColumn` for stable identity.
```kotlin
LazyColumn {
    items(users, key = { it.id }) { user -> UserCard(user) }
}
```

---

**Q32. What are `@Stable` and `@Immutable` annotations?**
> Tell the Compose compiler that a class is **stable** (won't change unexpectedly), enabling **skipping recomposition** when its instances are passed as parameters.
> - `@Immutable` – all public properties are `val` and are deeply immutable
> - `@Stable` – changes are notified through Compose state mechanisms

---

**Q33. What is `Recomposition Scope`?**
> The smallest unit of code Compose can re-execute. Each `@Composable` function body is a scope; Compose skips scopes whose inputs haven't changed.

---

## 🎨 Animations

**Q34. What are the main animation APIs in Compose?**
> - `animateFloatAsState` / `animateColorAsState` – simple value animations
> - `AnimatedVisibility` – animate enter/exit of composables
> - `AnimatedContent` – animate between different content
> - `Transition` / `updateTransition` – coordinate multiple animations
> - `Animatable` – low-level, full control animation

```kotlin
val alpha by animateFloatAsState(if (visible) 1f else 0f)
Box(Modifier.alpha(alpha)) { Text("Hello") }
```

---

**Q35. What is `AnimatedVisibility`?**
> Animates the appearance and disappearance of a composable.
```kotlin
AnimatedVisibility(visible = isVisible,
    enter = fadeIn() + slideInVertically(),
    exit = fadeOut() + slideOutVertically()
) {
    Text("I appear with animation!")
}
```

---

## 🧪 Testing

**Q36. How do you test Compose UI?**
> Use `createComposeRule()` with `ComposeTestRule` to set content and interact with it.
```kotlin
@get:Rule val composeTestRule = createComposeRule()

@Test
fun testGreeting() {
    composeTestRule.setContent { Greeting("Android") }
    composeTestRule.onNodeWithText("Hello, Android!").assertIsDisplayed()
}
```

---

**Q37. What are Compose test finders and assertions?**
> - **Finders**: `onNodeWithText()`, `onNodeWithTag()`, `onNodeWithContentDescription()`
> - **Actions**: `.performClick()`, `.performScrollTo()`, `.performTextInput()`
> - **Assertions**: `.assertIsDisplayed()`, `.assertIsEnabled()`, `.assertTextEquals()`

---

## 🔗 Interoperability

**Q38. How do you use a traditional View inside Compose?**
> Use `AndroidView` composable.
```kotlin
AndroidView(factory = { context ->
    TextView(context).apply { text = "Legacy View" }
})
```

---

**Q39. How do you use a Composable inside XML layout?**
> Use `ComposeView` in your XML layout, then call `setContent {}` on it in your Fragment/Activity.
```xml
<androidx.compose.ui.platform.ComposeView
    android:id="@+id/compose_view" ... />
```
```kotlin
binding.composeView.setContent { MyComposable() }
```

---

## 🟣 Navigation (Continued)

**Q40. How do you pass complex objects between screens in Navigation Compose?**
> It's recommended to pass only **IDs** (primitives) between screens and fetch the full object in the destination. Avoid passing Parcelable objects through nav arguments for large data.

---

**Q41. What is `BackHandler` in Compose?**
> Intercepts the system back button press within a composable.
```kotlin
BackHandler(enabled = isMenuOpen) {
    isMenuOpen = false
}
```

---

## ⚙️ Internals & Compiler

**Q42. What does the Compose compiler do?**
> The **Kotlin compiler plugin** transforms `@Composable` functions at compile time — injecting a `Composer` parameter, adding restart groups, and enabling skipping/recomposition logic.

---

**Q43. What is `Composer` in Compose?**
> An internal runtime object passed implicitly to every composable. It tracks the **slot table** (the tree of UI nodes and their state) and manages recomposition.

---

**Q44. What is the `Slot Table` in Compose?**
> An internal data structure (gap buffer) that stores the state of the composition tree — including remembered values, composable positions, and node data.

---

**Q45. What is `Composition` vs `Recomposition` vs `Decomposition`?**
> - **Composition** – first time composables run and build the UI tree
> - **Recomposition** – re-running composables due to state changes
> - **Decomposition** – composables leaving the tree (cleanup, `DisposableEffect` runs)

---

## 💡 Best Practices

**Q46. What is the recommended architecture pattern with Compose?**
> **MVVM (or MVI)** with **Unidirectional Data Flow (UDF)**:
> - ViewModel holds `StateFlow<UiState>`
> - Composables observe state and emit events to ViewModel
> - ViewModel processes events and updates state

---

**Q47. What is the difference between `Stateful` and `Stateless` composables?**
> - **Stateful** – owns and manages its own state (harder to reuse/test)
> - **Stateless** – receives state and callbacks as parameters (reusable, testable, preferred)

---

**Q48. What is `@Preview` annotation?**
> Renders a composable in Android Studio's preview panel without running the app. Supports `showBackground`, `uiMode`, `device`, `fontScale` parameters.
```kotlin
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
fun GreetingPreview() { Greeting("Android") }
```

---

**Q49. How does Compose handle dark mode?**
> Use `isSystemInDarkTheme()` to detect dark mode, then provide different `ColorScheme` in your `MaterialTheme`.
```kotlin
val colors = if (isSystemInDarkTheme()) DarkColorScheme else LightColorScheme
MaterialTheme(colorScheme = colors) { MyApp() }
```

---

**Q50. What is `Paging 3` integration with Compose?**
> Use `collectAsLazyPagingItems()` to collect paged data and display it in `LazyColumn`.
```kotlin
val lazyPagingItems = viewModel.pagedFlow.collectAsLazyPagingItems()
LazyColumn {
    items(lazyPagingItems) { item -> ItemCard(item) }
}
```
