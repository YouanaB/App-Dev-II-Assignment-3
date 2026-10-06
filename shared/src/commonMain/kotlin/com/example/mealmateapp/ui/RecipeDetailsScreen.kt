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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailsScreen(
    recipeId: String,
    onBackClick: () -> Unit = {}
) {
    // Reading from the state list means this recomposes when the recipe changes
    val recipe = RecipeProvider.getRecipeById(recipeId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipe?.name ?: "Recipe Details") },
                navigationIcon = {
                    // Text-based back button, no icon library needed
                    TextButton(onClick = onBackClick) {
                        Text("←", fontSize = 24.sp)
                    }
                }
            )
        }
    ) { padding ->
        if (recipe == null) {
            RecipeNotFound(modifier = Modifier.padding(padding), onBackClick = onBackClick)
        } else {
            RecipeDetailsContent(recipe = recipe, modifier = Modifier.padding(padding))
        }
    }
}

@Composable
private fun RecipeNotFound(modifier: Modifier = Modifier, onBackClick: () -> Unit) {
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

@Composable
private fun RecipeDetailsContent(recipe: Recipe, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            // Image
            if (recipe.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = recipe.imageUrl,
                    contentDescription = recipe.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )
            } else {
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

            Column(modifier = Modifier.padding(16.dp)) {
                // Name
                Text(recipe.name, style = MaterialTheme.typography.headlineMedium)

                Spacer(Modifier.height(8.dp))

                // Category and cooking time
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SuggestionChip(onClick = {}, label = { Text(recipe.category) })
                    SuggestionChip(onClick = {}, label = { Text("${recipe.cookingTime} min") })
                }

                // Description
                if (recipe.description.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(recipe.description, style = MaterialTheme.typography.bodyLarge)
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                // Ingredients
                Text("Ingredients", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                recipe.ingredients
                    .split("\n", ",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .forEach { ingredient ->
                        Text("•  $ingredient", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(4.dp))
                    }

                Spacer(Modifier.height(16.dp))

                // Favorite button
                FavoriteButton(
                    isFavorite = recipe.isFavorite,
                    onClick = { RecipeProvider.toggleFavorite(recipe.id) }
                )
            }
        }
    }
}

@Composable
private fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    if (isFavorite) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
        ) {
            Text("♥  Favorited", color = Color.White)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("♡  Add to favorites")
        }
    }
}