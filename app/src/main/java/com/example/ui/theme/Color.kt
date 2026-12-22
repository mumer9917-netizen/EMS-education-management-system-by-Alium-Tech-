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
  val TextSecondaryDark = Color(0xFF9FB0CC)
  val TextPrimaryLight = Color(0xFF0B1528)
  val TextSecondaryLight = Color(0xFF475569)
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
)

val DarkEmsGlassPalette =
  EmsGlassPalette(
    isDark = true,
    backgroundTop = EmsColors.AmoledBlack,
    backgroundMid = EmsColors.MidnightNavy,
    backgroundBottom = EmsColors.DeepIndigo,
    glassSurface = Color(0xB80E1A33),
    glassSurfaceElevated = Color(0xCC152546),
    glassBorderTop = Color(0x52FFFFFF),
    glassBorderBottom = Color(0x2E00E5FF),
    textPrimary = EmsColors.TextPrimaryDark,
    textSecondary = EmsColors.TextSecondaryDark,
    goldAccent = EmsColors.GoldAccent,
    cyanGlow = EmsColors.CyanGlow,
    blueGlow = EmsColors.ElectricBlue,
    emeraldGlow = EmsColors.EmeraldGlow,
    violetGlow = EmsColors.VioletGlow,
    dangerGlow = EmsColors.CoralRed,
    navBarSurface = Color(0xEB071022),
    navActivePill = Color(0x38FFD54F),
  )

val LightEmsGlassPalette =
  EmsGlassPalette(
    isDark = false,
    backgroundTop = EmsColors.LightSkyTop,
    backgroundMid = Color(0xFFF0F6FF),
    backgroundBottom = EmsColors.LightSkyBottom,
    glassSurface = Color(0xD9FFFFFF),
    glassSurfaceElevated = Color(0xF2FFFFFF),
    glassBorderTop = Color(0xFFFFFFFF),
    glassBorderBottom = Color(0x402979FF),
    textPrimary = EmsColors.TextPrimaryLight,
    textSecondary = EmsColors.TextSecondaryLight,
    goldAccent = Color(0xFFB7791F),
    cyanGlow = Color(0xFF0097A7),
    blueGlow = Color(0xFF1565C0),
    emeraldGlow = Color(0xFF00A152),
    violetGlow = Color(0xFF8E24AA),
    dangerGlow = Color(0xFFD32F2F),
    navBarSurface = Color(0xF0FFFFFF),
    navActivePill = Color(0x261565C0),
  )

val LocalEmsGlassPalette = staticCompositionLocalOf { DarkEmsGlassPalette }
