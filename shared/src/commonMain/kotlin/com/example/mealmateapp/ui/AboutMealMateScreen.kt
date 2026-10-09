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

private const val APP_VERSION = "1.0.0"
private const val DEVELOPER_NAME = "Youana"
private const val DEVELOPER_CONTACT = "mealMate@gmail.com"

private val features = listOf(
    "Create and manage recipes",
    "Organize recipes by category",
    "View recipe details",
    "Mark recipes as favorites",
    "Plan simple meals for students"
)

/**
 * "About Meal Mate" screen: a hero card with the logo, then section cards for features,
 * student focus and app information.
 *
 * Responsive: content is centered (max 840dp). On medium and wide windows the Features and
 * Made for Students cards sit side by side; on phones everything stacks.
 */
@Composable
fun AboutMealMateScreen(
    onBackClick: () -> Unit = {}
) {
    Scaffold(
        topBar = { MealMateTopBar(title = "About Meal Mate", onBackClick = onBackClick) }
    ) { padding ->
        ResponsiveContainer(modifier = Modifier.padding(padding), maxContentWidth = 840.dp) { widthClass ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HeroCard()

                if (widthClass == WidthClass.Compact) {
                    FeaturesCard()
                    StudentCard()
                } else {
                    // Two equal-height cards side by side
                    Row(
                        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        FeaturesCard(Modifier.weight(1f).fillMaxHeight())
                        StudentCard(Modifier.weight(1f).fillMaxHeight())
                    }
                }

                AppInfoCard()
            }
        }
    }
}

/** Circular "MM" badge used as the Meal Mate logo. */
@Composable
private fun MealMateLogo(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.size(96.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "MM",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

/** Logo, app name, tagline and short description on a warm tinted card. */
@Composable
private fun HeroCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MealMateLogo()
            Spacer(Modifier.height(16.dp))
            Text("Meal Mate", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Plan. Cook. Enjoy.",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Meal Mate is a student-focused meal planning and recipe management app. " +
                        "Save your favorite recipes, keep them organized, and always know what to cook next.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Main features as a checklist. [modifier] lets the caller set the card's size. */
@Composable
private fun FeaturesCard(modifier: Modifier = Modifier) {
    SectionCard(title = "Main Features", emoji = "✨", modifier = modifier) {
        features.forEach { feature ->
            Row {
                Text(
                    "✓",
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(10.dp))
                Text(feature, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Highlighted card explaining the student-focused purpose. */
@Composable
private fun StudentCard(modifier: Modifier = Modifier) {
    SectionCard(
        title = "Made for Students",
        emoji = "🎓",
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            "Meal Mate is designed to help students find and organize simple, " +
                    "convenient meal ideas. Quick recipes, easy ingredients, and a clear " +
                    "way to plan meals make eating well easier, even with a busy schedule " +
                    "and a tight budget.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/** Developer name, contact and version as labelled rows. */
@Composable
private fun AppInfoCard() {
    SectionCard(title = "App Information", emoji = "ℹ️") {
        InfoRow(label = "Developer", value = DEVELOPER_NAME)
        HorizontalDivider()
        InfoRow(label = "Contact", value = DEVELOPER_CONTACT)
        HorizontalDivider()
        InfoRow(label = "Version", value = APP_VERSION)
    }
}

/** One labelled row: label on the left (muted), value on the right. */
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
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}