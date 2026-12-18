package com.rakshith.mypersonalos.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * Aranya — Soft Sand & Muted Clay.
 *
 * Researched against apps users rate highly for calm, readable UI colours:
 *  - Headspace (4.84★, ~970k ratings): warm creams, soft charcoal ink
 *    (#2D2C2B), friendly warm accent, rounded calm shapes.
 *  - Notion (4.77★): warm off-white paper, espresso ink, beige hairlines.
 *  - Calm (4.77★, ~2M ratings): generous calm surfaces, one restrained accent.
 *  - Things 3 (4.82★, Apple Design Award): airy spacing, quiet neutrals.
 *
 * Applied with the 60-30-10 rule (soft neutrals ~60%, warm ink ~30%, muted
 * clay accent ~10%) and checked for WCAG AA contrast (>= 4.5:1 for body
 * text, >= 3:1 for icons/large text). No green anywhere.
 */

// Light neutrals — warm ivory canvas, soft warm-white cards, espresso ink
val Paper = Color(0xFFF7F4EF)
val PaperLow = Color(0xFFFFFDFB)
val PaperDim = Color(0xFFEFEAE3)
val Ink = Color(0xFF342E2A)
val InkSoft = Color(0xFF6B6058)
val InkMuted = Color(0xFF756A61)
val Line = Color(0xFFE8E0D6)

// Dark neutrals — soft warm charcoal night (never harsh black)
val Night = Color(0xFF171513)
val NightSurface = Color(0xFF1F1C19)
val NightElevated = Color(0xFF2A2521)
val NightLine = Color(0xFF3A342F)
val NightText = Color(0xFFF3ECE4)
val NightMuted = Color(0xFFB7A99E)

// Single signature accent — muted clay terracotta (AA on white and as a button)
val Terracotta = Color(0xFFB0563B)
val TerracottaDeep = Color(0xFF7C3824)
val TerracottaLight = Color(0xFFEAA58D)
val TerracottaDark = Color(0xFF5A2A1B)
val ClayWash = Color(0xFFF7E6DC)
val ClayWashDeep = Color(0xFF5A2A1B)

// Soft hero cards — warm peach-sand wash in light, soft cocoa in dark
val HeroStartLight = Color(0xFFF8ECE2)
val HeroEndLight = Color(0xFFF2DCCE)
val HeroBorderLight = Color(0xFFE9D2C3)
val HeroMutedLight = Color(0xFF6B5A50)
val HeroStartDark = Color(0xFF2A2320)
val HeroEndDark = Color(0xFF352B25)
val HeroBorderDark = Color(0xFF4A3E37)
val HeroMutedDark = Color(0xFFC2B2A6)

// Semantic data colours — meaning only, never decoration. All pass AA on PaperLow.
val IncomeInk = Color(0xFF4F5D8A)       // dusty indigo
val IncomeInkDark = Color(0xFFB9C2EA)
val ExpenseInk = Color(0xFFA95036)      // deep clay
val ExpenseInkDark = Color(0xFFF0A68F)
val InvestmentInk = Color(0xFF8A5E22)   // muted bronze
val InvestmentInkDark = Color(0xFFE4BE85)
val WarningInk = Color(0xFF9C4F22)      // soft burnt sienna
val WarningInkDark = Color(0xFFF0B58A)
val SkyInk = Color(0xFF46688A)          // dusty blue
val SkyInkDark = Color(0xFFB3CCE4)

// Fixed light text for content laid over photos/scrims (never theme-aware).
val OnImageText = Color(0xFFFFFFFF)
val OnImageMuted = Color(0xFFE9E2DB)
