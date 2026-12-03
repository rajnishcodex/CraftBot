package com.craftbot.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CraftBotColors = darkColorScheme()

@Composable
fun CraftBotTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CraftBotColors,
        content = content
    )
}
