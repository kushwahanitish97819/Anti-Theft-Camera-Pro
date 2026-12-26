package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SentinelColors(
  val warning: Color,
  val warningContainer: Color,
  val onWarningContainer: Color,
  val danger: Color,
  val dangerContainer: Color,
  val onDangerContainer: Color,
  val armed: Color,
  val armedContainer: Color,
  val onArmedContainer: Color,
  val optical: Color,
  val opticalContainer: Color,
  val onOpticalContainer: Color,
  val accentSecondary: Color,
  val navIndicator: Color,
  val borderSubtle: Color,
  val heroGradientStart: Color,
  val heroGradientMid: Color,
  val heroGradientEnd: Color,
)

private val DarkSentinelColors =
  SentinelColors(
    warning = AmberDark,
    warningContainer = AmberContainerDark,
    onWarningContainer = AmberOnContainerDark,
    danger = CrimsonDark,
    dangerContainer = CrimsonContainerDark,
    onDangerContainer = CrimsonOnContainerDark,
    armed = VividGreen,
    armedContainer = GreenContainerDark,
    onArmedContainer = GreenOnContainerDark,
    optical = ElectricCyan,
    opticalContainer = CyanContainerDark,
    onOpticalContainer = CyanOnContainerDark,
    accentSecondary = NeonPurple,
    navIndicator = NavyIndicator,
    borderSubtle = NavyOutlineSubtle,
    heroGradientStart = HeroGradientStart,
    heroGradientMid = HeroGradientMid,
    heroGradientEnd = HeroGradientEnd,
  )

private val LightSentinelColors =
  SentinelColors(
    warning = AmberLight,
    warningContainer = AmberContainerLight,
    onWarningContainer = AmberOnContainerLight,
    danger = CrimsonLight,
    dangerContainer = CrimsonContainerLight,
    onDangerContainer = CrimsonOnContainerLight,
    armed = GreenLight,
    armedContainer = GreenContainerLight,
    onArmedContainer = GreenOnContainerLight,
    optical = CyanLight,
    opticalContainer = CyanContainerLight,
    onOpticalContainer = CyanOnContainerLight,
    accentSecondary = PurpleLight,
    navIndicator = CyanContainerLight,
    borderSubtle = LightOutlineSubtle,
    heroGradientStart = HeroGradientStart,
    heroGradientMid = HeroGradientMid,
    heroGradientEnd = HeroGradientEnd,
  )

val LocalSentinelColors = staticCompositionLocalOf { DarkSentinelColors }

object SentinelTheme {
  val colors: SentinelColors
    @Composable @ReadOnlyComposable get() = LocalSentinelColors.current
}

private val DarkColorScheme =
  darkColorScheme(
    primary = ElectricCyan,
    onPrimary = CyanOnDark,
    primaryContainer = CyanContainerDark,
    onPrimaryContainer = CyanOnContainerDark,
    secondary = NeonPurple,
    onSecondary = PurpleOnDark,
    secondaryContainer = PurpleContainerDark,
    onSecondaryContainer = PurpleOnContainerDark,
    tertiary = VividGreen,
    onTertiary = MidnightBg,
    tertiaryContainer = GreenContainerDark,
    onTertiaryContainer = GreenOnContainerDark,
    error = CrimsonDark,
    onError = CrimsonOnDark,
    errorContainer = CrimsonContainerDark,
    onErrorContainer = CrimsonOnContainerDark,
    background = MidnightBg,
    onBackground = TextWhite,
    surface = NavySurface,
    onSurface = TextWhite,
    surfaceVariant = NavySurface,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = MidnightBg,
    surfaceContainerLow = NavySurface,
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavyCardHigh,
    surfaceContainerHighest = NavyOutline,
    outline = NavyOutline,
    outlineVariant = NavyOutlineSubtle,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = CyanLight,
    onPrimary = Color.White,
    primaryContainer = CyanContainerLight,
    onPrimaryContainer = CyanOnContainerLight,
    secondary = PurpleLight,
    onSecondary = Color.White,
    secondaryContainer = PurpleContainerLight,
    onSecondaryContainer = PurpleOnContainerLight,
    tertiary = GreenLight,
    onTertiary = Color.White,
    tertiaryContainer = GreenContainerLight,
    onTertiaryContainer = GreenOnContainerLight,
    error = CrimsonLight,
    onError = Color.White,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = CrimsonOnContainerLight,
    background = PorcelainBg,
    onBackground = TextPrimaryLight,
    surface = WhiteSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightCardHigh,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = WhiteSurface,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = WhiteSurface,
    surfaceContainerHigh = LightCardHigh,
    surfaceContainerHighest = Color(0xFFDCE4EE),
    outline = LightOutline,
    outlineVariant = LightOutlineSubtle,
  )

private val AppShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(15.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(25.dp),
  )

@Composable
fun AntiTheftTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val sentinelColors = if (darkTheme) DarkSentinelColors else LightSentinelColors

  CompositionLocalProvider(LocalSentinelColors provides sentinelColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}
