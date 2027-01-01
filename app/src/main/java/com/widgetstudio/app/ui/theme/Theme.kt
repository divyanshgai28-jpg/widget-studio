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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import com.widgetstudio.app.model.AppThemeMode

@Immutable
data class StudioPalette(
    val isDark: Boolean,
    val accentStart: Color,
    val accentMid: Color,
    val accentEnd: Color,
    val cardBorder: Color,
    val navBarBg: Color,
    val navBarActivePill: Color,
    val navBarActiveContent: Color,
    val userBubbleBg: Color,
    val userBubbleText: Color,
    val stageBackdropTop: Color,
    val stageBackdropBottom: Color,
    val tonePrimary: Color,
    val toneSecondary: Color,
    val toneTertiary: Color,
    val toneCoral: Color
)

val LocalStudioPalette = staticCompositionLocalOf {
    StudioPalette(
        isDark = false,
        accentStart = AuroraCoralWarm,
        accentMid = AuroraMagenta,
        accentEnd = AuroraViolet,
        cardBorder = AuroraLightOutlineSoft,
        navBarBg = Color.White,
        navBarActivePill = AuroraLightInk,
        navBarActiveContent = Color.White,
        userBubbleBg = AuroraIndigo,
        userBubbleText = Color.White,
        stageBackdropTop = Color(0xFFE7E2F4),
        stageBackdropBottom = Color(0xFFF3EBF3),
        tonePrimary = ToneIrisLight,
        toneSecondary = AuroraLightInk,
        toneTertiary = ToneMintLight,
        toneCoral = ToneCoralLight
    )
}

private val AuroraLightScheme = lightColorScheme(
    primary = AuroraLightInk,
    onPrimary = Color.White,
    primaryContainer = ToneIrisContainerLight,
    onPrimaryContainer = Color(0xFF1F1254),
    secondary = ToneIrisLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8E4F3),
    onSecondaryContainer = AuroraLightInk,
    tertiary = ToneMintLight,
    onTertiary = Color.White,
    tertiaryContainer = ToneMintContainerLight,
    onTertiaryContainer = Color(0xFF002117),
    background = AuroraLightBg,
    onBackground = AuroraLightInk,
    surface = AuroraLightSurface,
    onSurface = AuroraLightInk,
    surfaceVariant = AuroraLightCardHigh,
    onSurfaceVariant = AuroraLightInkMuted,
    surfaceContainerLowest = AuroraLightCardLowest,
    surfaceContainerLow = AuroraLightCardLow,
    surfaceContainer = AuroraLightCard,
    surfaceContainerHigh = AuroraLightCardHigh,
    surfaceContainerHighest = AuroraLightCardHighest,
    outline = AuroraLightOutline,
    outlineVariant = AuroraLightOutlineSoft,
    error = ToneCoralLight,
    onError = Color.White,
    errorContainer = ToneCoralContainerLight,
    onErrorContainer = Color(0xFF410006)
)

private val AuroraDarkScheme = darkColorScheme(
    primary = Color(0xFFF4F1FA),
    onPrimary = AuroraObsidian,
    primaryContainer = ToneIrisContainerDark,
    onPrimaryContainer = Color(0xFFE9E2FF),
    secondary = ToneIrisDark,
    onSecondary = Color(0xFF1F134D),
    secondaryContainer = AuroraDarkCardHighest,
    onSecondaryContainer = AuroraDarkInk,
    tertiary = ToneMintDark,
    onTertiary = Color(0xFF00382B),
    tertiaryContainer = ToneMintContainerDark,
    onTertiaryContainer = Color(0xFFB5F7E2),
    background = AuroraDarkBg,
    onBackground = AuroraDarkInk,
    surface = AuroraDarkSurface,
    onSurface = AuroraDarkInk,
    surfaceVariant = AuroraDarkCardHigh,
    onSurfaceVariant = AuroraDarkInkMuted,
    surfaceContainerLowest = AuroraDarkCardLowest,
    surfaceContainerLow = AuroraDarkCardLow,
    surfaceContainer = AuroraDarkCard,
    surfaceContainerHigh = AuroraDarkCardHigh,
    surfaceContainerHighest = AuroraDarkCardHighest,
    outline = AuroraDarkOutline,
    outlineVariant = AuroraDarkOutlineSoft,
    error = ToneCoralDark,
    onError = Color(0xFF5A0A14),
    errorContainer = ToneCoralContainerDark,
    onErrorContainer = Color(0xFFFFDADE)
)

private val PeachLightScheme = lightColorScheme(
    primary = PeachPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = PeachContainerLight,
    onPrimaryContainer = PeachOnContainerLight,
    secondary = Color(0xFF77574C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF5DFD6),
    onSecondaryContainer = Color(0xFF2C160D),
    tertiary = ToneMintLight,
    onTertiary = Color.White,
    tertiaryContainer = ToneMintContainerLight,
    onTertiaryContainer = Color(0xFF002117),
    background = Color(0xFFFBF5F2),
    onBackground = Color(0xFF231915),
    surface = Color(0xFFFBF5F2),
    onSurface = Color(0xFF231915),
    surfaceVariant = Color(0xFFF3E7E1),
    onSurfaceVariant = Color(0xFF5D4C45),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF7ECE7),
    surfaceContainerHigh = Color(0xFFF0E1DA),
    surfaceContainerHighest = Color(0xFFE9D7CF),
    outline = Color(0xFFD8C5BC),
    outlineVariant = Color(0xFFE9DBD4),
    error = ToneCoralLight,
    onError = Color.White,
    errorContainer = ToneCoralContainerLight,
    onErrorContainer = Color(0xFF410002)
)

private val PeachDarkScheme = darkColorScheme(
    primary = PeachPrimaryDark,
    onPrimary = Color(0xFF591600),
    primaryContainer = PeachContainerDark,
    onPrimaryContainer = PeachOnContainerDark,
    secondary = Color(0xFFE7BDB0),
    onSecondary = Color(0xFF442A21),
    secondaryContainer = Color(0xFF5D4035),
    onSecondaryContainer = Color(0xFFFFDBCE),
    tertiary = ToneMintDark,
    onTertiary = Color(0xFF00382B),
    tertiaryContainer = ToneMintContainerDark,
    onTertiaryContainer = Color(0xFFB5F7E2),
    background = Color(0xFF16100D),
    onBackground = Color(0xFFF2E0D9),
    surface = Color(0xFF16100D),
    onSurface = Color(0xFFF2E0D9),
    surfaceVariant = Color(0xFF312621),
    onSurfaceVariant = Color(0xFFD1BCB3),
    surfaceContainerLowest = Color(0xFF100B09),
    surfaceContainerLow = Color(0xFF1F1713),
    surfaceContainer = Color(0xFF261D19),
    surfaceContainerHigh = Color(0xFF312621),
    surfaceContainerHighest = Color(0xFF3C302A),
    outline = Color(0xFF5C4B44),
    outlineVariant = Color(0xFF42342E),
    error = ToneCoralDark,
    onError = Color(0xFF5A0A14),
    errorContainer = ToneCoralContainerDark,
    onErrorContainer = Color(0xFFFFDAD6)
)

@Composable
fun WidgetStudioTheme(
    themeMode: AppThemeMode = AppThemeMode.AURORA,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current

    val colorScheme = when (themeMode) {
        AppThemeMode.AURORA -> if (darkTheme) AuroraDarkScheme else AuroraLightScheme
        AppThemeMode.PEACH -> if (darkTheme) PeachDarkScheme else PeachLightScheme
        AppThemeMode.DYNAMIC -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (darkTheme) AuroraDarkScheme else AuroraLightScheme
            }
        }
    }

    val extras = when (themeMode) {
        AppThemeMode.AURORA -> StudioPalette(
            isDark = darkTheme,
            accentStart = AuroraCoralWarm,
            accentMid = AuroraMagenta,
            accentEnd = AuroraViolet,
            cardBorder = if (darkTheme) AuroraDarkOutlineSoft else AuroraLightOutlineSoft,
            navBarBg = if (darkTheme) Color(0xFF1A1629) else Color.White,
            navBarActivePill = if (darkTheme) Color(0xFFF4F1FA) else AuroraIndigo,
            navBarActiveContent = if (darkTheme) AuroraObsidian else Color.White,
            userBubbleBg = if (darkTheme) Color(0xFF2A2444) else AuroraIndigo,
            userBubbleText = Color.White,
            stageBackdropTop = if (darkTheme) Color(0xFF1D1833) else Color(0xFFE7E2F4),
            stageBackdropBottom = if (darkTheme) Color(0xFF2A1934) else Color(0xFFF6E9F0),
            tonePrimary = if (darkTheme) ToneIrisDark else ToneIrisLight,
            toneSecondary = if (darkTheme) Color(0xFFE2DCF2) else AuroraLightInk,
            toneTertiary = if (darkTheme) ToneMintDark else ToneMintLight,
            toneCoral = if (darkTheme) ToneCoralDark else ToneCoralLight
        )
        AppThemeMode.PEACH -> StudioPalette(
            isDark = darkTheme,
            accentStart = Color(0xFFFF8F6B),
            accentMid = Color(0xFFF15F42),
            accentEnd = Color(0xFFD94C77),
            cardBorder = if (darkTheme) Color(0xFF42342E) else Color(0xFFE9DBD4),
            navBarBg = if (darkTheme) Color(0xFF241B17) else Color.White,
            navBarActivePill = if (darkTheme) PeachPrimaryDark else Color(0xFF2C1810),
            navBarActiveContent = if (darkTheme) Color(0xFF3E1000) else Color.White,
            userBubbleBg = if (darkTheme) Color(0xFF4A2B1F) else Color(0xFF2A1A14),
            userBubbleText = Color.White,
            stageBackdropTop = if (darkTheme) Color(0xFF2A1D18) else Color(0xFFF9E5DB),
            stageBackdropBottom = if (darkTheme) Color(0xFF352020) else Color(0xFFF3DDD6),
            tonePrimary = if (darkTheme) PeachPrimaryDark else PeachPrimaryLight,
            toneSecondary = if (darkTheme) Color(0xFFE7BDB0) else Color(0xFF5D4035),
            toneTertiary = if (darkTheme) ToneMintDark else ToneMintLight,
            toneCoral = if (darkTheme) ToneCoralDark else ToneCoralLight
        )
        AppThemeMode.DYNAMIC -> StudioPalette(
            isDark = darkTheme,
            accentStart = colorScheme.primary,
            accentMid = colorScheme.tertiary,
            accentEnd = colorScheme.secondary,
            cardBorder = colorScheme.outlineVariant.copy(alpha = if (darkTheme) 0.55f else 0.7f),
            navBarBg = colorScheme.surfaceContainerLow,
            navBarActivePill = colorScheme.primary,
            navBarActiveContent = colorScheme.onPrimary,
            userBubbleBg = colorScheme.primary,
            userBubbleText = colorScheme.onPrimary,
            stageBackdropTop = colorScheme.surfaceContainerHigh,
            stageBackdropBottom = colorScheme.primaryContainer.copy(alpha = if (darkTheme) 0.35f else 0.55f),
            tonePrimary = colorScheme.primary,
            toneSecondary = colorScheme.secondary,
            toneTertiary = colorScheme.tertiary,
            toneCoral = colorScheme.error
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = WidgetStudioTypography
    ) {
        CompositionLocalProvider(
            LocalStudioPalette provides extras,
            LocalTextStyle provides TextStyle(fontFamily = GoogleSans)
        ) {
            content()
        }
    }
}
