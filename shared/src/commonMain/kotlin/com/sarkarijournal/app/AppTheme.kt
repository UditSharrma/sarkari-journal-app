package com.sarkarijournal.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object BrandColors {
    val Yellow = Color(0xFFFFD600)
    val Black = Color(0xFF151515)
    val White = Color(0xFFFFFFFF)
    val Background = Color(0xFFF7F7F7)
    val Gray = Color(0xFF757575)
    val Border = Color(0xFFE5E5E5)
    val LightYellow = Color(0xFFFFF5BF)
    val GoldText = Color(0xFF806600)
}

private val JournalColorScheme = lightColorScheme(
    primary = BrandColors.Yellow,
    onPrimary = BrandColors.Black,
    secondary = BrandColors.Black,
    onSecondary = BrandColors.White,
    background = BrandColors.Background,
    onBackground = BrandColors.Black,
    surface = BrandColors.White,
    onSurface = BrandColors.Black,
    outline = BrandColors.Border
)

@Composable
fun SarkariJournalTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JournalColorScheme,
        content = content
    )
}