package com.example.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.EmsCampusIllustration
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.theme.EmsScriptTextStyle
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.theme.GlassSpacing

@Composable
fun WelcomeScreen(
  onGetStarted: () -> Unit,
  onSkip: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  LiquidGlassBackground(intenseWaves = true) {
    Box(
      modifier = Modifier.fillMaxSize().systemBarsPadding(),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier =
          Modifier.widthIn(max = 560.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = stringResource(R.string.welcome_to_ems),
            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            color = glass.textPrimary,
            textAlign = TextAlign.Center,
          )
          Text(
            text = stringResource(R.string.welcome_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = glass.textSecondary,
            textAlign = TextAlign.Center,
          )

          Spacer(modifier = Modifier.height(8.dp))

          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = glass.cyanGlow,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(10.dp),
          ) {
            EmsCampusIllustration(modifier = Modifier.fillMaxWidth().height(190.dp))
          }

          Spacer(modifier = Modifier.height(6.dp))

          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = glass.emeraldGlow.copy(alpha = 0.55f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(GlassSpacing.lg),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              WelcomeHighlightRow("Manage Students, Teachers & Academic Sessions")
              WelcomeHighlightRow("Track Attendance, Fees, Exams & Timetables")
              WelcomeHighlightRow("Multi-Institution Isolation for Schools, Academies & Colleges")
            }
          }
        }

        Column(
          modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          GlassButton(
            text = stringResource(R.string.get_started),
            onClick = onGetStarted,
            trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
            modifier = Modifier.fillMaxWidth().testTag("welcome_get_started_button"),
          )

          TextButton(
            onClick = onSkip,
            modifier = Modifier.testTag("welcome_skip_button"),
          ) {
            Text(
              text = stringResource(R.string.skip),
              style = MaterialTheme.typography.labelLarge,
              color = glass.textSecondary,
            )
          }

          Text(
            text = stringResource(R.string.ems_tagline),
            style = EmsScriptTextStyle.copy(fontSize = 20.sp),
            color = glass.goldAccent,
          )
        }
      }
    }
  }
}

@Composable
private fun WelcomeHighlightRow(text: String) {
  val glass = EmsThemeTokens.glass
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Icon(
      imageVector = Icons.Rounded.CheckCircle,
      contentDescription = null,
      tint = glass.emeraldGlow,
      modifier = Modifier.size(22.dp),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.bodyLarge,
      color = glass.textPrimary,
    )
  }
}
