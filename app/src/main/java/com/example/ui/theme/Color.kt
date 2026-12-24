package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =============================================================================
// XPEND BOTANICAL & LIME FIVE-COLOR DESIGN SYSTEM
// =============================================================================

// Core User-Specified Five Colors
val BotanicalAlabaster = Color(0xFFFAFAF8) // Light canvas & Dark primary ink
val BotanicalCream = Color(0xFFF9F9D8)     // Light cards/surfaces & Dark secondary ink
val BotanicalSage = Color(0xFF456154)      // Sage forest accents, borders & Dark cards
val BotanicalMoss = Color(0xFF2E3B1E)      // Deep moss light ink & Dark canvas
val BotanicalLime = Color(0xFFEDF886)      // Electric lime highlights, CTAs & active states

// Alert-only Soft Red (reserved strictly for errors, over-budget & destructive actions)
val BotanicalAlertRedLight = Color(0xFFC94A4A)
val BotanicalAlertRedDark = Color(0xFFE57373)

// Dark Moss Theme Tokens
val XpendDarkCanvas = BotanicalMoss
val XpendDarkCanvasTop = BotanicalMoss
val XpendDarkCanvasBottom = BotanicalMoss
val XpendDarkGlassBg = BotanicalSage.copy(alpha = 0.86f)
val XpendDarkGlassElevated = BotanicalSage
val XpendDarkGlassSubtle = BotanicalMoss.copy(alpha = 0.44f)
val XpendDarkGlassBorder = BotanicalLime.copy(alpha = 0.24f)
val XpendDarkGlassBorderStrong = BotanicalLime.copy(alpha = 0.48f)
val XpendDarkHeroStart = BotanicalSage
val XpendDarkHeroMid = BotanicalMoss
val XpendDarkHeroEnd = BotanicalSage
val XpendDarkNavBg = BotanicalMoss.copy(alpha = 0.90f)
val XpendDarkInputBg = BotanicalMoss.copy(alpha = 0.78f)

val XpendDarkTextPrimary = BotanicalAlabaster
val XpendDarkTextSecondary = BotanicalCream
val XpendDarkTextMuted = BotanicalCream.copy(alpha = 0.68f)

val XpendDarkMint = BotanicalLime
val XpendDarkRose = BotanicalAlertRedDark
val XpendDarkPurple = BotanicalLime
val XpendDarkCyan = BotanicalCream
val XpendDarkAmber = BotanicalCream

// Light Theme Tokens (Default)
val XpendLightCanvas = BotanicalAlabaster
val XpendLightCanvasTop = BotanicalAlabaster
val XpendLightCanvasBottom = BotanicalCream.copy(alpha = 0.35f)
val XpendLightGlassBg = BotanicalCream
val XpendLightGlassElevated = BotanicalAlabaster
val XpendLightGlassSubtle = BotanicalSage.copy(alpha = 0.08f)
val XpendLightGlassBorder = BotanicalSage.copy(alpha = 0.22f)
val XpendLightGlassBorderStrong = BotanicalSage.copy(alpha = 0.50f)
val XpendLightHeroStart = BotanicalCream
val XpendLightHeroMid = BotanicalAlabaster
val XpendLightHeroEnd = BotanicalCream
val XpendLightNavBg = BotanicalAlabaster.copy(alpha = 0.90f)
val XpendLightInputBg = BotanicalAlabaster

val XpendLightTextPrimary = BotanicalMoss
val XpendLightTextSecondary = BotanicalSage
val XpendLightTextMuted = BotanicalSage.copy(alpha = 0.68f)

val XpendLightMint = BotanicalSage
val XpendLightRose = BotanicalAlertRedLight
val XpendLightPurple = BotanicalMoss
val XpendLightCyan = BotanicalSage
val XpendLightAmber = BotanicalSage

// Shared Brand Gradients / Accents mapped strictly to the 5-color palette
val XpendCtaViolet = BotanicalLime
val XpendCtaIndigo = BotanicalLime
val XpendCtaBlue = BotanicalSage
val XpendFabViolet = BotanicalLime
val XpendFabIndigo = BotanicalSage

// Distinct Multi-Color Palette reserved exclusively for Pie / Donut category visualization
val CategoryChartPalette = listOf(
    Color(0xFF8B5CF6),
    Color(0xFFF43F5E),
    Color(0xFF3B82F6),
    Color(0xFF38BDF8),
    Color(0xFF10E584),
    Color(0xFFFBBF24),
    Color(0xFFEC4899),
    Color(0xFF6366F1)
)

// =============================================================================
// XPEND SPLASH SCREEN THEME PALETTE (Prototype Light & Dark Ocean/Sky Tokens)
// =============================================================================

data class SplashThemePalette(
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val waveTopA: Color,
    val waveTopB: Color,
    val waveBotA: Color,
    val waveBotB: Color,
    val waveBotC: Color,
    val watermarkChart: Color,
    val watermarkWallet: Color,
    val walletDetail: Color,
    val cutout: Color,
    val wordmark: Color,
    val tagline: Color,
    val loaderTrack: Color,
    val loaderDeep: Color,
    val loaderLight: Color
)

val SplashLightPalette = SplashThemePalette(
    bgTop = Color(0xFFFFFFFF),
    bgMid = Color(0xFFF4FAFF),
    bgBottom = Color(0xFFE6F3FF),
    waveTopA = Color(0xFFCFE8FF),
    waveTopB = Color(0xFFB0DAFF),
    waveBotA = Color(0xFFA9D8FF),
    waveBotB = Color(0xFF7CC4FF),
    waveBotC = Color(0xFFD4ECFF),
    watermarkChart = Color(0xFFB8DDFD),
    watermarkWallet = Color(0xFF78BEFA),
    walletDetail = Color(0xFFE6F3FF),
    cutout = Color(0xFFF8FCFF),
    wordmark = Color(0xFF081B3B),
    tagline = Color(0xFF1E3A5F),
    loaderTrack = Color(0xFF0066CC).copy(alpha = 0.14f),
    loaderDeep = Color(0xFF0052CC),
    loaderLight = Color(0xFF00C6FF)
)

val SplashDarkPalette = SplashThemePalette(
    bgTop = Color(0xFF020E24),
    bgMid = Color(0xFF041838),
    bgBottom = Color(0xFF051F47),
    waveTopA = Color(0xFF082659),
    waveTopB = Color(0xFF051B42),
    waveBotA = Color(0xFF0A316B),
    waveBotB = Color(0xFF07224C),
    waveBotC = Color(0xFF041533),
    watermarkChart = Color(0xFF0D2B5C),
    watermarkWallet = Color(0xFF092B63),
    walletDetail = Color(0xFF061F45),
    cutout = Color(0xFF03122C),
    wordmark = Color(0xFFFFFFFF),
    tagline = Color(0xFFD4E4F7),
    loaderTrack = Color(0xFFFFFFFF).copy(alpha = 0.12f),
    loaderDeep = Color(0xFF0052CC),
    loaderLight = Color(0xFF00E5FF)
)

val SplashLogoBackStops = listOf(
    0.0f to Color(0xFF00D2FF),
    0.48f to Color(0xFF007BFF),
    1.0f to Color(0xFF003EB3)
)

val SplashLogoFrontStops = listOf(
    0.0f to Color(0xFF004EC7),
    0.45f to Color(0xFF008BFF),
    0.82f to Color(0xFF00C6FF),
    1.0f to Color(0xFF00D4FF)
)

// =============================================================================
// XPEND ONBOARDING (OB1/OB2) THEME PALETTE (Matches Approved Splash System)
// =============================================================================

data class OnboardingThemePalette(
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val glowPrimary: Color,
    val glowSecondary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val surfaceGlass: Color,
    val surfaceBorder: Color,
    val surfaceShadow: Color,
    val accentBlue: Color,
    val accentPrimary: Color,
    val ctaStart: Color,
    val ctaEnd: Color,
    val ctaShadow: Color,
    val dotInactive: Color,
    val dotGlow: Color,
    val cutout: Color,
    val connectorStroke: Color,
    val hubRingRest: Color,
    val hubRingPulse: Color,
    val badgeBgTint: Color
)

val OnboardingDarkPalette = OnboardingThemePalette(
    bgTop = Color(0xFF020817),
    bgMid = Color(0xFF061024),
    bgBottom = Color(0xFF040C1C),
    glowPrimary = Color(0xFF2563EB).copy(alpha = 0.16f),
    glowSecondary = Color(0xFF38BDF8).copy(alpha = 0.10f),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF94A3B8),
    surfaceGlass = Color(0xFF0F1D3A).copy(alpha = 0.72f),
    surfaceBorder = Color(0xFF94A3B8).copy(alpha = 0.16f),
    surfaceShadow = Color(0xFF000000).copy(alpha = 0.50f),
    accentBlue = Color(0xFF38BDF8),
    accentPrimary = Color(0xFF2563EB),
    ctaStart = Color(0xFF2563EB),
    ctaEnd = Color(0xFF0EA5E9),
    ctaShadow = Color(0xFF0EA5E9).copy(alpha = 0.45f),
    dotInactive = Color(0xFF94A3B8).copy(alpha = 0.28f),
    dotGlow = Color(0xFF38BDF8).copy(alpha = 0.45f),
    cutout = Color(0xFF040E21),
    connectorStroke = Color(0xFF38BDF8).copy(alpha = 0.34f),
    hubRingRest = Color(0xFF2563EB).copy(alpha = 0.08f),
    hubRingPulse = Color(0xFF38BDF8).copy(alpha = 0.14f),
    badgeBgTint = Color(0xFF2563EB).copy(alpha = 0.16f)
)

val OnboardingLightPalette = OnboardingThemePalette(
    bgTop = Color(0xFFFFFFFF),
    bgMid = Color(0xFFF8FAFC),
    bgBottom = Color(0xFFF1F5F9),
    glowPrimary = Color(0xFF2563EB).copy(alpha = 0.07f),
    glowSecondary = Color(0xFF0284C7).copy(alpha = 0.06f),
    textPrimary = Color(0xFF0B1528),
    textSecondary = Color(0xFF475569),
    surfaceGlass = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    surfaceBorder = Color(0xFF0F172A).copy(alpha = 0.08f),
    surfaceShadow = Color(0xFF0F172A).copy(alpha = 0.12f),
    accentBlue = Color(0xFF0284C7),
    accentPrimary = Color(0xFF2563EB),
    ctaStart = Color(0xFF2563EB),
    ctaEnd = Color(0xFF0284C7),
    ctaShadow = Color(0xFF2563EB).copy(alpha = 0.38f),
    dotInactive = Color(0xFF0F172A).copy(alpha = 0.16f),
    dotGlow = Color(0xFF38BDF8).copy(alpha = 0.40f),
    cutout = Color(0xFFF8FAFC),
    connectorStroke = Color(0xFF2563EB).copy(alpha = 0.28f),
    hubRingRest = Color(0xFF2563EB).copy(alpha = 0.08f),
    hubRingPulse = Color(0xFF38BDF8).copy(alpha = 0.14f),
    badgeBgTint = Color(0xFF2563EB).copy(alpha = 0.10f)
)

// Semantic ecosystem node colors (shared across Light & Dark onboarding)
val EcosystemBankStart = Color(0xFF38BDF8)
val EcosystemBankEnd = Color(0xFF2563EB)
val EcosystemIncomeGreen = Color(0xFF10B981)
val EcosystemExpenseRose = Color(0xFFF43F5E)
val EcosystemWalletTintBg = Color(0xFF38BDF8)

// =============================================================================
// XPEND ONBOARDING OB2 PALETTE & VISUAL TOKENS (AI, Voice, Goals & Growth)
// =============================================================================

data class Ob2VisualTokens(
    val bubbleUser: Color,
    val bubbleAi: Color,
    val bubbleAiBorder: Color,
    val ringTrack: Color,
    val chartAreaStart: Color,
    val chartLineStart: Color,
    val chartLineEnd: Color,
    val chartDotHalo: Color,
    val chartDotCore: Color,
    val liveDot: Color,
    val checkBg: Color,
    val voiceTop: Color,
    val voiceBottom: Color,
    val ringStart: Color,
    val ringEnd: Color,
    val insightTintBg: Color
)

val Ob2DarkPalette = OnboardingThemePalette(
    bgTop = Color(0xFF060B16),
    bgMid = Color(0xFF091121),
    bgBottom = Color(0xFF0B1426),
    glowPrimary = Color(0xFF3B82F6).copy(alpha = 0.16f),
    glowSecondary = Color(0xFF0EA5E9).copy(alpha = 0.11f),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8),
    surfaceGlass = Color(0xFF0F172A).copy(alpha = 0.72f),
    surfaceBorder = Color(0xFF94A3B8).copy(alpha = 0.16f),
    surfaceShadow = Color(0xFF000000).copy(alpha = 0.56f),
    accentBlue = Color(0xFF0EA5E9),
    accentPrimary = Color(0xFF3B82F6),
    ctaStart = Color(0xFF2563EB),
    ctaEnd = Color(0xFF0EA5E9),
    ctaShadow = Color(0xFF0EA5E9).copy(alpha = 0.46f),
    dotInactive = Color(0xFF94A3B8).copy(alpha = 0.30f),
    dotGlow = Color(0xFF0EA5E9).copy(alpha = 0.48f),
    cutout = Color(0xFF080F1E),
    connectorStroke = Color(0xFF38BDF8).copy(alpha = 0.32f),
    hubRingRest = Color(0xFF2563EB).copy(alpha = 0.08f),
    hubRingPulse = Color(0xFF38BDF8).copy(alpha = 0.14f),
    badgeBgTint = Color(0xFF2563EB).copy(alpha = 0.16f)
)

val Ob2LightPalette = OnboardingThemePalette(
    bgTop = Color(0xFFFFFFFF),
    bgMid = Color(0xFFF7FAFE),
    bgBottom = Color(0xFFF1F6FC),
    glowPrimary = Color(0xFF2563EB).copy(alpha = 0.07f),
    glowSecondary = Color(0xFF0284C7).copy(alpha = 0.06f),
    textPrimary = Color(0xFF0B1426),
    textSecondary = Color(0xFF475569),
    surfaceGlass = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    surfaceBorder = Color(0xFF0F172A).copy(alpha = 0.08f),
    surfaceShadow = Color(0xFF0F172A).copy(alpha = 0.13f),
    accentBlue = Color(0xFF0284C7),
    accentPrimary = Color(0xFF2563EB),
    ctaStart = Color(0xFF2563EB),
    ctaEnd = Color(0xFF0EA5E9),
    ctaShadow = Color(0xFF2563EB).copy(alpha = 0.40f),
    dotInactive = Color(0xFF0F172A).copy(alpha = 0.16f),
    dotGlow = Color(0xFF0EA5E9).copy(alpha = 0.42f),
    cutout = Color(0xFFF8FBFF),
    connectorStroke = Color(0xFF2563EB).copy(alpha = 0.28f),
    hubRingRest = Color(0xFF2563EB).copy(alpha = 0.08f),
    hubRingPulse = Color(0xFF38BDF8).copy(alpha = 0.14f),
    badgeBgTint = Color(0xFF2563EB).copy(alpha = 0.10f)
)

val Ob2DarkVisualTokens = Ob2VisualTokens(
    bubbleUser = Color(0xFF1E293B).copy(alpha = 0.90f),
    bubbleAi = Color(0xFF2563EB).copy(alpha = 0.18f),
    bubbleAiBorder = Color(0xFF38BDF8).copy(alpha = 0.32f),
    ringTrack = Color(0xFF94A3B8).copy(alpha = 0.18f),
    chartAreaStart = Color(0xFF0EA5E9).copy(alpha = 0.34f),
    chartLineStart = Color(0xFF2563EB),
    chartLineEnd = Color(0xFF38BDF8),
    chartDotHalo = Color(0xFF0EA5E9).copy(alpha = 0.24f),
    chartDotCore = Color(0xFF38BDF8),
    liveDot = Color(0xFF0EA5E9),
    checkBg = Color(0xFF0EA5E9).copy(alpha = 0.22f),
    voiceTop = Color(0xFF38BDF8),
    voiceBottom = Color(0xFF2563EB),
    ringStart = Color(0xFF2563EB),
    ringEnd = Color(0xFF38BDF8),
    insightTintBg = Color(0xFF38BDF8).copy(alpha = 0.16f)
)

val Ob2LightVisualTokens = Ob2VisualTokens(
    bubbleUser = Color(0xFFF1F5F9),
    bubbleAi = Color(0xFF2563EB).copy(alpha = 0.09f),
    bubbleAiBorder = Color(0xFF2563EB).copy(alpha = 0.20f),
    ringTrack = Color(0xFF0F172A).copy(alpha = 0.10f),
    chartAreaStart = Color(0xFF0EA5E9).copy(alpha = 0.30f),
    chartLineStart = Color(0xFF2563EB),
    chartLineEnd = Color(0xFF38BDF8),
    chartDotHalo = Color(0xFF0EA5E9).copy(alpha = 0.24f),
    chartDotCore = Color(0xFF38BDF8),
    liveDot = Color(0xFF0EA5E9),
    checkBg = Color(0xFF0EA5E9).copy(alpha = 0.18f),
    voiceTop = Color(0xFF38BDF8),
    voiceBottom = Color(0xFF2563EB),
    ringStart = Color(0xFF2563EB),
    ringEnd = Color(0xFF38BDF8),
    insightTintBg = Color(0xFF0284C7).copy(alpha = 0.12f)
)



