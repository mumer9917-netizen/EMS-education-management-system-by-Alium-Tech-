package com.example.ui.screens.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.EmsBrandEmblem
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.theme.EmsScriptTextStyle
import com.example.ui.theme.EmsThemeTokens
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
  isInitialized: Boolean,
  hasCompletedOnboarding: Boolean,
  hasInstitutions: Boolean,
  isAuthenticated: Boolean,
  onNavigateNext: (String) -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val scaleAnim = remember { Animatable(0.84f) }
  val alphaAnim = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    scaleAnim.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
    alphaAnim.animateTo(1f, tween(600))
  }

  LaunchedEffect(isInitialized) {
    if (isInitialized) {
      delay(1300L)
      val destination =
        when {
          isAuthenticated -> com.example.ui.navigation.EmsRoutes.MAIN_HOME
          hasInstitutions && hasCompletedOnboarding -> com.example.ui.navigation.EmsRoutes.LOGIN
          hasCompletedOnboarding -> com.example.ui.navigation.EmsRoutes.INSTITUTION_SELECTION
          else -> com.example.ui.navigation.EmsRoutes.WELCOME
        }
      onNavigateNext(destination)
    }
  }

  LiquidGlassBackground(intenseWaves = true) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .systemBarsPadding()
          .padding(horizontal = 24.dp, vertical = 28.dp)
          .graphicsLayer {
            scaleX = scaleAnim.value
            scaleY = scaleAnim.value
            alpha = alphaAnim.value.coerceIn(0.25f, 1f)
          },
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Spacer(modifier = Modifier.height(16.dp))

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        EmsBrandEmblem(modifier = Modifier.size(136.dp))
        Spacer(modifier = Modifier.height(18.dp))
        Text(
          text = "EMS",
          style = MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp, fontWeight = FontWeight.ExtraBold),
          color = glass.textPrimary,
        )
        Text(
          text = stringResource(R.string.ems_full_title),
          style = MaterialTheme.typography.titleLarge,
          color = glass.textPrimary.copy(alpha = 0.9f),
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = stringResource(R.string.ems_motto),
          style = EmsScriptTextStyle.copy(fontSize = 24.sp),
          color = glass.goldAccent,
          textAlign = TextAlign.Center,
        )
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GlowingOpenBookGraphic(modifier = Modifier.fillMaxWidth(0.75f).height(90.dp))
        Spacer(modifier = Modifier.height(20.dp))
        CircularProgressIndicator(
          modifier = Modifier.size(34.dp),
          color = glass.cyanGlow,
          trackColor = glass.glassSurface,
          strokeWidth = 3.dp,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = stringResource(R.string.ems_tagline),
          style = EmsScriptTextStyle.copy(fontSize = 19.sp),
          color = glass.goldAccent.copy(alpha = 0.9f),
        )
      }
    }
  }
}

@Composable
private fun GlowingOpenBookGraphic(modifier: Modifier = Modifier) {
  val glass = EmsThemeTokens.glass
  Box(modifier = modifier, contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val cx = w / 2f

      drawCircle(
        brush =
          Brush.radialGradient(
            listOf(glass.goldAccent.copy(alpha = 0.35f), glass.cyanGlow.copy(alpha = 0.15f), Color.Transparent),
            center = Offset(cx, h * 0.5f),
            radius = w * 0.45f,
          ),
        center = Offset(cx, h * 0.5f),
        radius = w * 0.45f,
      )

      val leftPage =
        Path().apply {
          moveTo(cx, h * 0.80f)
          quadraticTo(w * 0.25f, h * 0.62f, w * 0.08f, h * 0.70f)
          lineTo(w * 0.16f, h * 0.32f)
          quadraticTo(w * 0.32f, h * 0.28f, cx, h * 0.48f)
          close()
        }
      val rightPage =
        Path().apply {
          moveTo(cx, h * 0.80f)
          quadraticTo(w * 0.75f, h * 0.62f, w * 0.92f, h * 0.70f)
          lineTo(w * 0.84f, h * 0.32f)
          quadraticTo(w * 0.68f, h * 0.28f, cx, h * 0.48f)
          close()
        }

      drawPath(
        path = leftPage,
        brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.88f), Color(0xFFB3E5FC).copy(alpha = 0.7f))),
      )
      drawPath(
        path = rightPage,
        brush = Brush.linearGradient(listOf(Color(0xFFB3E5FC).copy(alpha = 0.7f), Color.White.copy(alpha = 0.88f))),
      )
      drawPath(path = leftPage, color = glass.goldAccent, style = Stroke(width = 2.5f))
      drawPath(path = rightPage, color = glass.goldAccent, style = Stroke(width = 2.5f))
    }
  }
}
