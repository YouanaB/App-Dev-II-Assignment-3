package com.example.mealmateapp.model

data class Recipe(
    val id: String,
    val name: String,
    val description: String,
    val ingredients: String,   // one ingredient per line or comma-separated
    val cookingTime: Int,      // in minutes
    val category: String,
    val imageUrl: String,
    val isFavorite: Boolean = false
)
