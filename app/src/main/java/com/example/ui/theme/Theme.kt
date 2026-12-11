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

@Immutable
data class SlickoExtendedColors(
    val ctaEspresso: Color,
    val ctaEspressoPressed: Color,
    val onCtaEspresso: Color,
    val border: Color,
    val emeraldBg: Color,
    val emeraldFg: Color,
    val amberBg: Color,
    val amberFg: Color,
    val skyBg: Color,
    val skyFg: Color,
    val roseBg: Color,
    val roseFg: Color,
    val cardElevated: Color,
    // Royal Bridal Garnet, Antique Gold & Frosted Glassmorphism Tokens
    val isDark: Boolean,
    val garnetPrimary: Color,
    val garnetContainer: Color,
    val goldAccent: Color,
    val goldContainer: Color,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassBorder: Color,
    val glassTopHighlight: Color,
    val velvetAuraTop: Color,
    val velvetAuraBottom: Color
)

private val LightExtendedColors = SlickoExtendedColors(
    ctaEspresso = RoyalGarnet,
    ctaEspressoPressed = RoyalGarnetPressed,
    onCtaEspresso = Color.White,
    border = SlickoWarmBorderLight,
    emeraldBg = StatusEmeraldBgLight,
    emeraldFg = StatusEmeraldFgLight,
    amberBg = StatusAmberBgLight,
    amberFg = StatusAmberFgLight,
    skyBg = StatusSkyBgLight,
    skyFg = StatusSkyFgLight,
    roseBg = StatusRoseBgLight,
    roseFg = StatusRoseFgLight,
    cardElevated = SlickoWhiteCard,
    isDark = false,
    garnetPrimary = RoyalGarnet,
    garnetContainer = RoyalGarnetContainerLight,
    goldAccent = AntiqueGold,
    goldContainer = AntiqueGoldContainerLight,
    glassSurface = SlickoGlassLight,
    glassSurfaceStrong = SlickoGlassStrongLight,
    glassBorder = SlickoGlassBorderLight,
    glassTopHighlight = SlickoGlassHighlightLight,
    velvetAuraTop = Color(0x146B141A),
    velvetAuraBottom = Color(0x16C59B27)
)

private val DarkExtendedColors = SlickoExtendedColors(
    ctaEspresso = AntiqueGoldLuminous,
    ctaEspressoPressed = AntiqueGold,
    onCtaEspresso = Color(0xFF1C0C11),
    border = SlickoDarkBorder,
    emeraldBg = StatusEmeraldBgDark,
    emeraldFg = StatusEmeraldFgDark,
    amberBg = StatusAmberBgDark,
    amberFg = StatusAmberFgDark,
    skyBg = StatusSkyBgDark,
    skyFg = StatusSkyFgDark,
    roseBg = StatusRoseBgDark,
    roseFg = StatusRoseFgDark,
    cardElevated = SlickoDarkCard,
    isDark = true,
    garnetPrimary = RoyalGarnetSoft,
    garnetContainer = RoyalGarnetContainerDark,
    goldAccent = AntiqueGoldLuminous,
    goldContainer = AntiqueGoldContainerDark,
    glassSurface = SlickoGlassDark,
    glassSurfaceStrong = SlickoGlassStrongDark,
    glassBorder = SlickoGlassBorderDark,
    glassTopHighlight = SlickoGlassHighlightDark,
    velvetAuraTop = Color(0x2E6B141A),
    velvetAuraBottom = Color(0x1CD4AF37)
)

val LocalSlickoColors = staticCompositionLocalOf { LightExtendedColors }

private val SlickoLightColorScheme = lightColorScheme(
    primary = RoyalGarnet,
    onPrimary = Color.White,
    primaryContainer = RoyalGarnetContainerLight,
    onPrimaryContainer = RoyalGarnetPressed,
    secondary = SlickoEspresso,
    onSecondary = Color.White,
    secondaryContainer = SlickoEspressoContainerLight,
    onSecondaryContainer = SlickoEspresso,
    tertiary = AntiqueGold,
    onTertiary = Color(0xFF231604),
    tertiaryContainer = AntiqueGoldContainerLight,
    onTertiaryContainer = Color(0xFF5A4208),
    background = SlickoCreamCanvas,
    onBackground = SlickoInkPrimaryLight,
    surface = SlickoWhiteCard,
    onSurface = SlickoInkPrimaryLight,
    surfaceVariant = SlickoSurfaceVariantLight,
    onSurfaceVariant = SlickoInkSecondaryLight,
    outline = SlickoWarmBorderLight,
    outlineVariant = Color(0xFFE2CFD4),
    error = StatusRoseFgLight,
    onError = Color.White,
    errorContainer = StatusRoseBgLight,
    onErrorContainer = StatusRoseFgLight
)

private val SlickoDarkColorScheme = darkColorScheme(
    primary = AntiqueGoldLuminous,
    onPrimary = Color(0xFF1C0C11),
    primaryContainer = RoyalGarnetContainerDark,
    onPrimaryContainer = Color(0xFFF6DC8D),
    secondary = Color(0xFFE6B6C0),
    onSecondary = Color(0xFF2E0D17),
    secondaryContainer = SlickoEspressoContainerDark,
    onSecondaryContainer = Color(0xFFF8E6EA),
    tertiary = AntiqueGoldLuminous,
    onTertiary = Color(0xFF1F1400),
    tertiaryContainer = AntiqueGoldContainerDark,
    onTertiaryContainer = Color(0xFFF8DFA0),
    background = SlickoDarkCanvas,
    onBackground = SlickoInkPrimaryDark,
    surface = SlickoDarkCard,
    onSurface = SlickoInkPrimaryDark,
    surfaceVariant = SlickoSurfaceVariantDark,
    onSurfaceVariant = SlickoInkSecondaryDark,
    outline = SlickoDarkBorder,
    outlineVariant = Color(0xFF4B2936),
    error = StatusRoseFgDark,
    onError = Color(0xFF3B0914),
    errorContainer = StatusRoseBgDark,
    onErrorContainer = StatusRoseFgDark
)

val SlickoShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SlickoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SlickoDarkColorScheme else SlickoLightColorScheme
    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalSlickoColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SlickoTypography,
            shapes = SlickoShapes,
            content = content
        )
    }
}

object SlickoThemeTokens {
    val extended: SlickoExtendedColors
        @Composable get() = LocalSlickoColors.current
}
