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

/** Every screen in the app. RecipeDetails carries the recipe ID as its parameter. */
sealed class Screen {
    data object MyRecipes : Screen()
    data object AddRecipe : Screen()
    data object About : Screen()
    data class RecipeDetails(val recipeId: String) : Screen()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.MyRecipes) }

    when (val screen = currentScreen) {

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

        Screen.AddRecipe -> Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("New Recipe") },
                    navigationIcon = {
                        TextButton(onClick = { currentScreen = Screen.MyRecipes }) {
                            Text("←", fontSize = 24.sp)
                        }
                    }
                )
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                AddRecipeScreen(
                    onRecipeAdded = { currentScreen = Screen.MyRecipes }
                )
            }
        }

        Screen.About -> AboutMealMateScreen(
            onBackClick = { currentScreen = Screen.MyRecipes }
        )

        is Screen.RecipeDetails -> RecipeDetailsScreen(
            recipeId = screen.recipeId,
            onBackClick = { currentScreen = Screen.MyRecipes }
        )
    }
}