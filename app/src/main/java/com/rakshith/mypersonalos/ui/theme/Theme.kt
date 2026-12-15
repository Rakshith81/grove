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
    primary = Color(0xFF4F5D44),
    onPrimary = PaperLow,
    primaryContainer = Color(0xFFE4E7D8),
    onPrimaryContainer = Color(0xFF2C3526),
    secondary = Color(0xFF6E6252),
    onSecondary = PaperLow,
    secondaryContainer = Color(0xFFEDE6D8),
    onSecondaryContainer = Color(0xFF312A20),
    tertiary = InvestmentInk,
    onTertiary = PaperLow,
    tertiaryContainer = Color(0xFFEAE6EC),
    onTertiaryContainer = Color(0xFF2B2630),
    background = Paper,
    onBackground = Ink,
    surface = Color(0xFFFFFCF6),
    onSurface = Ink,
    surfaceVariant = PaperDim,
    onSurfaceVariant = InkSoft,
    surfaceContainer = Color(0xFFFBF8F1),
    surfaceContainerHigh = Color(0xFFF0EBDF),
    surfaceContainerLow = Color(0xFFFCF9F3),
    outline = Color(0xFF8F8878),
    outlineVariant = Line,
    error = Color(0xFF8C4B36),
    onError = Color(0xFFFFF8F4),
    errorContainer = Color(0xFFF2E0D6),
    onErrorContainer = Color(0xFF3B1A10),
    inverseSurface = Ink,
    inverseOnSurface = Color(0xFFF4F1E9),
    inversePrimary = Color(0xFFC9CDBC)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB9C8A7),
    onPrimary = Color(0xFF232B1E),
    primaryContainer = Color(0xFF39452F),
    onPrimaryContainer = Color(0xFFDDE7D2),
    secondary = Color(0xFFCFC2AC),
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
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightElevated,
    surfaceContainerLow = Color(0xFF151611),
    outline = Color(0xFF7A7568),
    outlineVariant = NightLine,
    error = ExpenseInkDark,
    onError = Color(0xFF3A160D),
    errorContainer = Color(0xFF4A2418),
    onErrorContainer = Color(0xFFF4DCD2),
    inverseSurface = NightText,
    inverseOnSurface = Night,
    inversePrimary = Color(0xFF4E5445)
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(9.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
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
