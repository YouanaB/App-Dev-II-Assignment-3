package com.example.mealmateapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.example.mealmateapp.model.Recipe

/** Emoji used as a simple "icon" for each category (no icon library needed). */
fun categoryEmoji(category: String): String = when (category) {
    "Breakfast" -> "🍳"
    "Lunch" -> "🥪"
    "Dinner" -> "🍝"
    "Snack" -> "🍿"
    "Dessert" -> "🍰"
    "Drink" -> "🥤"
    else -> "🍽️"
}

/** Colored top bar shared by every screen. Pass [onBackClick] to show a back arrow. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealMateTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            if (onBackClick != null) {
                TopBarAction(text = "←", onClick = onBackClick, fontSize = 24.sp)
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

/** Text button styled for use on the colored top bar (white text). */
@Composable
fun TopBarAction(
    text: String,
    onClick: () -> Unit,
    fontSize: TextUnit = TextUnit.Unspecified
) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary)
    ) {
        Text(text, fontSize = fontSize, fontWeight = FontWeight.SemiBold)
    }
}

/** Emoji plus title, used as a heading inside cards and sections. */
@Composable
fun SectionHeading(emoji: String, title: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}

/**
 * Rounded white card with a heading, used to group related content
 * (form sections, About sections). Children are spaced 12dp apart.
 */
@Composable
fun SectionCard(
    title: String,
    emoji: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeading(emoji = emoji, title = title)
            content()
        }
    }
}

/** Small rounded label, used for category and cooking time. */
@Composable
fun InfoPill(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
        contentColor = contentColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

/** Round heart badge placed on top of a recipe image for favorite recipes. */
@Composable
fun FavoriteBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        shadowElevation = 2.dp
    ) {
        Text(
            "♥",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

/**
 * The recipe picture. While loading, on error, or when there is no URL, it shows the
 * category emoji on a tinted background instead. The size comes from the caller's [modifier].
 */
@Composable
fun RecipeImage(
    recipe: Recipe,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (recipe.imageUrl.isBlank()) {
            ImagePlaceholder(recipe.category)
        } else {
            SubcomposeAsyncImage(
                model = recipe.imageUrl,
                contentDescription = recipe.name,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
                loading = { ImagePlaceholder(recipe.category) },
                error = { ImagePlaceholder(recipe.category) }
            )
        }
    }
}

@Composable
private fun ImagePlaceholder(category: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(categoryEmoji(category), fontSize = 44.sp)
    }
}