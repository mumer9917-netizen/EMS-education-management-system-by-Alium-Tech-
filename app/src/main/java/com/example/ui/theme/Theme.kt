package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val EmsDarkColorScheme =
  darkColorScheme(
    primary = EmsColors.CyanGlow,
    onPrimary = Color(0xFF001B26),
    primaryContainer = Color(0xFF0F294A),
    onPrimaryContainer = EmsColors.TextPrimaryDark,
    secondary = EmsColors.ElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF152546),
    onSecondaryContainer = EmsColors.TextPrimaryDark,
    tertiary = EmsColors.GoldAccent,
    onTertiary = Color(0xFF261A00),
    background = EmsColors.AmoledBlack,
    onBackground = EmsColors.TextPrimaryDark,
    surface = Color(0xFF0B1426),
    onSurface = EmsColors.TextPrimaryDark,
    surfaceVariant = Color(0xFF13223E),
    onSurfaceVariant = EmsColors.TextSecondaryDark,
    outline = Color(0x40FFFFFF),
    error = EmsColors.CoralRed,
    onError = Color.White,
  )

private val EmsLightColorScheme =
  lightColorScheme(
    primary = Color(0xFF1565C0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = EmsColors.TextPrimaryLight,
    secondary = Color(0xFF00838F),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F7FA),
    onSecondaryContainer = EmsColors.TextPrimaryLight,
    tertiary = Color(0xFFB7791F),
    onTertiary = Color.White,
    background = EmsColors.LightSkyTop,
    onBackground = EmsColors.TextPrimaryLight,
    surface = Color.White,
    onSurface = EmsColors.TextPrimaryLight,
    surfaceVariant = Color(0xFFE8F0FC),
    onSurfaceVariant = EmsColors.TextSecondaryLight,
    outline = Color(0x331565C0),
    error = Color(0xFFD32F2F),
    onError = Color.White,
  )

@Composable
fun EmsTheme(
  darkTheme: Boolean = true,
  isRtl: Boolean = false,
  content: @Composable () -> Unit,
) {
  val palette = if (darkTheme) DarkEmsGlassPalette else LightEmsGlassPalette
  val colorScheme = if (darkTheme) EmsDarkColorScheme else EmsLightColorScheme
  val direction = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

  CompositionLocalProvider(
    LocalEmsGlassPalette provides palette,
    LocalLayoutDirection provides direction,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = EmsTypography,
      shapes = EmsShapes,
      content = content,
    )
  }
}

object EmsThemeTokens {
  val glass: EmsGlassPalette
    @Composable get() = LocalEmsGlassPalette.current
}
