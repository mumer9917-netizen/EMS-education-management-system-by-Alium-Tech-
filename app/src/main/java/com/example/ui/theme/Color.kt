package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

object EmsColors {
  val AmoledBlack = Color(0xFF02040B)
  val MidnightNavy = Color(0xFF050D1E)
  val DeepIndigo = Color(0xFF0A1936)

  val LightSkyTop = Color(0xFFEAF3FF)
  val LightSkyBottom = Color(0xFFF6FAFF)
  val LightSurface = Color(0xFFFFFFFF)

  val CyanGlow = Color(0xFF00E5FF)
  val ElectricBlue = Color(0xFF2979FF)
  val EmeraldGlow = Color(0xFF00E676)
  val VioletGlow = Color(0xFFD500F9)
  val SoftPurple = Color(0xFFA855F7)
  val GoldAccent = Color(0xFFFFD54F)
  val WarmGold = Color(0xFFE6A82E)
  val CoralRed = Color(0xFFFF5252)
  val TealMint = Color(0xFF1DE9B6)

  val TextPrimaryDark = Color(0xFFF8FAFC)
  val TextSecondaryDark = Color(0xFFA8B9D4)
  val TextPrimaryLight = Color(0xFF0B1528)
  val TextSecondaryLight = Color(0xFF3E4E68)
}

@Immutable
data class EmsGlassPalette(
  val isDark: Boolean,
  val backgroundTop: Color,
  val backgroundMid: Color,
  val backgroundBottom: Color,
  val glassSurface: Color,
  val glassSurfaceElevated: Color,
  val glassBorderTop: Color,
  val glassBorderBottom: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val goldAccent: Color,
  val cyanGlow: Color,
  val blueGlow: Color,
  val emeraldGlow: Color,
  val violetGlow: Color,
  val dangerGlow: Color,
  val navBarSurface: Color,
  val navActivePill: Color,
  val primaryButtonGradient: List<Color>,
)

val DarkEmsGlassPalette =
  EmsGlassPalette(
    isDark = true,
    backgroundTop = EmsColors.AmoledBlack,
    backgroundMid = EmsColors.MidnightNavy,
    backgroundBottom = EmsColors.DeepIndigo,
    glassSurface = Color(0xBF0E1B36),
    glassSurfaceElevated = Color(0xD916284D),
    glassBorderTop = Color(0x5CE0F2FE),
    glassBorderBottom = Color(0x3800E5FF),
    textPrimary = EmsColors.TextPrimaryDark,
    textSecondary = EmsColors.TextSecondaryDark,
    goldAccent = EmsColors.GoldAccent,
    cyanGlow = EmsColors.CyanGlow,
    blueGlow = EmsColors.ElectricBlue,
    emeraldGlow = EmsColors.EmeraldGlow,
    violetGlow = EmsColors.VioletGlow,
    dangerGlow = EmsColors.CoralRed,
    navBarSurface = Color(0xF0071022),
    navActivePill = Color(0x38FFD54F),
    primaryButtonGradient = listOf(Color(0xFF1E56D9), Color(0xFF0083B0), Color(0xFF00897B)),
  )

val LightEmsGlassPalette =
  EmsGlassPalette(
    isDark = false,
    backgroundTop = EmsColors.LightSkyTop,
    backgroundMid = Color(0xFFF0F6FF),
    backgroundBottom = EmsColors.LightSkyBottom,
    glassSurface = Color(0xE6FFFFFF),
    glassSurfaceElevated = Color(0xFAFFFFFF),
    glassBorderTop = Color(0xFFB8D1F5),
    glassBorderBottom = Color(0x731565C0),
    textPrimary = EmsColors.TextPrimaryLight,
    textSecondary = EmsColors.TextSecondaryLight,
    goldAccent = Color(0xFF9A610C),
    cyanGlow = Color(0xFF00738A),
    blueGlow = Color(0xFF1558B8),
    emeraldGlow = Color(0xFF007B3C),
    violetGlow = Color(0xFF7B1FA2),
    dangerGlow = Color(0xFFC62828),
    navBarSurface = Color(0xF5FFFFFF),
    navActivePill = Color(0x241558B8),
    primaryButtonGradient = listOf(Color(0xFF1558B8), Color(0xFF00738A), Color(0xFF007B5F)),
  )

val LocalEmsGlassPalette = staticCompositionLocalOf { DarkEmsGlassPalette }
