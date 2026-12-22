package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.theme.GlassRadii
import com.example.ui.theme.GlassSpacing

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(GlassRadii.card),
  glowColor: Color? = null,
  elevated: Boolean = false,
  contentPadding: PaddingValues = PaddingValues(GlassSpacing.lg),
  onClick: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && onClick != null) 0.98f else 1f,
      animationSpec = spring(stiffness = 500f),
      label = "glass_card_scale",
    )

  val surfaceTop =
    if (elevated) glass.glassSurfaceElevated else glass.glassSurface
  val surfaceBottom =
    if (glass.isDark) surfaceTop.copy(alpha = 0.72f) else surfaceTop.copy(alpha = 0.88f)
  val borderBrush =
    if (glowColor != null) {
      Brush.verticalGradient(
        listOf(
          glowColor.copy(alpha = if (glass.isDark) 0.78f else 0.82f),
          glass.glassBorderTop.copy(alpha = if (glass.isDark) 0.30f else 0.65f),
          glowColor.copy(alpha = if (glass.isDark) 0.40f else 0.55f),
        )
      )
    } else {
      Brush.verticalGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom))
    }

  val baseModifier =
    modifier
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .shadow(
        elevation = if (glass.isDark) 10.dp else 4.dp,
        shape = shape,
        ambientColor = glowColor ?: glass.cyanGlow,
        spotColor = glowColor ?: glass.blueGlow,
      )
      .clip(shape)
      .background(Brush.verticalGradient(listOf(surfaceTop, surfaceBottom)))
      .then(
        if (glowColor != null) {
          Modifier.background(
            Brush.radialGradient(
              colors = listOf(glowColor.copy(alpha = if (glass.isDark) 0.20f else 0.12f), Color.Transparent)
            )
          )
        } else {
          Modifier
        }
      )
      .border(BorderStroke(1.dp, borderBrush), shape)
      .then(
        if (onClick != null) {
          Modifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = glowColor ?: glass.cyanGlow),
            onClick = onClick,
          )
        } else {
          Modifier
        }
      )

  Column(modifier = baseModifier.padding(contentPadding), content = content)
}

@Composable
fun GlassStatisticsCard(
  value: String,
  label: String,
  icon: ImageVector,
  accentColor: Color,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
) {
  val glass = EmsThemeTokens.glass
  GlassCard(
    modifier = modifier,
    shape = RoundedCornerShape(18.dp),
    glowColor = accentColor,
    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
    onClick = onClick,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Box(
        modifier =
          Modifier.size(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = 0.20f))
            .border(1.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = accentColor,
          modifier = Modifier.size(20.dp),
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = glass.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = glass.textSecondary,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun GlassActionTile(
  title: String,
  icon: ImageVector,
  accentColor: Color,
  modifier: Modifier = Modifier,
  badgeText: String? = null,
  minHeight: Dp = 108.dp,
  onClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  GlassCard(
    modifier = modifier.fillMaxWidth().defaultMinSize(minHeight = minHeight),
    shape = RoundedCornerShape(18.dp),
    glowColor = accentColor.copy(alpha = 0.55f),
    contentPadding = PaddingValues(12.dp),
    onClick = onClick,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
              Brush.linearGradient(
                listOf(accentColor.copy(alpha = 0.30f), accentColor.copy(alpha = 0.12f))
              )
            )
            .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = accentColor,
          modifier = Modifier.size(22.dp),
        )
      }
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = glass.textPrimary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      if (badgeText != null) {
        Text(
          text = badgeText,
          style = MaterialTheme.typography.labelSmall,
          color = accentColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
