package com.rakshith.mypersonalos.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalAppDarkTheme = staticCompositionLocalOf { false }

// Material 3 roles: warm neutrals carry the surfaces, muted clay marks only
// primary actions and selected states. All body text pairs pass WCAG AA.
private val LightColorScheme = lightColorScheme(
    primary = Terracotta,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = ClayWash,
    onPrimaryContainer = ClayWashDeep,
    secondary = InkSoft,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEFE6DC),
    onSecondaryContainer = Ink,
    tertiary = InvestmentInk,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF5E8D2),
    onTertiaryContainer = Color(0xFF3B2708),
    background = Paper,
    onBackground = Ink,
    surface = PaperLow,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF1EBE3),
    onSurfaceVariant = InkSoft,
    surfaceTint = PaperLow,
    surfaceBright = Color(0xFFFFFDFB),
    surfaceDim = Color(0xFFEFEAE3),
    surfaceContainerLowest = Color(0xFFFFFDFB),
    surfaceContainerLow = Color(0xFFFBF8F4),
    surfaceContainer = Color(0xFFF8F5F0),
    surfaceContainerHigh = Color(0xFFF4EFE8),
    surfaceContainerHighest = Color(0xFFEFE9E1),
    outline = Color(0xFF9C9087),
    outlineVariant = Line,
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    inverseSurface = Ink,
    inverseOnSurface = Paper,
    inversePrimary = TerracottaLight
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaLight,
    onPrimary = Color(0xFF3A1A0E),
    primaryContainer = TerracottaDark,
    onPrimaryContainer = Color(0xFFFFDAD0),
    secondary = Color(0xFFD9C8BC),
    onSecondary = Color(0xFF2F2722),
    secondaryContainer = Color(0xFF3E3530),
    onSecondaryContainer = Color(0xFFF2E6DC),
    tertiary = InvestmentInkDark,
    onTertiary = Color(0xFF3F2C0D),
    tertiaryContainer = Color(0xFF57401E),
    onTertiaryContainer = Color(0xFFFFE2B8),
    background = Night,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightElevated,
    onSurfaceVariant = NightMuted,
    surfaceTint = NightSurface,
    surfaceBright = Color(0xFF423A34),
    surfaceDim = Night,
    surfaceContainerLowest = Color(0xFF12100E),
    surfaceContainerLow = Color(0xFF1B1816),
    surfaceContainer = Color(0xFF211D1A),
    surfaceContainerHigh = Color(0xFF2B2521),
    surfaceContainerHighest = Color(0xFF352E29),
    outline = Color(0xFF857970),
    outlineVariant = NightLine,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    inverseSurface = NightText,
    inverseOnSurface = Color(0xFF1B1816),
    inversePrimary = Terracotta
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(9.dp),
    small = RoundedCornerShape(13.dp),
    medium = RoundedCornerShape(17.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GroveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalAppDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}

/** Semantic data colours, used only where the number itself has meaning. */
@Composable
fun incomeColor(): Color = if (LocalAppDarkTheme.current) IncomeInkDark else IncomeInk

@Composable
fun expenseColor(): Color = if (LocalAppDarkTheme.current) ExpenseInkDark else ExpenseInk

@Composable
fun investmentColor(): Color = if (LocalAppDarkTheme.current) InvestmentInkDark else InvestmentInk

@Composable
fun warningColor(): Color = if (LocalAppDarkTheme.current) WarningInkDark else WarningInk

@Composable
fun skyColor(): Color = if (LocalAppDarkTheme.current) SkyInkDark else SkyInk

/**
 * Soft hero card wash: warm peach-sand in light, soft cocoa in dark.
 * Echoes Headspace's warm cream canvases and Notion's paper tone without
 * loud colour blocks. All text on it stays AA in both themes.
 */
@Composable
fun heroBrush(): Brush = Brush.linearGradient(
    0f to if (LocalAppDarkTheme.current) HeroStartDark else HeroStartLight,
    1f to if (LocalAppDarkTheme.current) HeroEndDark else HeroEndLight
)

@Composable
fun heroTextColor(): Color = if (LocalAppDarkTheme.current) NightText else Ink

@Composable
fun heroMutedColor(): Color = if (LocalAppDarkTheme.current) HeroMutedDark else HeroMutedLight

@Composable
fun heroLineColor(): Color = if (LocalAppDarkTheme.current) HeroBorderDark else HeroBorderLight
