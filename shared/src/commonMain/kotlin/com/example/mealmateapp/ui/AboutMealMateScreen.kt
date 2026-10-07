package com.example.mealmateapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Current app version shown on the About screen. Keep in sync with the app's real version. */
private const val APP_VERSION = "1.0.0"

/** Developer name shown in the App Information card. */
private const val DEVELOPER_NAME = "Youana"

/** Developer contact email shown in the App Information card. */
private const val DEVELOPER_CONTACT = "mealMate@gmail.com"

/** Main features of the app, displayed as a bulleted list in the Features card. */
private val features = listOf(
    "Create and manage recipes",
    "Organize recipes by category",
    "View recipe details",
    "Mark recipes as favorites",
    "Plan simple meals for students"
)

/**
 * "About Meal Mate" screen: a read-only information page about the app.
 *
 * It contains four cards stacked vertically inside a scrollable column:
 * 1. Header card: logo, app name, tagline and a short description.
 * 2. Features card: the main features of the app.
 * 3. Student card: explains that the app is designed for students.
 * 4. App information card: developer name, contact and version.
 *
 * The screen holds no state and does not use RecipeProvider. Colors and text styles come
 * from MaterialTheme so it matches the rest of the app.
 *
 * @param onBackClick callback invoked when the back arrow in the top bar is pressed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutMealMateScreen(
    onBackClick: () -> Unit = {}
) {
    // Scaffold provides the standard Material 3 layout: top bar plus content area
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About Meal Mate") },
                navigationIcon = {
                    // Text-based back button, so no icon library is needed
                    TextButton(onClick = onBackClick) {
                        Text("←", fontSize = 24.sp)
                    }
                }
            )
        }
    ) { padding ->
        // Scrollable column so all cards stay reachable on small screens or in landscape.
        // The Scaffold padding keeps the content from sitting under the top bar.
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HeaderCard()
            FeaturesCard()
            StudentCard()
            AppInfoCard()
        }
    }
}

/**
 * Circular "MM" badge used as the Meal Mate logo.
 * To use a real image from Compose resources, replace the body of this function
 * with an `Image(painterResource(...))`.
 */
@Composable
private fun MealMateLogo(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(96.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        // Center the initials inside the circle
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "MM",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

/**
 * Top card of the screen: logo, app name, tagline and a short description
 * explaining that Meal Mate is a student-focused meal planning and recipe management app.
 */
@Composable
private fun HeaderCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MealMateLogo()
            Spacer(Modifier.height(16.dp))
            // App name and tagline
            Text("Meal Mate", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Plan. Cook. Enjoy.",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            // Short app description
            Text(
                "Meal Mate is a student-focused meal planning and recipe management app. " +
                        "Save your favorite recipes, keep them organized, and always know what to cook next.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Card listing the main features of the app.
 * Each entry from the [features] list is shown as a bullet point.
 */
@Composable
private fun FeaturesCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Main Features", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            // One row per feature: a colored bullet followed by the feature text
            features.forEach { feature ->
                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text("•", color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text(feature, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

/**
 * Highlighted card explaining the student-focused purpose of the app.
 * Uses the theme's secondary container color so it stands out from the other cards.
 */
@Composable
private fun StudentCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Text color uses the matching "on" color so it stays readable on the container
            Text(
                "Made for Students",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Meal Mate is designed to help students find and organize simple, " +
                        "convenient meal ideas. Quick recipes, easy ingredients, and a clear " +
                        "way to plan meals make eating well easier, even with a busy schedule " +
                        "and a tight budget.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

/**
 * Card showing developer name, contact email and app version,
 * as labelled rows separated by dividers.
 */
@Composable
private fun AppInfoCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("App Information", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            InfoRow(label = "Developer", value = DEVELOPER_NAME)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            InfoRow(label = "Contact", value = DEVELOPER_CONTACT)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            InfoRow(label = "Version", value = APP_VERSION)
        }
    }
}

/**
 * A single labelled row: the label on the left (muted color) and the value on the right.
 *
 * @param label the name of the field, for example "Developer".
 * @param value the value to display, for example the developer's name.
 */
@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}