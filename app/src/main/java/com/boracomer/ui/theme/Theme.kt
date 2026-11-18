package com.boracomer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = ChiliRedDark,
    secondary = LeafGreenDark,
    tertiary = LeafGreenDark,
    background = WarmSurfaceDark,
    surface = WarmSurfaceDark,
)

private val LightColorScheme = lightColorScheme(
    primary = ChiliRed,
    secondary = LeafGreen,
    tertiary = LeafGreen,
    background = WarmSurface,
    surface = WarmSurface,
    onBackground = Charcoal,
    onSurface = Charcoal,
)

@Composable
fun BoraComerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
