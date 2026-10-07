package com.example.mealmateapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mealmateapp.data.RecipeProvider
import com.example.mealmateapp.model.Recipe

/**
 * Sorting options for the recipe list. Each option has a [label] shown on its chip.
 * Sorting is based on cooking time.
 */
private enum class SortOrder(val label: String) {
    /** Keep the order in which recipes were added. */
    DEFAULT("Default"),

    /** Lowest cooking time first. */
    SHORTEST("Shortest first"),

    /** Highest cooking time first. */
    LONGEST("Longest first")
}

/**
 * Home screen that lists all saved recipes (WBS 4: My Recipes).
 *
 * Features:
 * - Displays recipes from the shared [RecipeProvider] in a scrollable list.
 * - Search by recipe name or ingredient.
 * - Filter by category using chips.
 * - Sort by cooking time (shortest or longest first).
 * - Delete a recipe, with a confirmation dialog.
 * - Tap a recipe to open its details.
 *
 * Search, filter and sort can be combined. The search text, selected category, sort order
 * and delete dialog are held in local Compose state, so they reset when the user leaves
 * the screen and comes back.
 *
 * @param onRecipeClick callback invoked with the recipe id when a recipe card is tapped.
 * @param onAddRecipeClick callback invoked when the "+" button is pressed.
 * @param onAboutClick callback invoked when the "About" button in the top bar is pressed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyRecipesScreen(
    onRecipeClick: (String) -> Unit,   // receives the recipe ID
    onAddRecipeClick: () -> Unit,
    onAboutClick: () -> Unit
) {
    // Shared data (reading the state list makes this recompose when it changes)
    val allRecipes = RecipeProvider.recipes

    // UI state for search, filter, sort and delete confirmation
    var searchQuery by remember { mutableStateOf("") }                  // current search text
    var selectedCategory by remember { mutableStateOf<String?>(null) } // null = All
    var sortOrder by remember { mutableStateOf(SortOrder.DEFAULT) }     // current sort option
    var recipeToDelete by remember { mutableStateOf<Recipe?>(null) }    // recipe awaiting delete confirmation, null = no dialog

    // 4.4 Categories come from the saved recipes, so they always match your data
    val categories = allRecipes.map { it.category }.distinct().sorted()
    // If the selected category no longer exists (e.g. its last recipe was deleted), show all
    val activeCategory = selectedCategory?.takeIf { it in categories }

    // 4.3 + 4.4 + 4.5: search, then filter, then sort.
    // This list is recalculated whenever the recipes or any of the UI state values change.
    val visibleRecipes = allRecipes
        // Search: case-insensitive match on the name or the ingredients (empty query matches all)
        .filter { recipe ->
            val query = searchQuery.trim()
            query.isEmpty() ||
                    recipe.name.contains(query, ignoreCase = true) ||
                    recipe.ingredients.contains(query, ignoreCase = true)
        }
        // Category filter: keep everything when "All" is selected
        .filter { activeCategory == null || it.category == activeCategory }
        // Sort by cooking time according to the selected option
        .let { list ->
            when (sortOrder) {
                SortOrder.DEFAULT -> list
                SortOrder.SHORTEST -> list.sortedBy { it.cookingTime }
                SortOrder.LONGEST -> list.sortedByDescending { it.cookingTime }
            }
        }

    // Scaffold provides the standard Material 3 layout: top bar, floating button and content
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Recipes") },
                actions = {
                    // Opens the About Meal Mate screen
                    TextButton(onClick = onAboutClick) { Text("About") }
                }
            )
        },
        floatingActionButton = {
            // "+" button that opens the Add Recipe screen
            FloatingActionButton(onClick = onAddRecipeClick) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { padding ->
        // The Scaffold padding keeps the content from sitting under the top bar
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

            // No recipes saved at all: show a message and skip the search, filter and sort controls
            if (allRecipes.isEmpty()) {
                EmptyMessage(
                    title = "No recipes yet",
                    message = "Tap + to add your first recipe."
                )
                return@Column
            }

            // 4.3 Search field, with a clear (✕) button that appears once text is entered
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search by name or ingredient") },
                singleLine = true,
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        TextButton(onClick = { searchQuery = "" }) { Text("✕") }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp)
            )

            // 4.4 Category filter: horizontally scrollable chips ("All" plus each category in use)
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All") }
                )
                categories.forEach { category ->
                    FilterChip(
                        selected = activeCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }

            // 4.5 Sort by cooking time: one chip per SortOrder option
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Sort:", style = MaterialTheme.typography.labelLarge)
                SortOrder.entries.forEach { option ->
                    FilterChip(
                        selected = sortOrder == option,
                        onClick = { sortOrder = option },
                        label = { Text(option.label) }
                    )
                }
            }

            // 4.1 Recipe list
            if (visibleRecipes.isEmpty()) {
                // Recipes exist, but none match the current search or category
                EmptyMessage(
                    title = "No matching recipes",
                    message = "Try a different search or category."
                )
            } else {
                // LazyColumn only composes the items currently on screen, so long lists stay fast.
                // The recipe id is used as the key so items keep their identity when the list changes.
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(visibleRecipes, key = { it.id }) { recipe ->
                        RecipeListItem(
                            recipe = recipe,
                            onClick = { onRecipeClick(recipe.id) },   // 4.7 open the details (passes only the id)
                            onDeleteClick = { recipeToDelete = recipe } // 4.6 ask for confirmation first
                        )
                    }
                }
            }
        }
    }

    // 4.6 Delete confirmation dialog, shown only while a recipe is waiting to be deleted
    recipeToDelete?.let { recipe ->
        AlertDialog(
            onDismissRequest = { recipeToDelete = null },   // tapping outside cancels
            title = { Text("Delete recipe?") },
            text = { Text("\"${recipe.name}\" will be permanently removed.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Remove from the shared provider, then close the dialog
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

/**
 * Centered message used when there is nothing to show in the list.
 *
 * @param title short heading, for example "No recipes yet".
 * @param message explanation or hint shown under the heading.
 */
@Composable
private fun EmptyMessage(title: String, message: String) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium)
    }
}

/**
 * One recipe card in the list: name, category and cooking time on the left,
 * a heart if the recipe is a favorite, and a Delete button on the right.
 * Tapping the card opens the recipe details.
 *
 * @param recipe the recipe to display.
 * @param onClick callback invoked when the card is tapped.
 * @param onDeleteClick callback invoked when the Delete button is pressed.
 */
@Composable
private fun RecipeListItem(
    recipe: Recipe,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    // The whole card is clickable to open the details
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Recipe name and a summary line; weight(1f) pushes the heart and Delete button to the right
            Column(modifier = Modifier.weight(1f)) {
                Text(recipe.name, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${recipe.category} • ${recipe.cookingTime} min",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            // Heart indicator, only for favorite recipes
            if (recipe.isFavorite) {
                Text("♥", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.width(4.dp))
            }
            // Delete button: does not delete directly, it asks the parent to show the confirmation dialog
            TextButton(onClick = onDeleteClick) {
                Text("Delete", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}