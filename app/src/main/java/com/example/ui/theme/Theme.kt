package com.example.ui.theme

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
    primary = BotanicalSage,
    onPrimary = BotanicalAlabaster,
    primaryContainer = BotanicalLime,
    onPrimaryContainer = BotanicalMoss,
    secondary = BotanicalMoss,
    onSecondary = BotanicalAlabaster,
    secondaryContainer = BotanicalCream,
    onSecondaryContainer = BotanicalMoss,
    tertiary = BotanicalSage,
    onTertiary = BotanicalAlabaster,
    tertiaryContainer = BotanicalLime,
    onTertiaryContainer = BotanicalMoss,
    error = BotanicalAlertRedLight,
    onError = BotanicalAlabaster,
    errorContainer = BotanicalCream,
    onErrorContainer = BotanicalAlertRedLight,
    background = BotanicalAlabaster,
    onBackground = BotanicalMoss,
    surface = BotanicalAlabaster,
    onSurface = BotanicalMoss,
    surfaceVariant = BotanicalCream,
    onSurfaceVariant = BotanicalSage,
    outline = BotanicalSage.copy(alpha = 0.50f),
    outlineVariant = BotanicalSage.copy(alpha = 0.24f),
    surfaceContainerLowest = BotanicalAlabaster,
    surfaceContainerLow = BotanicalAlabaster,
    surfaceContainer = BotanicalCream,
    surfaceContainerHigh = BotanicalCream
)

private val XpendDarkColorScheme = darkColorScheme(
    primary = BotanicalLime,
    onPrimary = BotanicalMoss,
    primaryContainer = BotanicalSage,
    onPrimaryContainer = BotanicalLime,
    secondary = BotanicalCream,
    onSecondary = BotanicalMoss,
    secondaryContainer = BotanicalSage,
    onSecondaryContainer = BotanicalAlabaster,
    tertiary = BotanicalLime,
    onTertiary = BotanicalMoss,
    tertiaryContainer = BotanicalSage,
    onTertiaryContainer = BotanicalCream,
    error = BotanicalAlertRedDark,
    onError = BotanicalMoss,
    errorContainer = BotanicalSage,
    onErrorContainer = BotanicalAlertRedDark,
    background = BotanicalMoss,
    onBackground = BotanicalAlabaster,
    surface = BotanicalSage,
    onSurface = BotanicalAlabaster,
    surfaceVariant = BotanicalSage,
    onSurfaceVariant = BotanicalCream,
    outline = BotanicalLime.copy(alpha = 0.45f),
    outlineVariant = BotanicalLime.copy(alpha = 0.22f),
    surfaceContainerLowest = BotanicalMoss,
    surfaceContainerLow = BotanicalMoss,
    surfaceContainer = BotanicalSage,
    surfaceContainerHigh = BotanicalSage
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
    val amber: Color,
    val lime: Color = BotanicalLime,
    val onLime: Color = BotanicalMoss,
    val onAccent: Color = BotanicalAlabaster,
    val expenseInk: Color = BotanicalSage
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
        amber = XpendLightAmber,
        lime = BotanicalLime,
        onLime = BotanicalMoss,
        onAccent = BotanicalAlabaster,
        expenseInk = BotanicalSage
    )
}

val LocalFinControlColors = staticCompositionLocalOf {
    FinControlColors(
        healthy = XpendLightMint,
        warning = XpendLightAmber,
        danger = XpendLightRose,
        income = XpendLightMint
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
    darkTheme: Boolean = false,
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
            amber = XpendDarkAmber,
            lime = BotanicalLime,
            onLime = BotanicalMoss,
            onAccent = BotanicalMoss,
            expenseInk = BotanicalCream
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
            amber = XpendLightAmber,
            lime = BotanicalLime,
            onLime = BotanicalMoss,
            onAccent = BotanicalAlabaster,
            expenseInk = BotanicalSage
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
