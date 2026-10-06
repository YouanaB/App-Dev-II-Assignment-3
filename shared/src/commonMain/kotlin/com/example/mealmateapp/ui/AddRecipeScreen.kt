package com.example.mealmateapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mealmateapp.data.RecipeProvider
import com.example.mealmateapp.model.Recipe

private val categories = listOf("Breakfast", "Lunch", "Dinner", "Snack", "Dessert", "Drink")

@Composable
fun AddRecipeScreen(
    onRecipeAdded: () -> Unit = {}
) {
    // Form state
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var ingredients by remember { mutableStateOf("") }
    var cookingTime by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }

    // UI state
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var showErrors by remember { mutableStateOf(false) }

    // Validation
    val cookingTimeValue = cookingTime.toIntOrNull()
    val nameError = name.isBlank()
    val ingredientsError = ingredients.isBlank()
    val timeError = cookingTimeValue == null || cookingTimeValue <= 0
    val categoryError = category.isBlank()

    fun clearForm() {
        name = ""
        description = ""
        ingredients = ""
        cookingTime = ""
        category = ""
        imageUrl = ""
        showErrors = false
    }

    fun submit() {
        showErrors = true
        if (nameError || ingredientsError || timeError || categoryError) return

        val recipe = Recipe(
            id = RecipeProvider.generateId(),
            name = name.trim(),
            description = description.trim(),
            ingredients = ingredients.trim(),
            cookingTime = cookingTimeValue!!,
            category = category,
            imageUrl = imageUrl.trim()
        )
        RecipeProvider.addRecipe(recipe)
        clearForm()
        onRecipeAdded()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Add Recipe", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Recipe name *") },
            isError = showErrors && nameError,
            supportingText = {
                if (showErrors && nameError) Text("Name is required")
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = ingredients,
            onValueChange = { ingredients = it },
            label = { Text("Ingredients *") },
            placeholder = { Text("One per line, e.g. 2 eggs") },
            isError = showErrors && ingredientsError,
            supportingText = {
                if (showErrors && ingredientsError) Text("Add at least one ingredient")
            },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = cookingTime,
            onValueChange = { input ->
                // Only allow digits
                if (input.all { it.isDigit() }) cookingTime = input
            },
            label = { Text("Cooking time (minutes) *") },
            isError = showErrors && timeError,
            supportingText = {
                if (showErrors && timeError) Text("Enter a time greater than 0")
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Category dropdown (plain DropdownMenu, no menuAnchor needed)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                label = { Text("Category *") },
                trailingIcon = { Text(if (categoryMenuExpanded) "▲" else "▼") },
                isError = showErrors && categoryError,
                supportingText = {
                    if (showErrors && categoryError) Text("Please select a category")
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Transparent layer so a tap anywhere on the field opens the menu
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { categoryMenuExpanded = true }
            )

            DropdownMenu(
                expanded = categoryMenuExpanded,
                onDismissRequest = { categoryMenuExpanded = false }
            ) {
                categories.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            category = option
                            categoryMenuExpanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = { Text("Image URL (optional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = { submit() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Recipe")
        }
    }
}