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

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimaryLight,
    onPrimary = OnEmeraldPrimaryLight,
    primaryContainer = EmeraldContainerLight,
    onPrimaryContainer = OnEmeraldContainerLight,
    secondary = SageSecondaryLight,
    onSecondary = OnSageSecondaryLight,
    secondaryContainer = SageContainerLight,
    onSecondaryContainer = OnSageContainerLight,
    tertiary = BrassTertiaryLight,
    onTertiary = OnBrassTertiaryLight,
    tertiaryContainer = BrassContainerLight,
    onTertiaryContainer = OnBrassTertiaryContainerLight,
    error = CrimsonErrorLight,
    onError = OnCrimsonErrorLight,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = OnCrimsonContainerLight,
    background = AlabasterBackground,
    onBackground = CharcoalInk,
    surface = PureLedgerWhite,
    onSurface = CharcoalInk,
    surfaceVariant = StoneSurfaceVariant,
    onSurfaceVariant = MutedSageText,
    outline = StrongOutlineLight,
    outlineVariant = HairlineOutlineLight,
    surfaceContainerLowest = PureLedgerWhite,
    surfaceContainerLow = Color(0xFFF2F5F0),
    surfaceContainer = Color(0xFFEAEFEA),
    surfaceContainerHigh = Color(0xFFE2E8E2)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = OnEmeraldPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = SageSecondaryDark,
    onSecondary = OnSageSecondaryDark,
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = OnSageContainerDark,
    tertiary = BrassTertiaryDark,
    onTertiary = OnBrassTertiaryDark,
    tertiaryContainer = BrassContainerDark,
    onTertiaryContainer = OnBrassTertiaryContainerDark,
    error = CrimsonErrorDark,
    onError = OnCrimsonErrorDark,
    errorContainer = CrimsonContainerDark,
    onErrorContainer = OnCrimsonContainerDark,
    background = ObsidianBackground,
    onBackground = WarmOffWhiteInk,
    surface = DarkCharcoalSurface,
    onSurface = WarmOffWhiteInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedSageText,
    outline = StrongOutlineDark,
    outlineVariant = HairlineOutlineDark,
    surfaceContainerLowest = Color(0xFF0A0F0D),
    surfaceContainerLow = Color(0xFF18221E),
    surfaceContainer = Color(0xFF1D2924),
    surfaceContainerHigh = Color(0xFF25332D)
)

@Immutable
data class FinControlColors(
    val healthy: Color,
    val warning: Color,
    val danger: Color,
    val income: Color
)

val LocalFinControlColors = staticCompositionLocalOf {
    FinControlColors(
        healthy = StatusHealthyLight,
        warning = StatusWarningLight,
        danger = StatusDangerLight,
        income = StatusIncomeLight
    )
}

private val FinControlShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FinControlTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        FinControlColors(
            healthy = StatusHealthyDark,
            warning = StatusWarningDark,
            danger = StatusDangerDark,
            income = StatusIncomeDark
        )
    } else {
        FinControlColors(
            healthy = StatusHealthyLight,
            warning = StatusWarningLight,
            danger = StatusDangerLight,
            income = StatusIncomeLight
        )
    }

    CompositionLocalProvider(LocalFinControlColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = FinControlShapes,
            content = content
        )
    }
}
