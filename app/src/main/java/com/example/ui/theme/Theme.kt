package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = ZagrosIndigo,
  onPrimary = Color.White,
  primaryContainer = SkyMist,
  onPrimaryContainer = ZagrosIndigoDark,
  secondary = SunGold,
  onSecondary = Color.White,
  secondaryContainer = SunGoldSoft,
  onSecondaryContainer = SunGoldDark,
  tertiary = HighlandEmerald,
  onTertiary = Color.White,
  tertiaryContainer = HighlandEmeraldSoft,
  onTertiaryContainer = HighlandEmeraldDark,
  background = SurfaceWarm,
  onBackground = OnSurfaceWarm,
  surface = SurfaceWarm,
  onSurface = OnSurfaceWarm,
  surfaceVariant = SurfaceVariantWarm,
  onSurfaceVariant = OnSurfaceVariantWarm,
  surfaceContainerLowest = SurfaceCardLight,
  surfaceContainerLow = Color(0xFFFAF8F4),
  surfaceContainer = SurfaceCardLight,
  surfaceContainerHigh = SurfaceVariantWarm,
  surfaceContainerHighest = SurfaceContainerHighLight,
  outline = OutlineWarm,
  outlineVariant = Color(0xFFE3DDD2),
  error = AlertCrimson,
  onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
  primary = Color(0xFF8AB8E6),
  onPrimary = ZagrosIndigoDark,
  primaryContainer = Color(0xFF1F4266),
  onPrimaryContainer = SkyMist,
  secondary = Color(0xFFF3B74B),
  onSecondary = Color(0xFF3E2400),
  secondaryContainer = Color(0xFF5A3700),
  onSecondaryContainer = SunGoldSoft,
  tertiary = Color(0xFF7AD0AB),
  onTertiary = HighlandEmeraldDark,
  tertiaryContainer = Color(0xFF1E513C),
  onTertiaryContainer = HighlandEmeraldSoft,
  background = SurfaceMidnight,
  onBackground = OnSurfaceMidnight,
  surface = SurfaceMidnight,
  onSurface = OnSurfaceMidnight,
  surfaceVariant = SurfaceVariantDark,
  onSurfaceVariant = OnSurfaceVariantMidnight,
  surfaceContainerLowest = Color(0xFF08101A),
  surfaceContainerLow = Color(0xFF101D2B),
  surfaceContainer = SurfaceCardDark,
  surfaceContainerHigh = SurfaceVariantDark,
  surfaceContainerHighest = SurfaceContainerHighDark,
  outline = OutlineMidnight,
  outlineVariant = Color(0xFF22354A),
  error = AlertCrimsonDark,
  onError = Color(0xFF690005),
)

val KurdistanShapes = Shapes(
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(22.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun KurdistanWeatherTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  // Force RTL layout direction so Sorani Kurdish renders naturally on every device locale
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = KurdistanTypography,
      shapes = KurdistanShapes,
      content = content,
    )
  }
}
