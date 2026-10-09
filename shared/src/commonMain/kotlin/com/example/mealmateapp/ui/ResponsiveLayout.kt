package com.example.mealmateapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Simple width categories used to switch layouts. Based on the window width in dp. */
enum class WidthClass { Compact, Medium, Expanded }

/**
 * Centers its content and limits it to [maxContentWidth], so screens stay readable on
 * wide desktop windows. On narrow screens the content simply fills the available width.
 *
 * The [content] lambda receives the current [WidthClass] (based on the full available
 * width, not the capped width) so screens can choose between layouts.
 */
@Composable
fun ResponsiveContainer(
    modifier: Modifier = Modifier,
    maxContentWidth: Dp = 720.dp,
    content: @Composable (WidthClass) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val widthClass = when {
            maxWidth < 600.dp -> WidthClass.Compact
            maxWidth < 840.dp -> WidthClass.Medium
            else -> WidthClass.Expanded
        }
        // widthIn(max) first, then fillMaxSize: fills the space, but never beyond the max width
        Box(modifier = Modifier.widthIn(max = maxContentWidth).fillMaxSize()) {
            content(widthClass)
        }
    }
}