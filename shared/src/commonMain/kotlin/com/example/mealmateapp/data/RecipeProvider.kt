package com.example.mealmateapp.data

import androidx.compose.runtime.mutableStateListOf
import com.example.mealmateapp.model.Recipe

object RecipeProvider {

    // Observable list: Compose screens recompose when it changes.
    private val _recipes = mutableStateListOf<Recipe>()
    val recipes: List<Recipe> get() = _recipes

    private var nextId = 1

    /** Generates a unique id (simple counter, fine without a database). */
    fun generateId(): String = (nextId++).toString()

    fun addRecipe(recipe: Recipe) {
        _recipes.add(recipe)
    }

    fun getRecipeById(id: String): Recipe? =
        _recipes.firstOrNull { it.id == id }

    fun toggleFavorite(id: String) {
        val index = _recipes.indexOfFirst { it.id == id }
        if (index != -1) {
            val recipe = _recipes[index]
            _recipes[index] = recipe.copy(isFavorite = !recipe.isFavorite)
        }
    }

    fun removeRecipe(id: String) {
        _recipes.removeAll { it.id == id }
    }
}