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

/** Fixed list of categories the user can pick from in the category dropdown. */
private val categories = listOf("Breakfast", "Lunch", "Dinner", "Snack", "Dessert", "Drink")

/**
 * Form screen used for both adding a new recipe and editing an existing one.
 *
 * - Add mode: [recipeId] is `null`. The form starts empty and saving creates a new recipe.
 * - Edit mode: [recipeId] is the id of an existing recipe. The form is pre-filled with that
 *   recipe's data and saving updates it, keeping its id and favorite status.
 *
 * All form inputs are held in Compose state (`remember` / `mutableStateOf`). When the user
 * presses the button, the required fields are validated, the recipe is saved through the
 * shared [RecipeProvider], the form is cleared, and [onRecipeAdded] is called so the
 * navigation code can decide which screen to show next.
 *
 * @param recipeId id of the recipe to edit, or `null` to add a new recipe.
 * @param onRecipeAdded callback invoked after a recipe has been added or saved successfully.
 */
@Composable
fun AddRecipeScreen(
    recipeId: String? = null,            // null = add mode, otherwise edit mode
    onRecipeAdded: () -> Unit = {}
) {
    // Look up the recipe being edited (null in add mode, or if the id no longer exists)
    val existing = recipeId?.let { RecipeProvider.getRecipeById(it) }
    val isEditing = existing != null

    // Form state, pre-filled with the existing recipe when editing, empty when adding.
    // Cooking time is kept as a String while typing and converted to a number on save.
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var ingredients by remember { mutableStateOf(existing?.ingredients ?: "") }
    var cookingTime by remember { mutableStateOf(existing?.cookingTime?.toString() ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "") }
    var imageUrl by remember { mutableStateOf(existing?.imageUrl ?: "") }

    // UI state (not part of the recipe data)
    var categoryMenuExpanded by remember { mutableStateOf(false) }  // is the dropdown open?
    var showErrors by remember { mutableStateOf(false) }            // show errors only after a save attempt

    // Validation: required fields are name, ingredients, cooking time (> 0) and category.
    // Description and image URL are optional.
    val cookingTimeValue = cookingTime.toIntOrNull()
    val nameError = name.isBlank()
    val ingredientsError = ingredients.isBlank()
    val timeError = cookingTimeValue == null || cookingTimeValue <= 0
    val categoryError = category.isBlank()

    /** Resets every field to empty and hides the validation errors. */
    fun clearForm() {
        name = ""
        description = ""
        ingredients = ""
        cookingTime = ""
        category = ""
        imageUrl = ""
        showErrors = false
    }

    /**
     * Validates the form and saves the recipe.
     * Stops early (and shows the errors) if any required field is invalid.
     * Otherwise it updates the existing recipe (edit mode) or adds a new one (add mode),
     * clears the form, and notifies the navigation code through [onRecipeAdded].
     */
    fun submit() {
        // Turn on error display, then stop if anything is invalid
        showErrors = true
        if (nameError || ingredientsError || timeError || categoryError) return

        if (existing != null) {
            // Edit mode: copy() keeps the same id and favorite status, changing only the form fields
            RecipeProvider.updateRecipe(
                existing.copy(
                    name = name.trim(),
                    description = description.trim(),
                    ingredients = ingredients.trim(),
                    cookingTime = cookingTimeValue!!,
                    category = category,
                    imageUrl = imageUrl.trim()
                )
            )
        } else {
            // Add mode: create a new Recipe with a freshly generated id
            RecipeProvider.addRecipe(
                Recipe(
                    id = RecipeProvider.generateId(),
                    name = name.trim(),
                    description = description.trim(),
                    ingredients = ingredients.trim(),
                    cookingTime = cookingTimeValue!!,
                    category = category,
                    imageUrl = imageUrl.trim()
                )
            )
        }
        clearForm()
        onRecipeAdded()
    }

    // Scrollable form layout so all fields stay reachable on small screens
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Heading changes depending on the mode
        Text(
            if (isEditing) "Edit Recipe" else "Add Recipe",
            style = MaterialTheme.typography.headlineMedium
        )

        // Recipe name (required)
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

        // Description (optional)
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        // Ingredients (required), one per line or comma-separated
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

        // Cooking time in minutes (required, must be greater than 0)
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

        // Category dropdown (required). Uses a plain DropdownMenu, so no menuAnchor is needed.
        Box(modifier = Modifier.fillMaxWidth()) {
            // Read-only field that displays the selected category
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

            // The list of categories; choosing one stores it and closes the menu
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

        // Image URL (optional), shown on the Recipe Details screen
        OutlinedTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = { Text("Image URL (optional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Submit button: label changes depending on the mode
        Button(
            onClick = { submit() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isEditing) "Save Changes" else "Add Recipe")
        }
    }
}