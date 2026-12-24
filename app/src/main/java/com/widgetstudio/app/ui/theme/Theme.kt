package com.widgetstudio.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle

private val ExpressivePeachLightScheme = lightColorScheme(
    primary = ExpressivePeach,
    onPrimary = Color.White,
    primaryContainer = ExpressivePeachContainer,
    onPrimaryContainer = ExpressiveOnPeachContainer,
    secondary = ExpressivePeachHover,
    onSecondary = Color.White,
    secondaryContainer = ExpressivePeachLight,
    onSecondaryContainer = ExpressiveOnPeachContainer,
    tertiary = Color(0xFFC05238),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDBCF),
    onTertiaryContainer = Color(0xFF38140A),
    background = ExpressivePeachBackground,
    onBackground = ExpressivePeachOnSurface,
    surface = ExpressivePeachSurface,
    onSurface = ExpressivePeachOnSurface,
    surfaceVariant = ExpressivePeachSurfaceVariant,
    onSurfaceVariant = Color(0xFF5C3E35),
    outline = ExpressivePeachBorder,
    outlineVariant = Color(0xFFFFE0D4)
)

private val ExpressivePeachDarkScheme = darkColorScheme(
    primary = ExpressivePeachDark,
    onPrimary = Color(0xFF561F10),
    primaryContainer = ExpressivePeachDarkContainer,
    onPrimaryContainer = ExpressiveOnPeachDarkContainer,
    secondary = Color(0xFFFF9E80),
    onSecondary = Color(0xFF4C190D),
    secondaryContainer = Color(0xFF4A251C),
    onSecondaryContainer = Color(0xFFFFDBCF),
    tertiary = Color(0xFFFFB59D),
    onTertiary = Color(0xFF5C2314),
    tertiaryContainer = Color(0xFF482218),
    onTertiaryContainer = Color(0xFFFFDBCF),
    background = ExpressivePeachDarkBackground,
    onBackground = ExpressivePeachDarkOnSurface,
    surface = ExpressivePeachDarkSurface,
    onSurface = ExpressivePeachDarkOnSurface,
    surfaceVariant = ExpressivePeachDarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFD6BCB4),
    outline = ExpressivePeachDarkBorder,
    outlineVariant = Color(0xFF422C24)
)

@Composable
fun WidgetStudioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Default to false so the signature Material 3 Expressive Peach aesthetic is used
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ExpressivePeachDarkScheme
        else -> ExpressivePeachLightScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = WidgetStudioTypography
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides TextStyle(fontFamily = GoogleSans)
        ) {
            content()
        }
    }
}
