package com.widgetstudio.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle

private val HighContrastPeachLightScheme = lightColorScheme(
    primary = Color(0xFFA63D17),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCE),
    onPrimaryContainer = Color(0xFF3A0D00),
    secondary = Color(0xFF77574C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF4DED5),
    onSecondaryContainer = Color(0xFF2C160D),
    tertiary = Color(0xFF685E2C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF1E3A4),
    onTertiaryContainer = Color(0xFF211B00),
    background = Color(0xFFFFF8F5),
    onBackground = Color(0xFF231915),
    surface = Color(0xFFFFF8F5),
    onSurface = Color(0xFF231915),
    surfaceVariant = Color(0xFFF7E6DE),
    onSurfaceVariant = Color(0xFF53433D),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFDF0EA),
    surfaceContainer = Color(0xFFF7E6DE),
    surfaceContainerHigh = Color(0xFFEFE0D8),
    surfaceContainerHighest = Color(0xFFE8D7CF),
    outline = Color(0xFF85736C),
    outlineVariant = Color(0xFFD8C2B9),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val HighContrastPeachDarkScheme = darkColorScheme(
    primary = Color(0xFFFFB59B),
    onPrimary = Color(0xFF5E1800),
    primaryContainer = Color(0xFF832A08),
    onPrimaryContainer = Color(0xFFFFDBCE),
    secondary = Color(0xFFE7BDB0),
    onSecondary = Color(0xFF442A21),
    secondaryContainer = Color(0xFF5D4035),
    onSecondaryContainer = Color(0xFFFFDBCE),
    tertiary = Color(0xFFD4C78B),
    onTertiary = Color(0xFF383003),
    tertiaryContainer = Color(0xFF504717),
    onTertiaryContainer = Color(0xFFF1E3A4),
    background = Color(0xFF18120F),
    onBackground = Color(0xFFF1DFD8),
    surface = Color(0xFF18120F),
    onSurface = Color(0xFFF1DFD8),
    surfaceVariant = Color(0xFF332924),
    onSurfaceVariant = Color(0xFFD8C2B9),
    surfaceContainerLowest = Color(0xFF120D0A),
    surfaceContainerLow = Color(0xFF211916),
    surfaceContainer = Color(0xFF281F1B),
    surfaceContainerHigh = Color(0xFF332924),
    surfaceContainerHighest = Color(0xFF3E342F),
    outline = Color(0xFFA08D85),
    outlineVariant = Color(0xFF53433D),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun WidgetStudioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Enabled by default on Android 12+ so wallpaper Monet colors style the tablet app
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> HighContrastPeachDarkScheme
        else -> HighContrastPeachLightScheme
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
