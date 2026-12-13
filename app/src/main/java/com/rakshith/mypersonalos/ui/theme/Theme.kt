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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val LocalAppDarkTheme = staticCompositionLocalOf { false }

private val LightColorScheme = lightColorScheme(
    primary = Ink,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEFEFEC),
    onPrimaryContainer = Ink,
    secondary = InkSoft,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1F1EE),
    onSecondaryContainer = Ink,
    tertiary = InvestmentInk,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDEDF1),
    onTertiaryContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = PaperDim,
    onSurfaceVariant = InkSoft,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF5F5F2),
    surfaceContainerLow = PaperLow,
    outline = Color(0xFF9A9C9F),
    outlineVariant = Line,
    error = Color(0xFFA0452F),
    onError = Color.White,
    errorContainer = Color(0xFFF6E7E2),
    onErrorContainer = Color(0xFF3F1710),
    inverseSurface = Ink,
    inverseOnSurface = Color(0xFFF6F6F4),
    inversePrimary = Color(0xFFCFCFCB)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFEDEDEA),
    onPrimary = Ink,
    primaryContainer = Color(0xFF2A2C2F),
    onPrimaryContainer = Color(0xFFEFEFEC),
    secondary = NightMuted,
    onSecondary = Night,
    secondaryContainer = Color(0xFF26282B),
    onSecondaryContainer = Color(0xFFE8E8E5),
    tertiary = InvestmentInkDark,
    onTertiary = Color(0xFF15161A),
    tertiaryContainer = Color(0xFF2A2C36),
    onTertiaryContainer = Color(0xFFE6E7F0),
    background = Night,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightElevated,
    onSurfaceVariant = NightMuted,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightElevated,
    surfaceContainerLow = Color(0xFF131416),
    outline = Color(0xFF6F7175),
    outlineVariant = NightLine,
    error = ExpenseInkDark,
    onError = Color(0xFF2A0E08),
    errorContainer = Color(0xFF45201A),
    onErrorContainer = Color(0xFFF3D9D3),
    inverseSurface = NightText,
    inverseOnSurface = Night,
    inversePrimary = Color(0xFF4A4B4E)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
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
