package com.example.mealmateapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mealmateapp.data.RecipeProvider
import com.example.mealmateapp.model.Recipe

/** Sorting options for the recipe list (by cooking time). */
private enum class SortOrder(val label: String) {
    DEFAULT("Default"),
    SHORTEST("Shortest first"),
    LONGEST("Longest first")
}

/**
 * Home screen: all saved recipes as image cards, with search, category filter, sorting,
 * delete confirmation and tap-to-open details.
 *
 * Responsive: content is centered (max 960dp) and the cards sit in an adaptive grid,
 * one column on phones and more on wider windows.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyRecipesScreen(
    onRecipeClick: (String) -> Unit,   // receives the recipe ID
    onAddRecipeClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    val allRecipes = RecipeProvider.recipes

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) } // null = All
    var sortOrder by remember { mutableStateOf(SortOrder.DEFAULT) }
    var recipeToDelete by remember { mutableStateOf<Recipe?>(null) }

    val categories = allRecipes.map { it.category }.distinct().sorted()
    val activeCategory = selectedCategory?.takeIf { it in categories }

    // Search, then filter, then sort
    val visibleRecipes = allRecipes
        .filter { recipe ->
            val query = searchQuery.trim()
            query.isEmpty() ||
                    recipe.name.contains(query, ignoreCase = true) ||
                    recipe.ingredients.contains(query, ignoreCase = true)
        }
        .filter { activeCategory == null || it.category == activeCategory }
        .let { list ->
            when (sortOrder) {
                SortOrder.DEFAULT -> list
                SortOrder.SHORTEST -> list.sortedBy { it.cookingTime }
                SortOrder.LONGEST -> list.sortedByDescending { it.cookingTime }
            }
        }

    // Selected chips get a soft tomato tint
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
    )

    Scaffold(
        topBar = {
            MealMateTopBar(
                title = "🍽️ My Recipes",
                actions = { TopBarAction(text = "About", onClick = onAboutClick) }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddRecipeClick,
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Text("+", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.width(8.dp))
                Text("Add Recipe", fontWeight = FontWeight.SemiBold)
            }
        }
    ) { padding ->
        ResponsiveContainer(modifier = Modifier.padding(padding), maxContentWidth = 960.dp) {
            Column(modifier = Modifier.fillMaxSize()) {

                // Nothing saved yet: friendly empty state with a shortcut to add a recipe
                if (allRecipes.isEmpty()) {
                    EmptyState(
                        emoji = "🍳",
                        title = "No recipes yet",
                        message = "Save your first meal idea and it will show up here.",
                        actionLabel = "+  Add your first recipe",
                        onAction = onAddRecipeClick
                    )
                    return@Column
                }

                // Search
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name or ingredient") },
                    leadingIcon = { Text("🔍") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            TextButton(onClick = { searchQuery = "" }) { Text("✕") }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                )

                // Category filter (scrolls sideways if the chips do not fit)
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = activeCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All") },
                        shape = RoundedCornerShape(50),
                        colors = chipColors
                    )
                    categories.forEach { category ->
                        FilterChip(
                            selected = activeCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text("${categoryEmoji(category)} $category") },
                            shape = RoundedCornerShape(50),
                            colors = chipColors
                        )
                    }
                }

                // Sort by cooking time
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "⏱ Sort:",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SortOrder.entries.forEach { option ->
                        FilterChip(
                            selected = sortOrder == option,
                            onClick = { sortOrder = option },
                            label = { Text(option.label) },
                            shape = RoundedCornerShape(50),
                            colors = chipColors
                        )
                    }
                }

                // Result count
                Text(
                    "${visibleRecipes.size} ${if (visibleRecipes.size == 1) "recipe" else "recipes"}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 20.dp, top = 8.dp)
                )

                if (visibleRecipes.isEmpty()) {
                    EmptyState(
                        emoji = "🔎",
                        title = "No matching recipes",
                        message = "Try a different search or category."
                    )
                } else {
                    // Adaptive grid: 1 column on phones, 2 or more on wider windows
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 300.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp, end = 16.dp, top = 8.dp,
                            bottom = 96.dp          // keeps the last row clear of the Add button
                        ),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(visibleRecipes, key = { it.id }) { recipe ->
                            RecipeCard(
                                recipe = recipe,
                                onClick = { onRecipeClick(recipe.id) },
                                onDeleteClick = { recipeToDelete = recipe }
                            )
                        }
                    }
                }
            }
        }
    }

    // Delete confirmation
    recipeToDelete?.let { recipe ->
        AlertDialog(
            onDismissRequest = { recipeToDelete = null },
            shape = MaterialTheme.shapes.large,
            title = { Text("Delete recipe?") },
            text = { Text("\"${recipe.name}\" will be permanently removed.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        RecipeProvider.removeRecipe(recipe.id)
                        recipeToDelete = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { recipeToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

/** Centered emoji, title and message, with an optional action button. */
@Composable
private fun EmptyState(
    emoji: String,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 64.sp)
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null) {
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
            ) {
                Text(actionLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * One recipe card: image (with a heart badge for favorites), name, Delete button,
 * and category and cooking-time pills. Tapping the card opens the details.
 */
@Composable
private fun RecipeCard(
    recipe: Recipe,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box {
            RecipeImage(
                recipe = recipe,
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 10f)
            )
            if (recipe.isFavorite) {
                FavoriteBadge(Modifier.align(Alignment.TopEnd).padding(10.dp))
            }
        }

        Column(modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    recipe.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onDeleteClick) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                InfoPill("${categoryEmoji(recipe.category)} ${recipe.category}")
                InfoPill(
                    text = "⏱ ${recipe.cookingTime} min",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}