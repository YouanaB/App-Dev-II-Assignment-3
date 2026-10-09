package com.example.mealmateapp.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mealmateapp.data.RecipeProvider
import com.example.mealmateapp.model.Recipe

/** Fixed list of categories the user can pick from. */
private val categories = listOf("Breakfast", "Lunch", "Dinner", "Snack", "Dessert", "Drink")

/** Corner shape shared by every input field in the form. */
private val fieldShape = RoundedCornerShape(12.dp)

/**
 * Form used for both adding and editing a recipe.
 * [recipeId] is null in add mode, or the id of the recipe to edit in edit mode.
 * [onRecipeAdded] is called after a successful save.
 *
 * Fields are grouped into Basics, Ingredients, Details and Photo cards. The form is
 * scrollable, centered and limited to 680dp wide.
 */
@Composable
fun AddRecipeScreen(
    recipeId: String? = null,
    onRecipeAdded: () -> Unit = {}
) {
    val existing = recipeId?.let { RecipeProvider.getRecipeById(it) }
    val isEditing = existing != null

    // Form state, pre-filled when editing
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var ingredients by remember { mutableStateOf(existing?.ingredients ?: "") }
    var cookingTime by remember { mutableStateOf(existing?.cookingTime?.toString() ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: "") }
    var imageUrl by remember { mutableStateOf(existing?.imageUrl ?: "") }
    var showErrors by remember { mutableStateOf(false) }

    // Validation
    val cookingTimeValue = cookingTime.toIntOrNull()
    val nameError = name.isBlank()
    val ingredientsError = ingredients.isBlank()
    val timeError = cookingTimeValue == null || cookingTimeValue <= 0
    val categoryError = category.isBlank()
    val hasErrors = nameError || ingredientsError || timeError || categoryError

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
        if (hasErrors) return

        if (existing != null) {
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

    ResponsiveContainer(maxContentWidth = 680.dp) { widthClass ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                if (isEditing) "Update the details below and save your changes."
                else "Fill in the details to save a new meal idea.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Summary shown after a failed save attempt
            if (showErrors && hasErrors) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ) {
                    Text(
                        "⚠️  Please fix the highlighted fields.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            SectionCard(title = "Basics", emoji = "📝") {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Recipe name *") },
                    isError = showErrors && nameError,
                    supportingText = { if (showErrors && nameError) Text("Name is required") },
                    singleLine = true,
                    shape = fieldShape,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    minLines = 2,
                    shape = fieldShape,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SectionCard(title = "Ingredients", emoji = "🥕") {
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
                    shape = fieldShape,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SectionCard(title = "Details", emoji = "⏱️") {
                // Phones: stacked. Wider windows: side by side.
                if (widthClass == WidthClass.Compact) {
                    CookingTimeField(
                        value = cookingTime,
                        onValueChange = { cookingTime = it },
                        showError = showErrors && timeError,
                        modifier = Modifier.fillMaxWidth()
                    )
                    CategoryDropdown(
                        category = category,
                        onCategorySelected = { category = it },
                        showError = showErrors && categoryError,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        CookingTimeField(
                            value = cookingTime,
                            onValueChange = { cookingTime = it },
                            showError = showErrors && timeError,
                            modifier = Modifier.weight(1f)
                        )
                        CategoryDropdown(
                            category = category,
                            onCategorySelected = { category = it },
                            showError = showErrors && categoryError,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            SectionCard(title = "Photo", emoji = "📷") {
                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("Image URL (optional)") },
                    supportingText = { Text("Paste a direct https:// link to a picture") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine = true,
                    shape = fieldShape,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Prominent submit button
            Button(
                onClick = { submit() },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(
                    if (isEditing) "Save Changes" else "Add Recipe",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

/** Numeric cooking time input (digits only). */
@Composable
private fun CookingTimeField(
    value: String,
    onValueChange: (String) -> Unit,
    showError: Boolean,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> if (input.all { it.isDigit() }) onValueChange(input) },
        label = { Text("Cooking time (min) *") },
        isError = showError,
        supportingText = { if (showError) Text("Enter a time greater than 0") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        shape = fieldShape,
        modifier = modifier
    )
}

/** Read-only category field that opens a plain DropdownMenu. */
@Composable
private fun CategoryDropdown(
    category: String,
    onCategorySelected: (String) -> Unit,
    showError: Boolean,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        OutlinedTextField(
            value = category,
            onValueChange = {},
            readOnly = true,
            label = { Text("Category *") },
            trailingIcon = { Text(if (expanded) "▲" else "▼") },
            isError = showError,
            supportingText = { if (showError) Text("Please select a category") },
            shape = fieldShape,
            modifier = Modifier.fillMaxWidth()
        )

        // Transparent layer so a tap anywhere on the field opens the menu
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { expanded = true }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            categories.forEach { option ->
                DropdownMenuItem(
                    text = { Text("${categoryEmoji(option)}  $option") },
                    onClick = {
                        onCategorySelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}