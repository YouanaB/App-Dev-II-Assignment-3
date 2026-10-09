package com.example.mealmateapp.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mealmateapp.data.RecipeProvider
import com.example.mealmateapp.model.Recipe

/**
 * Shows the full details of one recipe, looked up by [recipeId] in RecipeProvider.
 *
 * Layout: a large image on top, then name, category/time pills, description, ingredients
 * and the favorite button, all inside one rounded card. Content is centered (max 880dp);
 * on wide windows description and ingredients sit side by side.
 */
@Composable
fun RecipeDetailsScreen(
    recipeId: String,
    onBackClick: () -> Unit = {},
    onEditClick: () -> Unit = {}
) {
    val recipe = RecipeProvider.getRecipeById(recipeId)

    Scaffold(
        topBar = {
            MealMateTopBar(
                title = recipe?.name ?: "Recipe Details",
                onBackClick = onBackClick,
                actions = {
                    if (recipe != null) {
                        TopBarAction(text = "Edit", onClick = onEditClick)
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

/** Message shown when the recipe id does not exist, with a button to go back. */
@Composable
private fun RecipeNotFound(modifier: Modifier = Modifier, onBackClick: () -> Unit) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🤷", fontSize = 64.sp)
        Spacer(Modifier.height(12.dp))
        Text("Recipe not found", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(
            "This recipe may have been removed.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onBackClick, shape = RoundedCornerShape(16.dp)) { Text("Go back") }
    }
}

/** Scrollable, centered recipe card. */
@Composable
private fun RecipeDetailsContent(recipe: Recipe, modifier: Modifier = Modifier) {
    ResponsiveContainer(modifier = modifier, maxContentWidth = 880.dp) { widthClass ->
        val isCompact = widthClass == WidthClass.Compact

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                // Large image; Fit shows the whole picture, the tinted background fills the rest
                Box {
                    RecipeImage(
                        recipe = recipe,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(if (isCompact) 16f / 9f else 2f),
                        contentScale = ContentScale.Fit
                    )
                    if (recipe.isFavorite) {
                        FavoriteBadge(Modifier.align(Alignment.TopEnd).padding(12.dp))
                    }
                }

                RecipeInfo(
                    recipe = recipe,
                    wide = !isCompact,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
    }
}

/** Name, pills, description, ingredients and the favorite button. */
@Composable
private fun RecipeInfo(recipe: Recipe, wide: Boolean, modifier: Modifier = Modifier) {
    val ingredients = recipe.ingredients
        .split("\n", ",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
    val hasDescription = recipe.description.isNotBlank()

    Column(modifier = modifier) {
        Text(recipe.name, style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoPill("${categoryEmoji(recipe.category)} ${recipe.category}")
            InfoPill(
                text = "⏱ ${recipe.cookingTime} min",
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }

        Spacer(Modifier.height(20.dp))

        if (wide && hasDescription) {
            // Wide windows: description and ingredients side by side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                DescriptionSection(recipe.description, Modifier.weight(1f))
                IngredientsSection(ingredients, Modifier.weight(1f))
            }
        } else {
            if (hasDescription) {
                DescriptionSection(recipe.description, Modifier.fillMaxWidth())
                Spacer(Modifier.height(20.dp))
            }
            IngredientsSection(ingredients, Modifier.fillMaxWidth())
        }

        Spacer(Modifier.height(24.dp))

        FavoriteButton(
            isFavorite = recipe.isFavorite,
            onClick = { RecipeProvider.toggleFavorite(recipe.id) }
        )
    }
}

@Composable
private fun DescriptionSection(description: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        SectionHeading(emoji = "📖", title = "About this recipe")
        Spacer(Modifier.height(8.dp))
        Text(description, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun IngredientsSection(ingredients: List<String>, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        SectionHeading(emoji = "🥕", title = "Ingredients (${ingredients.size})")
        Spacer(Modifier.height(8.dp))
        // Soft cream panel behind the list
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ingredients.forEach { ingredient ->
                    Row {
                        Text(
                            "•",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(ingredient, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

/** Filled button when favorited, outlined button otherwise. Calls [onClick] to toggle. */
@Composable
private fun FavoriteButton(isFavorite: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val sizeModifier = Modifier.fillMaxWidth().height(52.dp)

    if (isFavorite) {
        Button(onClick = onClick, modifier = sizeModifier, shape = shape) {
            Text("♥  In your favorites", style = MaterialTheme.typography.titleMedium)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = sizeModifier,
            shape = shape,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        ) {
            Text("♡  Add to favorites", style = MaterialTheme.typography.titleMedium)
        }
    }
}