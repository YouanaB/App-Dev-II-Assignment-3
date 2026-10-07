package com.example.mealmateapp.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.example.mealmateapp.ui.AboutMealMateScreen
import com.example.mealmateapp.ui.AddRecipeScreen
import com.example.mealmateapp.ui.MyRecipesScreen
import com.example.mealmateapp.ui.RecipeDetailsScreen

/**
 * Every screen in the app.
 *
 * A sealed class lets the navigation code use an exhaustive `when`, so the compiler
 * reports an error if a screen is added here but not handled in [AppNavigation].
 *
 * Screens that need data carry it as a parameter. Only the recipe id (a String) is passed,
 * never the whole Recipe. The destination screen looks the recipe up in RecipeProvider.
 */
sealed class Screen {
    /** Home screen: the list of saved recipes with search, filter, sort and delete. */
    data object MyRecipes : Screen()

    /** Form for adding a new recipe. */
    data object AddRecipe : Screen()

    /** Information page about the app (features, developer, version). */
    data object About : Screen()

    /** Details of one recipe. [recipeId] is the navigation parameter. */
    data class RecipeDetails(val recipeId: String) : Screen()

    /** Edit form for one recipe. [recipeId] is the navigation parameter. */
    data class EditRecipe(val recipeId: String) : Screen()
}

/**
 * Simple navigation for the whole app, without any navigation library.
 *
 * The current screen is held in a single piece of Compose state ([currentScreen]).
 * Changing that state makes Compose recompose and show the matching screen in the `when`.
 * Each screen receives callbacks (such as `onRecipeClick`) that set a new screen,
 * so the screens themselves do not need to know about navigation.
 *
 * Navigation flow:
 * ```
 * MyRecipes -> RecipeDetails -> EditRecipe -> back to RecipeDetails
 * MyRecipes -> AddRecipe     -> back to MyRecipes
 * MyRecipes -> About         -> back to MyRecipes
 * ```
 *
 * Limitations: there is no back stack, so the Android system back button is not handled
 * here. The in-app back arrows are used instead.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    // The screen currently shown. The app starts on the recipe list.
    var currentScreen by remember { mutableStateOf<Screen>(Screen.MyRecipes) }

    // Show the composable that matches the current screen.
    // `screen` is a smart-cast copy, so screens with parameters can read their recipeId.
    when (val screen = currentScreen) {

        // Recipe list: tapping a recipe opens its details (passing only the id),
        // the "+" button opens the add form, and "About" opens the about page.
        Screen.MyRecipes -> MyRecipesScreen(
            onRecipeClick = { recipeId ->
                currentScreen = Screen.RecipeDetails(recipeId)
            },
            onAddRecipeClick = {
                currentScreen = Screen.AddRecipe
            },
            onAboutClick = {
                currentScreen = Screen.About
            }
        )

        // Add form wrapped in its own Scaffold to provide a top bar with a back arrow.
        // After a recipe is added, the user returns to the recipe list.
        Screen.AddRecipe -> Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("New Recipe") },
                    navigationIcon = {
                        // Text-based back button, so no icon library is needed
                        TextButton(onClick = { currentScreen = Screen.MyRecipes }) {
                            Text("←", fontSize = 24.sp)
                        }
                    }
                )
            }
        ) { padding ->
            // Apply the Scaffold padding so the form does not sit under the top bar
            Box(modifier = Modifier.padding(padding)) {
                AddRecipeScreen(
                    onRecipeAdded = { currentScreen = Screen.MyRecipes }
                )
            }
        }

        // About page: the back arrow returns to the recipe list
        Screen.About -> AboutMealMateScreen(
            onBackClick = { currentScreen = Screen.MyRecipes }
        )

        // Recipe details: receives the recipe id and looks the recipe up itself.
        // Back returns to the list, and Edit opens the edit form for the same recipe.
        is Screen.RecipeDetails -> RecipeDetailsScreen(
            recipeId = screen.recipeId,
            onBackClick = { currentScreen = Screen.MyRecipes },
            onEditClick = { currentScreen = Screen.EditRecipe(screen.recipeId) }
        )

        // Edit form: reuses AddRecipeScreen in edit mode by passing the recipe id,
        // which pre-fills the form. Both Save and the back arrow return to the
        // details screen of the same recipe, which shows the updated data.
        is Screen.EditRecipe -> Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Edit Recipe") },
                    navigationIcon = {
                        TextButton(
                            onClick = { currentScreen = Screen.RecipeDetails(screen.recipeId) }
                        ) {
                            Text("←", fontSize = 24.sp)
                        }
                    }
                )
            }
        ) { padding ->
            // Apply the Scaffold padding so the form does not sit under the top bar
            Box(modifier = Modifier.padding(padding)) {
                AddRecipeScreen(
                    recipeId = screen.recipeId,
                    onRecipeAdded = { currentScreen = Screen.RecipeDetails(screen.recipeId) }
                )
            }
        }
    }
}