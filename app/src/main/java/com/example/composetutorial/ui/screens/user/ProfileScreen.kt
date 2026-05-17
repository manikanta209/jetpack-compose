package com.example.composetutorial.ui.screens.user

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.composetutorial.R
import com.example.composetutorial.ui.viewmodel.UserViewModel
import com.example.composetutorial.ui.viewmodel.UserViewModelFactory

// ============================================================
// ProfileScreen.kt — Demonstrates LaunchedEffect + animateFloatAsState
// ============================================================
// KEY CONCEPTS SHOWN HERE:
//   • LaunchedEffect(Unit) — one-time side-effect on screen entry
//   • animateFloatAsState — animate a Float (used for fade-in alpha)
//   • tween() — animation spec (duration + easing)
//   • Modifier.alpha() — applies opacity to a composable
//   • collectAsStateWithLifecycle — lifecycle-safe Flow collection
//   • Derived values — computing stats from list data inline
// ============================================================
@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val viewModel: UserViewModel = viewModel(
        factory = UserViewModelFactory(context.applicationContext as android.app.Application)
    )
    val users by viewModel.allUsers.collectAsStateWithLifecycle()

    // -------------------------------------------------------
    // LaunchedEffect(key):
    //   Launches a coroutine that is tied to the composable's lifecycle.
    //   The coroutine is CANCELLED when the composable leaves composition.
    //   The coroutine RE-RUNS when the 'key' changes.
    //
    //   LaunchedEffect(Unit) = runs ONCE when this composable first
    //   enters the composition (like onStart/onResume in Activity).
    //   Unit never changes, so this block never re-runs.
    //
    //   Common use cases:
    //     - Trigger a one-time API call when a screen opens
    //     - Start an enter animation on screen entry
    //     - Navigate away after a delay
    //     - Subscribe to events or channels
    // -------------------------------------------------------
    var isVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        // This runs once when ProfileScreen first appears.
        // Setting isVisible = true triggers animateFloatAsState below
        // to animate from 0f → 1f (fade in the whole screen).
        isVisible = true
    }

    // -------------------------------------------------------
    // animateFloatAsState:
    //   Automatically animates a Float value when 'targetValue' changes.
    //   Returns the current animated value as a State<Float>.
    //
    //   tween(durationMillis): specifies how long the animation takes.
    //   Other animation specs: spring(), keyframes(), repeatable(), etc.
    //
    //   label: used in Android Studio's Animation Inspector tool.
    //
    //   When isVisible changes false→true, alpha smoothly goes 0f→1f
    //   over 600ms, creating a fade-in effect for the entire screen.
    // -------------------------------------------------------
    val alpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "profile fade in"
    )

    // Simple derived values — computed from the user list each recomposition.
    // For simple counts like this, derivedStateOf is overkill.
    // Use derivedStateOf only when the computation is expensive.
    val maleCount = users.count { it.gender == "MALE" }
    val femaleCount = users.count { it.gender == "FEMALE" }
    val otherCount = users.count { it.gender == "OTHER" }

    Column(
        modifier = modifier
            .fillMaxSize()
            .alpha(alpha) // Modifier.alpha(): applies the animated opacity to everything below
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Image from drawable resources.
        // clip(CircleShape): crops the image to a circle.
        // border(): draws a colored border around the shape.
        Image(
            painter = painterResource(R.drawable.imag2),
            contentDescription = "Profile picture",
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .border(width = 2.dp, color = Color.Green, CircleShape)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Hello World",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Compose Learner",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "User Statistics",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Stats row: each StatCard uses Modifier.weight(1f) to split
        // the row width equally among all four cards.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatCard("Total", users.size.toString(), modifier = Modifier.weight(1f))
            StatCard("Male", maleCount.toString(), modifier = Modifier.weight(1f))
            StatCard("Female", femaleCount.toString(), modifier = Modifier.weight(1f))
            StatCard("Other", otherCount.toString(), modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Info card explaining LaunchedEffect to the learner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "💡 LaunchedEffect",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "This screen uses LaunchedEffect(Unit) to trigger a fade-in animation when it first appears. " +
                        "LaunchedEffect runs a coroutine scoped to the composable's lifecycle.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// Small stat card composable: reused 4 times in the stats row.
// Passing 'modifier' as a parameter is best practice — it lets the
// caller control layout (weight, padding, size) from outside.
@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
