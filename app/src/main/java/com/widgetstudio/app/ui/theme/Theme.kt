package com.widgetstudio.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = OneUiBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF00488F),
    onPrimaryContainer = OneUiBlueLight,
    secondary = OneUiViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF4C3DA0),
    onSecondaryContainer = OneUiVioletLight,
    background = Color(0xFF10131A),
    surface = Color(0xFF181C26),
    onBackground = Color(0xFFE2E4EC),
    onSurface = Color(0xFFE2E4EC),
    surfaceVariant = Color(0xFF262C3B),
    onSurfaceVariant = Color(0xFFC3C7D4)
)

private val LightColorScheme = lightColorScheme(
    primary = OneUiBlue,
    onPrimary = Color.White,
    primaryContainer = OneUiBlueLight,
    onPrimaryContainer = Color(0xFF003063),
    secondary = OneUiViolet,
    onSecondary = Color.White,
    secondaryContainer = OneUiVioletLight,
    onSecondaryContainer = Color(0xFF2B1C78),
    background = Color(0xFFF7F8FC),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF191C22),
    onSurface = Color(0xFF191C22),
    surfaceVariant = Color(0xFFE4E7F2),
    onSurfaceVariant = Color(0xFF434753)
)

@Composable
fun WidgetStudioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
