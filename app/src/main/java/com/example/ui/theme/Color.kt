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
