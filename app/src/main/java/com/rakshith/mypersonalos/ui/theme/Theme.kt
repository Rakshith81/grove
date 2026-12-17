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

private val LightColorScheme = lightColorScheme(
    primary = Forest,
    onPrimary = PaperLow,
    primaryContainer = Sage,
    onPrimaryContainer = SageDeep,
    secondary = Color(0xFF6C5F4D),
    onSecondary = PaperLow,
    secondaryContainer = Color(0xFFEFE6D6),
    onSecondaryContainer = Color(0xFF2F281E),
    tertiary = InvestmentInk,
    onTertiary = PaperLow,
    tertiaryContainer = Color(0xFFEDE4EE),
    onTertiaryContainer = Color(0xFF2B2530),
    background = Paper,
    onBackground = Ink,
    surface = PaperLow,
    onSurface = Ink,
    surfaceVariant = PaperDim,
    onSurfaceVariant = InkSoft,
    surfaceTint = Forest,
    surfaceBright = Color(0xFFFFFDF8),
    surfaceDim = Color(0xFFE9E2D3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCF8F1),
    surfaceContainer = Color(0xFFF5F0E5),
    surfaceContainerHigh = Color(0xFFEFE9DC),
    surfaceContainerHighest = Color(0xFFE9E2D2),
    outline = Color(0xFF8E8676),
    outlineVariant = Line,
    error = Color(0xFF9C4B34),
    onError = Color(0xFFFFF8F4),
    errorContainer = Color(0xFFF3E0D5),
    onErrorContainer = Color(0xFF3B1A10),
    inverseSurface = Color(0xFF2B2A24),
    inverseOnSurface = Color(0xFFF4F0E7),
    inversePrimary = MossLight
)

private val DarkColorScheme = darkColorScheme(
    primary = MossLight,
    onPrimary = Color(0xFF1C2A16),
    primaryContainer = SageDark,
    onPrimaryContainer = Color(0xFFDCEBCB),
    secondary = Color(0xFFD3C3AC),
    onSecondary = Color(0xFF2A241B),
    secondaryContainer = Color(0xFF3A3328),
    onSecondaryContainer = Color(0xFFECE2D2),
    tertiary = InvestmentInkDark,
    onTertiary = Color(0xFF2B2530),
    tertiaryContainer = Color(0xFF3D3642),
    onTertiaryContainer = Color(0xFFE9E1EC),
    background = Night,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightElevated,
    onSurfaceVariant = NightMuted,
    surfaceTint = MossLight,
    surfaceBright = Color(0xFF252A20),
    surfaceDim = Night,
    surfaceContainerLowest = Color(0xFF0B0D0A),
    surfaceContainerLow = Color(0xFF141710),
    surfaceContainer = Color(0xFF1A1E16),
    surfaceContainerHigh = Color(0xFF22271D),
    surfaceContainerHighest = Color(0xFF2B3125),
    outline = Color(0xFF7C776A),
    outlineVariant = NightLine,
    error = ExpenseInkDark,
    onError = Color(0xFF3A160D),
    errorContainer = Color(0xFF4A2418),
    onErrorContainer = Color(0xFFF4DCD2),
    inverseSurface = NightText,
    inverseOnSurface = Night,
    inversePrimary = Forest
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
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

/** Semantic data colours, kept muted so they read as marks rather than decoration. */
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

/** Deep forest gradient used by hero cards and the drawer header. */
@Composable
fun heroBrush(): Brush = if (LocalAppDarkTheme.current) {
    Brush.linearGradient(listOf(NightHeroStart, NightHeroEnd))
} else {
    Brush.linearGradient(listOf(ForestDeep, Forest, Moss))
}

@Composable
fun heroTextColor(): Color = HeroText

@Composable
fun heroMutedColor(): Color = HeroTextMuted
