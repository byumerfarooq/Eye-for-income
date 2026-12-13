package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val XpendLightColorScheme = lightColorScheme(
    primary = XpendLightPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF4C1D95),
    secondary = XpendLightCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = XpendLightMint,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF065F46),
    error = XpendLightRose,
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337),
    background = XpendLightCanvas,
    onBackground = XpendLightTextPrimary,
    surface = Color.White,
    onSurface = XpendLightTextPrimary,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = XpendLightTextSecondary,
    outline = XpendLightGlassBorderStrong,
    outlineVariant = XpendLightGlassBorder,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFF1F5F9),
    surfaceContainerHigh = Color(0xFFE2E8F0)
)

private val XpendDarkColorScheme = darkColorScheme(
    primary = XpendDarkPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2E1065),
    onPrimaryContainer = Color(0xFFDDD6FE),
    secondary = XpendDarkCyan,
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = Color(0xFFBAE6FD),
    tertiary = XpendDarkMint,
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = Color(0xFF064E3B),
    onTertiaryContainer = Color(0xFFA7F3D0),
    error = XpendDarkRose,
    onError = Color(0xFF4C0519),
    errorContainer = Color(0xFF4C0519),
    onErrorContainer = Color(0xFFFECDD3),
    background = XpendDarkCanvas,
    onBackground = XpendDarkTextPrimary,
    surface = Color(0xFF131A34),
    onSurface = XpendDarkTextPrimary,
    surfaceVariant = Color(0xFF182244),
    onSurfaceVariant = XpendDarkTextSecondary,
    outline = XpendDarkGlassBorderStrong,
    outlineVariant = XpendDarkGlassBorder,
    surfaceContainerLowest = Color(0xFF070A16),
    surfaceContainerLow = Color(0xFF10172E),
    surfaceContainer = Color(0xFF151E3B),
    surfaceContainerHigh = Color(0xFF1C274C)
)

@Immutable
data class XpendExtendedColors(
    val isDark: Boolean,
    val canvasTop: Color,
    val canvasBottom: Color,
    val glassBg: Color,
    val glassElevated: Color,
    val glassSubtle: Color,
    val glassBorder: Color,
    val glassBorderStrong: Color,
    val heroStart: Color,
    val heroMid: Color,
    val heroEnd: Color,
    val navBg: Color,
    val inputBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val mint: Color,
    val rose: Color,
    val purple: Color,
    val cyan: Color,
    val amber: Color
)

@Immutable
data class FinControlColors(
    val healthy: Color,
    val warning: Color,
    val danger: Color,
    val income: Color
)

val LocalXpendColors = staticCompositionLocalOf {
    XpendExtendedColors(
        isDark = true,
        canvasTop = XpendDarkCanvasTop,
        canvasBottom = XpendDarkCanvasBottom,
        glassBg = XpendDarkGlassBg,
        glassElevated = XpendDarkGlassElevated,
        glassSubtle = XpendDarkGlassSubtle,
        glassBorder = XpendDarkGlassBorder,
        glassBorderStrong = XpendDarkGlassBorderStrong,
        heroStart = XpendDarkHeroStart,
        heroMid = XpendDarkHeroMid,
        heroEnd = XpendDarkHeroEnd,
        navBg = XpendDarkNavBg,
        inputBg = XpendDarkInputBg,
        textPrimary = XpendDarkTextPrimary,
        textSecondary = XpendDarkTextSecondary,
        textMuted = XpendDarkTextMuted,
        mint = XpendDarkMint,
        rose = XpendDarkRose,
        purple = XpendDarkPurple,
        cyan = XpendDarkCyan,
        amber = XpendDarkAmber
    )
}

val LocalFinControlColors = staticCompositionLocalOf {
    FinControlColors(
        healthy = XpendDarkMint,
        warning = XpendDarkAmber,
        danger = XpendDarkRose,
        income = XpendDarkMint
    )
}

private val XpendShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun FinControlTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) XpendDarkColorScheme else XpendLightColorScheme
    val xpendColors = if (darkTheme) {
        XpendExtendedColors(
            isDark = true,
            canvasTop = XpendDarkCanvasTop,
            canvasBottom = XpendDarkCanvasBottom,
            glassBg = XpendDarkGlassBg,
            glassElevated = XpendDarkGlassElevated,
            glassSubtle = XpendDarkGlassSubtle,
            glassBorder = XpendDarkGlassBorder,
            glassBorderStrong = XpendDarkGlassBorderStrong,
            heroStart = XpendDarkHeroStart,
            heroMid = XpendDarkHeroMid,
            heroEnd = XpendDarkHeroEnd,
            navBg = XpendDarkNavBg,
            inputBg = XpendDarkInputBg,
            textPrimary = XpendDarkTextPrimary,
            textSecondary = XpendDarkTextSecondary,
            textMuted = XpendDarkTextMuted,
            mint = XpendDarkMint,
            rose = XpendDarkRose,
            purple = XpendDarkPurple,
            cyan = XpendDarkCyan,
            amber = XpendDarkAmber
        )
    } else {
        XpendExtendedColors(
            isDark = false,
            canvasTop = XpendLightCanvasTop,
            canvasBottom = XpendLightCanvasBottom,
            glassBg = XpendLightGlassBg,
            glassElevated = XpendLightGlassElevated,
            glassSubtle = XpendLightGlassSubtle,
            glassBorder = XpendLightGlassBorder,
            glassBorderStrong = XpendLightGlassBorderStrong,
            heroStart = XpendLightHeroStart,
            heroMid = XpendLightHeroMid,
            heroEnd = XpendLightHeroEnd,
            navBg = XpendLightNavBg,
            inputBg = XpendLightInputBg,
            textPrimary = XpendLightTextPrimary,
            textSecondary = XpendLightTextSecondary,
            textMuted = XpendLightTextMuted,
            mint = XpendLightMint,
            rose = XpendLightRose,
            purple = XpendLightPurple,
            cyan = XpendLightCyan,
            amber = XpendLightAmber
        )
    }

    val extendedLegacy = FinControlColors(
        healthy = xpendColors.mint,
        warning = xpendColors.amber,
        danger = xpendColors.rose,
        income = xpendColors.mint
    )

    CompositionLocalProvider(
        LocalXpendColors provides xpendColors,
        LocalFinControlColors provides extendedLegacy
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = XpendShapes,
            content = content
        )
    }
}
