package com.example.mealmateapp.data

import androidx.compose.runtime.mutableStateListOf
import com.example.mealmateapp.model.Recipe

/**
 * RecipeProvider is the single shared source of truth for all recipes in MealMate.
 *
 * It is a Kotlin `object` (a singleton), so every screen uses the same instance
 * without needing dependency injection:
 * - AddRecipeScreen adds new recipes and saves edits to existing ones.
 * - MyRecipesScreen reads the list to display, search, filter, sort and delete recipes.
 * - RecipeDetailsScreen looks up one recipe by id and toggles its favorite status.
 *
 * Data is stored in memory only (no database or backend), so all recipes are lost
 * when the app is closed.
 */
object RecipeProvider {

    /**
     * Private, mutable list that holds every saved recipe.
     *
     * It is a Compose `mutableStateListOf`, so any composable that reads it is
     * automatically recomposed (refreshed) whenever a recipe is added, replaced or removed.
     * It is private so that only this object can change the data.
     */
    private val _recipes = mutableStateListOf<Recipe>()

    /**
     * Read-only view of the recipe list for the screens to display.
     * Screens can read it but cannot modify it directly. They must use the functions below.
     */
    val recipes: List<Recipe> get() = _recipes

    /** Counter used to create the next unique recipe id. */
    private var nextId = 1

    /**
     * Generates a unique id for a new recipe.
     * Uses a simple incrementing counter (1, 2, 3, ...), which is enough without a database.
     * Returned as a String because ids are passed through navigation as text.
     */
    fun generateId(): String = (nextId++).toString()

    /**
     * Adds a new recipe to the end of the list.
     * Called by AddRecipeScreen after the form has been validated.
     */
    fun addRecipe(recipe: Recipe) {
        _recipes.add(recipe)
    }

    /**
     * Finds a recipe by its id.
     * Returns the matching recipe, or `null` if none exists (for example, if it was deleted).
     * RecipeDetailsScreen and the edit form use this to load the selected recipe.
     */
    fun getRecipeById(id: String): Recipe? =
        _recipes.firstOrNull { it.id == id }

    /**
     * Replaces the stored recipe that has the same id as [updated] (used by the edit screen).
     * Does nothing if no recipe with that id exists.
     * The item is replaced rather than modified in place, which is what lets Compose
     * detect the change and refresh the screens.
     */
    fun updateRecipe(updated: Recipe) {
        val index = _recipes.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            _recipes[index] = updated
        }
    }

    /**
     * Flips the favorite status of the recipe with the given id
     * (favorite becomes not favorite, and the other way around).
     * Does nothing if the id is not found.
     * Uses `copy()` to create an updated recipe, because `Recipe` is an immutable data class.
     */
    fun toggleFavorite(id: String) {
        val index = _recipes.indexOfFirst { it.id == id }
        if (index != -1) {
            val recipe = _recipes[index]
            _recipes[index] = recipe.copy(isFavorite = !recipe.isFavorite)
        }
    }

    /**
     * Permanently deletes the recipe with the given id.
     * Called by MyRecipesScreen after the user confirms the delete dialog.
     */
    fun removeRecipe(id: String) {
        _recipes.removeAll { it.id == id }
    }
}