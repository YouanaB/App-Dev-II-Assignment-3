package com.example.mealmateapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.mealmateapp.navigation.AppNavigation
import com.example.mealmateapp.ui.AddRecipeScreen
import org.jetbrains.compose.resources.painterResource

import mealmateapp.shared.generated.resources.Res
import mealmateapp.shared.generated.resources.compose_multiplatform

/**
 * Root composable of MealMate and the shared entry point for every platform.
 *
 * Each platform launcher (Android `MainActivity`, iOS view controller, desktop `main`,
 * and the web entry points) calls this function to start the app.
 *
 * It does two things:
 * 1. Wraps the whole app in [MaterialTheme], so every screen gets the same Material 3
 *    colors, typography and shapes.
 * 2. Shows [AppNavigation], which decides which screen is displayed (My Recipes,
 *    Add/Edit Recipe, Recipe Details or About).
 *
 * The app holds no state here. Recipe data lives in RecipeProvider, and the current
 * screen is held inside [AppNavigation].
 *
 * `@Preview` lets the IDE render this composable in its preview pane during development.
 */

import androidx.compose.runtime.Composable
import com.example.mealmateapp.navigation.AppNavigation
import com.example.mealmateapp.ui.theme.MealMateTheme

/** Root composable: applies the MealMate theme and starts the navigation. */
@Composable
@Preview
fun App() {
    MealMateTheme {
        AppNavigation()
    }
}