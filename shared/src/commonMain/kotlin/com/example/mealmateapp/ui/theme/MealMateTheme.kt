package com.example.mealmateapp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Friendly berry palette: berry pink (primary), teal (secondary), soft blush background. */
private val MealMateColors = lightColorScheme(
    primary = Color(0xFFC2185B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD9E3),
    onPrimaryContainer = Color(0xFF3E0021),
    secondary = Color(0xFF00796B),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB2DFDB),
    onSecondaryContainer = Color(0xFF00201C),
    tertiary = Color(0xFF8B6B00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE08A),
    onTertiaryContainer = Color(0xFF271D00),
    background = Color(0xFFFFF7F9),
    onBackground = Color(0xFF261A1D),
    surface = Color.White,
    onSurface = Color(0xFF261A1D),
    surfaceVariant = Color(0xFFF6DEE4),
    onSurfaceVariant = Color(0xFF524347),
    outline = Color(0xFF85737A),
    outlineVariant = Color(0xFFD8C2C8),
    // Pink-tinted surfaces for dialogs and dropdown menus (otherwise they use a default purple-grey)
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFF0F4),
    surfaceContainer = Color(0xFFFCEBF0),
    surfaceContainerHigh = Color(0xFFF8E5EA),
    surfaceContainerHighest = Color(0xFFF3DFE5)
)

/** Rounded corners used by cards, buttons, dialogs and fields. */
private val MealMateShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val baseTypography = Typography()

/** Default Material 3 typography with bolder headings for a friendlier look. */
private val MealMateTypography = Typography(
    headlineMedium = baseTypography.headlineMedium.copy(fontWeight = FontWeight.Bold),
    headlineSmall = baseTypography.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = baseTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = baseTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
)

/** App-wide theme. Wrap the whole app in this once (see App.kt). */
@Composable
fun MealMateTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MealMateColors,
        typography = MealMateTypography,
        shapes = MealMateShapes,
        content = content
    )
}