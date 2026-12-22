package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.EmsColors
import com.example.ui.theme.EmsScriptTextStyle
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.theme.GlassRadii
import com.example.ui.theme.GlassSpacing

data class GlassNavItem(
  val id: String,
  val label: String,
  val icon: ImageVector,
  val badgeCount: Int = 0,
)

@Composable
fun GlassTopBar(
  title: String,
  subtitle: String? = null,
  onBackClick: (() -> Unit)? = null,
  actions: @Composable RowScope.() -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val glass = EmsThemeTokens.glass
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = GlassSpacing.lg, vertical = GlassSpacing.sm),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (onBackClick != null) {
      Box(
        modifier =
          Modifier.size(48.dp)
            .clip(CircleShape)
            .background(glass.glassSurface)
            .border(
              1.dp,
              if (glass.isDark) glass.glassBorderTop.copy(alpha = 0.45f) else glass.glassBorderTop,
              CircleShape,
            ),
        contentAlignment = Alignment.Center,
      ) {
        IconButton(onClick = onBackClick) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.back),
            tint = glass.textPrimary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
      Spacer(modifier = Modifier.width(12.dp))
    }

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = glass.textPrimary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = glass.textSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
      content = actions,
    )
  }
}

@Composable
fun GlassNavigationBar(
  items: List<GlassNavItem>,
  selectedId: String,
  onSelect: (GlassNavItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = EmsThemeTokens.glass
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .windowInsetsPadding(WindowInsets.navigationBars)
        .padding(horizontal = 12.dp, vertical = 8.dp)
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(GlassRadii.navBar))
          .background(glass.navBarSurface)
          .border(
            BorderStroke(
              1.dp,
              Brush.verticalGradient(listOf(glass.glassBorderTop, glass.glassBorderBottom)),
            ),
            RoundedCornerShape(GlassRadii.navBar),
          )
          .padding(horizontal = 6.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      items.forEach { item ->
        val selected = item.id == selectedId
        val activeTint = if (glass.isDark) glass.goldAccent else glass.blueGlow
        val itemShape = RoundedCornerShape(18.dp)

        Column(
          modifier =
            Modifier.weight(1f)
              .defaultMinSize(minHeight = 52.dp)
              .clip(itemShape)
              .background(if (selected) glass.navActivePill else Color.Transparent)
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = activeTint),
                onClick = { onSelect(item) },
              )
              .padding(vertical = 6.dp, horizontal = 2.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Box {
            Icon(
              imageVector = item.icon,
              contentDescription = item.label,
              tint = if (selected) activeTint else glass.textSecondary,
              modifier = Modifier.size(22.dp),
            )
            if (item.badgeCount > 0) {
              Box(
                modifier =
                  Modifier.align(Alignment.TopEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(EmsColors.CoralRed),
                contentAlignment = Alignment.Center,
              ) {
                Text(
                  text = item.badgeCount.coerceAtMost(9).toString(),
                  style = MaterialTheme.typography.labelSmall,
                  color = Color.White,
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = item.label,
            style =
              MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              ),
            color = if (selected) activeTint else glass.textSecondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
fun GlassDialog(
  onDismissRequest: () -> Unit,
  title: String,
  content: @Composable ColumnScope.() -> Unit,
) {
  val glass = EmsThemeTokens.glass
  Dialog(
    onDismissRequest = onDismissRequest,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .imePadding()
          .padding(horizontal = 16.dp, vertical = 20.dp),
      contentAlignment = Alignment.Center,
    ) {
      GlassCard(
        modifier = Modifier.fillMaxWidth().widthIn(max = 540.dp),
        elevated = true,
        glowColor = glass.cyanGlow,
        contentPadding = PaddingValues(20.dp),
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassBottomSheet(
  onDismissRequest: () -> Unit,
  title: String,
  content: @Composable ColumnScope.() -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ModalBottomSheet(
    onDismissRequest = onDismissRequest,
    sheetState = sheetState,
    containerColor = if (glass.isDark) Color(0xFF0A1428) else Color.White,
    contentColor = glass.textPrimary,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .navigationBarsPadding()
          .imePadding()
          .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
        color = glass.textPrimary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      content()
      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

@Composable
fun EmsBrandEmblem(
  modifier: Modifier = Modifier,
) {
  Image(
    painter = painterResource(id = R.drawable.ems_brand_logo),
    contentDescription = stringResource(R.string.ems_full_title),
    modifier = modifier.clip(RoundedCornerShape(20.dp)),
    contentScale = ContentScale.Crop,
  )
}

@Composable
fun EmsCampusIllustration(
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(18.dp))
        .background(
          Brush.verticalGradient(
            listOf(Color(0xFF1E5FA8), Color(0xFF5FA8E8), Color(0xFF2D6A4F))
          )
        )
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height

      // Sky sun glow
      drawCircle(
        brush =
          Brush.radialGradient(
            listOf(Color(0xFFFFF3B0).copy(alpha = 0.85f), Color.Transparent),
            center = Offset(w * 0.82f, h * 0.2f),
            radius = w * 0.35f,
          ),
        center = Offset(w * 0.82f, h * 0.2f),
        radius = w * 0.35f,
      )

      // Green campus lawn
      drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF3E8E41), Color(0xFF1B4332))),
        topLeft = Offset(0f, h * 0.72f),
        size = Size(w, h * 0.28f),
      )

      // Main academic brick/glass building
      val bLeft = w * 0.12f
      val bTop = h * 0.30f
      val bW = w * 0.76f
      val bH = h * 0.44f
      drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFD88C68), Color(0xFFA8573B))),
        topLeft = Offset(bLeft, bTop),
        size = Size(bW, bH),
        cornerRadius = CornerRadius(6f, 6f),
      )

      // Center glass atrium
      drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF64B5F6), Color(0xFF1E3A5F))),
        topLeft = Offset(w * 0.38f, h * 0.24f),
        size = Size(w * 0.24f, h * 0.50f),
      )

      // Window grid
      for (col in 0..2) {
        for (row in 0..2) {
          drawRect(
            color = Color(0xFFBCE0FD),
            topLeft = Offset(bLeft + w * 0.04f + col * w * 0.06f, bTop + h * 0.06f + row * h * 0.10f),
            size = Size(w * 0.038f, h * 0.06f),
          )
          drawRect(
            color = Color(0xFFBCE0FD),
            topLeft = Offset(w * 0.65f + col * w * 0.06f, bTop + h * 0.06f + row * h * 0.10f),
            size = Size(w * 0.038f, h * 0.06f),
          )
        }
      }

      // Trees left & right
      drawCircle(color = Color(0xFF2E7D32), radius = w * 0.07f, center = Offset(w * 0.08f, h * 0.67f))
      drawCircle(color = Color(0xFF388E3C), radius = w * 0.08f, center = Offset(w * 0.91f, h * 0.66f))

      // Curved gold ribbon edge
      val ribbon =
        Path().apply {
          moveTo(0f, h * 0.02f)
          quadraticTo(w * 0.16f, h * 0.45f, 0f, h * 0.98f)
        }
      drawPath(
        path = ribbon,
        color = EmsColors.GoldAccent.copy(alpha = 0.75f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f),
      )
    }
  }
}

@Composable
fun EmsTaglineBanner(modifier: Modifier = Modifier) {
  val glass = EmsThemeTokens.glass
  GlassCard(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    glowColor = glass.goldAccent,
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier =
          Modifier.size(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(glass.goldAccent.copy(alpha = 0.2f))
            .border(1.dp, glass.goldAccent.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.School,
          contentDescription = null,
          tint = glass.goldAccent,
          modifier = Modifier.size(26.dp),
        )
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.ems_tagline),
          style = EmsScriptTextStyle.copy(fontSize = 21.sp),
          color = glass.goldAccent,
        )
        Text(
          text = stringResource(R.string.ems_motto),
          style = MaterialTheme.typography.labelMedium,
          color = glass.textSecondary,
        )
      }
    }
  }
}
