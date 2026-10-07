package com.example.mealmateapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.mealmateapp.data.RecipeProvider
import com.example.mealmateapp.model.Recipe

/**
 * Screen that shows the full details of one recipe.
 *
 * Only the recipe id is passed in through navigation. The screen looks the recipe up in the
 * shared [RecipeProvider], so it always shows the latest data (for example after editing
 * the recipe or toggling its favorite status).
 *
 * It displays the image, name, category, cooking time, description, ingredients and a
 * favorite button inside a card. If no recipe exists for the id (for example, it was
 * deleted), a "Recipe not found" message is shown instead.
 *
 * @param recipeId id of the recipe to display, received as a navigation parameter.
 * @param onBackClick callback invoked when the back arrow (or "Go back" button) is pressed.
 * @param onEditClick callback invoked when the "Edit" button in the top bar is pressed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailsScreen(
    recipeId: String,
    onBackClick: () -> Unit = {},
    onEditClick: () -> Unit = {}          // opens the edit form
) {
    // Reading from the state list means this recomposes when the recipe changes.
    // The result is null if the id does not exist.
    val recipe = RecipeProvider.getRecipeById(recipeId)

    // Scaffold provides the standard Material 3 layout: top bar plus content area
    Scaffold(
        topBar = {
            TopAppBar(
                // Show the recipe name as the title, or a generic title if it was not found
                title = { Text(recipe?.name ?: "Recipe Details") },
                navigationIcon = {
                    // Text-based back button, no icon library needed
                    TextButton(onClick = onBackClick) {
                        Text("←", fontSize = 24.sp)
                    }
                },
                actions = {               // Edit button (only if the recipe exists)
                    if (recipe != null) {
                        TextButton(onClick = onEditClick) { Text("Edit") }
                    }
                }
            )
        }
    ) { padding ->
        // Show the details, or the not-found message when the recipe does not exist.
        // The Scaffold padding keeps the content from sitting under the top bar.
        if (recipe == null) {
            RecipeNotFound(modifier = Modifier.padding(padding), onBackClick = onBackClick)
        } else {
            RecipeDetailsContent(recipe = recipe, modifier = Modifier.padding(padding))
        }
    }
}

/**
 * Message shown when the requested recipe id does not exist in [RecipeProvider],
 * with a button that returns to the previous screen.
 *
 * @param onBackClick callback invoked when the "Go back" button is pressed.
 */
@Composable
private fun RecipeNotFound(modifier: Modifier = Modifier, onBackClick: () -> Unit) {
    // Center the message both horizontally and vertically
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Recipe not found", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(
            "This recipe may have been removed.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onBackClick) { Text("Go back") }
    }
}

/**
 * The main content of the screen: a card containing the recipe image and all its details.
 * The column is scrollable so long descriptions or ingredient lists stay reachable.
 *
 * @param recipe the recipe to display.
 */
@Composable
private fun RecipeDetailsContent(recipe: Recipe, modifier: Modifier = Modifier) {
    // Scrollable container with padding around the card
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Recipe card holding the image and all the text details
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            // Image area: fixed height with a neutral background behind the picture
            if (recipe.imageUrl.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    // Loads the image from its URL (Coil). Fit scales it down so the whole
                    // picture is visible, and the background fills any leftover space.
                    AsyncImage(
                        model = recipe.imageUrl,
                        contentDescription = recipe.name,
                        contentScale = ContentScale.Fit,   // shows the whole image
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                // Placeholder shown when the recipe has no image URL, so the layout stays consistent
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No image", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // Text details below the image
            Column(modifier = Modifier.padding(16.dp)) {
                // Recipe name
                Text(recipe.name, style = MaterialTheme.typography.headlineMedium)

                Spacer(Modifier.height(8.dp))

                // Category and cooking time shown as small chips
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SuggestionChip(onClick = {}, label = { Text(recipe.category) })
                    SuggestionChip(onClick = {}, label = { Text("${recipe.cookingTime} min") })
                }

                // Description (optional, so only shown when the user entered one)
                if (recipe.description.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(recipe.description, style = MaterialTheme.typography.bodyLarge)
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                // Ingredients: split on new lines and commas, then shown as a bulleted list
                Text("Ingredients", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                recipe.ingredients
                    .split("\n", ",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }   // ignore empty entries
                    .forEach { ingredient ->
                        Text("•  $ingredient", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(4.dp))
                    }

                Spacer(Modifier.height(16.dp))

                // Favorite button: tapping it flips the recipe's favorite status in RecipeProvider
                FavoriteButton(
                    isFavorite = recipe.isFavorite,
                    onClick = { RecipeProvider.toggleFavorite(recipe.id) }
                )
            }
        }
    }
}

/**
 * Button that shows and toggles the favorite status.
 * - Favorited: a filled red button reading "Favorited".
 * - Not favorited: an outlined button reading "Add to favorites".
 * The button holds no state itself. The parent passes the current status and handles the click.
 *
 * @param isFavorite whether the recipe is currently a favorite.
 * @param onClick callback invoked when the button is pressed.
 */
@Composable
private fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    if (isFavorite) {
        // Filled red button for the favorited state
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
        ) {
            Text("♥  Favorited", color = Color.White)
        }
    } else {
        // Outlined button for the not-favorited state
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("♡  Add to favorites")
        }
    }
}