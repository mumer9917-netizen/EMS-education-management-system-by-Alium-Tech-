package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.EmsThemeTokens

@Composable
fun LiquidGlassBackground(
  modifier: Modifier = Modifier,
  intenseWaves: Boolean = false,
  content: @Composable BoxScope.() -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val infiniteTransition = rememberInfiniteTransition(label = "liquid_wave_transition")
  val drift by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 12000, easing = LinearEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "wave_drift",
    )

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors =
              listOf(glass.backgroundTop, glass.backgroundMid, glass.backgroundBottom, glass.backgroundTop)
          )
        )
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val glowAlpha = if (glass.isDark) (if (intenseWaves) 0.30f else 0.16f) else 0.14f

      // Top-left cyan liquid orb
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(glass.cyanGlow.copy(alpha = glowAlpha), Color.Transparent),
            center = Offset(w * (0.14f + drift * 0.08f), h * 0.12f),
            radius = w * 0.72f,
          ),
        center = Offset(w * (0.14f + drift * 0.08f), h * 0.12f),
        radius = w * 0.72f,
      )

      // Top-right violet/blue orb
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(glass.violetGlow.copy(alpha = glowAlpha * 0.85f), Color.Transparent),
            center = Offset(w * (0.88f - drift * 0.06f), h * 0.18f),
            radius = w * 0.65f,
          ),
        center = Offset(w * (0.88f - drift * 0.06f), h * 0.18f),
        radius = w * 0.65f,
      )

      // Bottom electric blue glow
      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(glass.blueGlow.copy(alpha = glowAlpha * 1.1f), Color.Transparent),
            center = Offset(w * 0.52f, h * (0.88f - drift * 0.04f)),
            radius = w * 0.85f,
          ),
        center = Offset(w * 0.52f, h * (0.88f - drift * 0.04f)),
        radius = w * 0.85f,
      )

      // Flowing translucent liquid glass ribbon waves
      val wavePathTop =
        Path().apply {
          moveTo(0f, h * 0.14f)
          cubicTo(
            w * 0.28f,
            h * (0.05f + drift * 0.03f),
            w * 0.65f,
            h * (0.24f - drift * 0.03f),
            w,
            h * 0.12f,
          )
        }
      drawPath(
        path = wavePathTop,
        brush =
          Brush.horizontalGradient(
            listOf(
              glass.cyanGlow.copy(alpha = if (intenseWaves) 0.42f else 0.20f),
              glass.blueGlow.copy(alpha = if (intenseWaves) 0.36f else 0.18f),
              glass.violetGlow.copy(alpha = if (intenseWaves) 0.34f else 0.16f),
            )
          ),
        style = Stroke(width = 3.5f),
      )

      val wavePathBottom =
        Path().apply {
          moveTo(0f, h * 0.84f)
          cubicTo(
            w * 0.35f,
            h * (0.92f - drift * 0.03f),
            w * 0.72f,
            h * (0.76f + drift * 0.03f),
            w,
            h * 0.88f,
          )
        }
      drawPath(
        path = wavePathBottom,
        brush =
          Brush.horizontalGradient(
            listOf(
              glass.blueGlow.copy(alpha = if (intenseWaves) 0.38f else 0.18f),
              glass.cyanGlow.copy(alpha = if (intenseWaves) 0.44f else 0.22f),
              glass.goldAccent.copy(alpha = if (intenseWaves) 0.28f else 0.12f),
            )
          ),
        style = Stroke(width = 3.0f),
      )
    }

    content()
  }
}
