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
    primary = Terracotta,
    onPrimary = Color(0xFFFFF8F4),
    primaryContainer = ClayWash,
    onPrimaryContainer = ClayWashDeep,
    secondary = Aubergine,
    onSecondary = Color(0xFFFFF7EF),
    secondaryContainer = Color(0xFFF0E6EA),
    onSecondaryContainer = Color(0xFF2A1730),
    tertiary = InvestmentInk,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFEECF),
    onTertiaryContainer = Color(0xFF3C2200),
    background = Paper,
    onBackground = Ink,
    surface = PaperLow,
    onSurface = Ink,
    surfaceVariant = Color(0xFFF5EEEB),
    onSurfaceVariant = InkSoft,
    surfaceTint = Terracotta,
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFF3E8E3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFCFA),
    surfaceContainer = Color(0xFFFBF4F0),
    surfaceContainerHigh = Color(0xFFF6ECE7),
    surfaceContainerHighest = Color(0xFFF0E3DD),
    outline = Color(0xFF8E7E86),
    outlineVariant = Line,
    error = Color(0xFFB3264A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFBE0E4),
    onErrorContainer = Color(0xFF3D0A16),
    inverseSurface = Color(0xFF322B33),
    inverseOnSurface = Color(0xFFF8EFF2),
    inversePrimary = TerracottaLight
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaLight,
    onPrimary = Color(0xFF4A1204),
    primaryContainer = TerracottaDark,
    onPrimaryContainer = Color(0xFFFFD9CB),
    secondary = Color(0xFFE3CFC7),
    onSecondary = Color(0xFF3A2A2E),
    secondaryContainer = Color(0xFF392B38),
    onSecondaryContainer = Color(0xFFF4E5EC),
    tertiary = InvestmentInkDark,
    onTertiary = Color(0xFF422B00),
    tertiaryContainer = Color(0xFF5C3F0A),
    onTertiaryContainer = Color(0xFFFFE3B0),
    background = Night,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightElevated,
    onSurfaceVariant = NightMuted,
    surfaceTint = TerracottaLight,
    surfaceBright = Color(0xFF33293D),
    surfaceDim = Night,
    surfaceContainerLowest = Color(0xFF0D0A11),
    surfaceContainerLow = Color(0xFF15101C),
    surfaceContainer = Color(0xFF1B1524),
    surfaceContainerHigh = Color(0xFF261E30),
    surfaceContainerHighest = Color(0xFF32283D),
    outline = Color(0xFF8F8197),
    outlineVariant = NightLine,
    error = Color(0xFFFFB1BE),
    onError = Color(0xFF5A0B20),
    errorContainer = Color(0xFF7A1C33),
    onErrorContainer = Color(0xFFFFD9DE),
    inverseSurface = NightText,
    inverseOnSurface = Color(0xFF1B1524),
    inversePrimary = Terracotta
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

/** Warm sunset gradient: aubergine, clay and terracotta — one family, no rainbow. */
@Composable
fun heroBrush(): Brush = if (LocalAppDarkTheme.current) {
    Brush.linearGradient(
        0f to NightHeroStart,
        0.48f to NightHeroMid,
        0.84f to Terracotta,
        1f to NightHeroEnd
    )
} else {
    Brush.linearGradient(
        0f to Aubergine,
        0.44f to HeroWarmMid,
        0.8f to Terracotta,
        1f to SunGold
    )
}

@Composable
fun heroTextColor(): Color = HeroText

@Composable
fun heroMutedColor(): Color = HeroTextMuted
