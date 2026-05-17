package com.example.composetutorial.ui.screens.cards

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

// ============================================================
// CardDetailScreen.kt — Navigation Arguments Demo
// ============================================================
// This screen demonstrates how to receive typed arguments via Navigation.
//
// How it works end-to-end:
//   1. Caller navigates: navController.navigate("cardDetail/2")
//      (the "2" is the cardId argument embedded in the route path)
//
//   2. In NavHost (MainScreen.kt), the route is declared as:
//        composable("cardDetail/{cardId}",
//            arguments = listOf(navArgument("cardId") { type = NavType.IntType })
//        ) { backStackEntry ->
//            val cardId = backStackEntry.arguments?.getInt("cardId") ?: 0
//            CardDetailScreen(cardId = cardId)
//        }
//
//   3. CardDetailScreen receives 'cardId: Int' as a plain Kotlin parameter.
//      Navigation extracts the argument from the route; the composable doesn't
//      need to know about NavController at all.
//
// cardDataList: a simple in-memory list of CardData objects.
// In a real app, this data would come from a ViewModel/Repository/DB.
//
// .getOrNull(cardId): safely returns null if the index is out of bounds,
// instead of throwing IndexOutOfBoundsException.
// ============================================================

// CardData: a simple data holder (NOT a Room entity, NOT a network model).
// Used only to demonstrate navigation argument passing.
data class CardData(val title: String, val description: String, val detail: String)

// Static in-memory data. In production, this would come from a ViewModel.
val cardDataList = listOf(
    CardData(
        title = "Card 1",
        description = "Welcome to Card 1",
        detail = "This is the detail page for Card 1. Here you can find all the information related to the first card."
    ),
    CardData(
        title = "Card 2",
        description = "Welcome to Card 2",
        detail = "This is the detail page for Card 2. Card 2 contains unique content that is different from all other cards."
    ),
    CardData(
        title = "Card 3",
        description = "Welcome to Card 3",
        detail = "This is the detail page for Card 3. Explore the specific details and features available on this card."
    ),
    CardData(
        title = "Card 4",
        description = "Welcome to Card 4",
        detail = "This is the detail page for Card 4. This card showcases the final set of information in this collection."
    )
)

// CardDetailScreen: receives 'cardId' as a plain Int, extracted from the nav route by MainScreen.
// This is the recommended pattern — composables should NOT depend on NavController directly
// unless they need to navigate themselves. Receiving data as parameters keeps them testable.
@Composable
fun CardDetailScreen(cardId: Int, modifier: Modifier = Modifier) {
    // getOrNull: returns null if cardId is out of range (safe alternative to cardDataList[cardId])
    val cardData = cardDataList.getOrNull(cardId)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (cardData != null) {
            // Valid cardId — display the card's data
            Text(text = cardData.title, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = cardData.description, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = cardData.detail, style = MaterialTheme.typography.bodyLarge)
        } else {
            // Invalid cardId — show a fallback message instead of crashing
            Text(text = "Card not found", style = MaterialTheme.typography.bodyLarge)
        }
    }
}
