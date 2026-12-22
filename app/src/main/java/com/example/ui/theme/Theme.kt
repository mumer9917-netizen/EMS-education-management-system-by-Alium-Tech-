package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat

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
    primary = Color(0xFF1558B8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = EmsColors.TextPrimaryLight,
    secondary = Color(0xFF00738A),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F7FA),
    onSecondaryContainer = EmsColors.TextPrimaryLight,
    tertiary = Color(0xFF9A610C),
    onTertiary = Color.White,
    background = EmsColors.LightSkyTop,
    onBackground = EmsColors.TextPrimaryLight,
    surface = Color.White,
    onSurface = EmsColors.TextPrimaryLight,
    surfaceVariant = Color(0xFFE8F0FC),
    onSurfaceVariant = EmsColors.TextSecondaryLight,
    outline = Color(0x521558B8),
    error = Color(0xFFC62828),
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
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window
      if (window != null) {
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = !darkTheme
        controller.isAppearanceLightNavigationBars = !darkTheme
      }
    }
  }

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
