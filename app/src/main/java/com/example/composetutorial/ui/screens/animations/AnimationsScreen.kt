package com.example.composetutorial.ui.screens.animations

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// ============================================================
// AnimationsScreen.kt — 5 Compose Animation APIs Demo
// ============================================================
// Compose has two main categories of animation APIs:
//
// HIGH-LEVEL (simple, use these 90% of the time):
//   • AnimatedVisibility  — show/hide composables with animation
//   • animateColorAsState — animate a Color value
//   • animateDpAsState    — animate a Dp (size/spacing) value
//   • animateFloatAsState — animate a Float (alpha, rotation)
//   • Crossfade           — cross-fade between two composables
//   • AnimatedContent     — animate content changes (any transition)
//
// LOW-LEVEL (fine-grained control):
//   • updateTransition    — manage multiple animation values together
//   • Animatable          — manually control animation playback
//
// All high-level animate*AsState functions:
//   - Take a 'targetValue'
//   - Return the CURRENT animated value as State<T>
//   - Automatically animate from old value to new value when target changes
//   - Accept an 'animationSpec' to control speed/easing
// ============================================================
@Composable
fun AnimationsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()) // scrollable because content is tall
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Animations Demo", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Tap the buttons to see each animation in action",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // ===== 1. AnimatedVisibility =====
        AnimationSection(title = "1. AnimatedVisibility") {
            // remember { mutableStateOf(true) }: local state to toggle visibility
            var visible by remember { mutableStateOf(true) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { visible = !visible }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (visible) "Hide Box" else "Show Box")
                }
                // AnimatedVisibility: the content inside is animated in/out.
                // enter: what animation plays when 'visible' becomes true.
                // exit: what animation plays when 'visible' becomes false.
                // You can combine enter/exit specs with '+'.
                AnimatedVisibility(
                    visible = visible,
                    enter = fadeIn() + expandVertically(),   // fades in AND expands height
                    exit = fadeOut() + shrinkVertically()    // fades out AND shrinks height
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("I appear and disappear with animation!")
                    }
                }
            }
        }

        // ===== 2. animateColorAsState =====
        AnimationSection(title = "2. animateColorAsState") {
            var isActive by remember { mutableStateOf(false) }

            // animateColorAsState: smoothly interpolates between two Color values.
            // When 'isActive' changes, backgroundColor animates over 500ms.
            // tween(durationMillis): linear interpolation over specified ms.
            val backgroundColor by animateColorAsState(
                targetValue = if (isActive) Color(0xFF4CAF50) else Color(0xFFE57373),
                animationSpec = tween(durationMillis = 500),
                label = "background color"
            )
            val textColor by animateColorAsState(
                targetValue = Color.White,
                label = "text color"
            )
            Button(onClick = { isActive = !isActive }, modifier = Modifier.fillMaxWidth()) {
                Text("Toggle Color")
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(backgroundColor), // use the animated color directly
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isActive) "✅ Active" else "❌ Inactive",
                    color = textColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // ===== 3. animateDpAsState =====
        AnimationSection(title = "3. animateDpAsState") {
            var isExpanded by remember { mutableStateOf(false) }

            // animateDpAsState: smoothly animates any Dp value.
            // Common uses: size, padding, elevation, corner radius.
            // When isExpanded changes, boxSize animates from 50.dp to 100.dp (or back).
            val boxSize by animateDpAsState(
                targetValue = if (isExpanded) 100.dp else 50.dp,
                animationSpec = tween(durationMillis = 400),
                label = "box size"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = { isExpanded = !isExpanded }) {
                    Text(if (isExpanded) "Shrink" else "Expand")
                }
                // The Box smoothly grows/shrinks as boxSize animates
                Box(
                    modifier = Modifier
                        .size(boxSize) // animated Dp applied here
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.tertiary),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Box", color = MaterialTheme.colorScheme.onTertiary, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        // ===== 4. Crossfade =====
        AnimationSection(title = "4. Crossfade") {
            var currentTab by remember { mutableIntStateOf(0) }

            // Crossfade(targetState): when targetState changes, the old
            // composable fades out while the new one fades in simultaneously.
            // Great for switching between tabs or view modes.
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Tab A", "Tab B", "Tab C").forEachIndexed { index, label ->
                    if (currentTab == index) {
                        Button(onClick = {}) { Text(label) } // active tab = filled button
                    } else {
                        OutlinedButton(onClick = { currentTab = index }) { Text(label) }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Crossfade(targetState = currentTab, label = "tab crossfade") { tab ->
                // 'tab' is the STABLE value for THIS composition pass.
                // Crossfade handles the animation between old and new content.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when (tab) {
                                0 -> Color(0xFF2196F3) // blue
                                1 -> Color(0xFF9C27B0) // purple
                                else -> Color(0xFFFF9800) // orange
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Content for Tab ${('A' + tab)}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // ===== 5. AnimatedContent =====
        AnimationSection(title = "5. AnimatedContent") {
            var count by remember { mutableIntStateOf(0) }

            // AnimatedContent(targetState): more powerful than Crossfade.
            // You can define DIFFERENT enter/exit animations based on
            // how the state changed (e.g., slide up vs slide down).
            // transitionSpec lambda: 'targetState' = new value, 'initialState' = old value.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = { count-- }) { Text("-") }
                AnimatedContent(
                    targetState = count,
                    transitionSpec = {
                        (fadeIn() + expandVertically()).togetherWith(fadeOut() + shrinkVertically())
                        // togetherWith: enter and exit animations run simultaneously
                    },
                    label = "counter animation"
                ) { targetCount ->
                    // targetCount is the STABLE count for this animation frame
                    Text(
                        text = "$targetCount",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Button(onClick = { count++ }) { Text("+") }
            }
        }
    }
}

// Reusable card wrapper for each animation demo section.
// 'content: @Composable () -> Unit' is a composable lambda parameter —
// this is "slot API" pattern in Compose. The caller decides what goes inside.
@Composable
fun AnimationSection(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            content() // invoke the slot — caller provides the content
        }
    }
}
