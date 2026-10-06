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

private enum class SortOrder(val label: String) {
    DEFAULT("Default"),
    SHORTEST("Shortest first"),
    LONGEST("Longest first")
}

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
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) } // null = All
    var sortOrder by remember { mutableStateOf(SortOrder.DEFAULT) }
    var recipeToDelete by remember { mutableStateOf<Recipe?>(null) }

    // 4.4 Categories come from the saved recipes, so they always match your data
    val categories = allRecipes.map { it.category }.distinct().sorted()
    // If the selected category no longer exists (e.g. its last recipe was deleted), show all
    val activeCategory = selectedCategory?.takeIf { it in categories }

    // 4.3 + 4.4 + 4.5: search, then filter, then sort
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Recipes") },
                actions = {
                    TextButton(onClick = onAboutClick) { Text("About") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddRecipeClick) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

            if (allRecipes.isEmpty()) {
                EmptyMessage(
                    title = "No recipes yet",
                    message = "Tap + to add your first recipe."
                )
                return@Column
            }

            // 4.3 Search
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

            // 4.4 Category filter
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

            // 4.5 Sort by cooking time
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
                EmptyMessage(
                    title = "No matching recipes",
                    message = "Try a different search or category."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(visibleRecipes, key = { it.id }) { recipe ->
                        RecipeListItem(
                            recipe = recipe,
                            onClick = { onRecipeClick(recipe.id) },   // 4.7
                            onDeleteClick = { recipeToDelete = recipe }
                        )
                    }
                }
            }
        }
    }

    // 4.6 Delete confirmation
    recipeToDelete?.let { recipe ->
        AlertDialog(
            onDismissRequest = { recipeToDelete = null },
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

@Composable
private fun RecipeListItem(
    recipe: Recipe,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(recipe.name, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${recipe.category} • ${recipe.cookingTime} min",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (recipe.isFavorite) {
                Text("♥", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.width(4.dp))
            }
            TextButton(onClick = onDeleteClick) {
                Text("Delete", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}