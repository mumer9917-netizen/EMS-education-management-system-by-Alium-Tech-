package com.example.ui.screens.modules

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.EmsModule
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassSearchBar
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.theme.EmsColors
import com.example.ui.theme.EmsThemeTokens
import com.example.util.rememberLocalPhotoBitmap

@Composable
fun ModuleGlassScaffold(
  module: EmsModule,
  subtitle: String,
  onBackClick: () -> Unit,
  onAddClick: (() -> Unit)? = null,
  addButtonLabel: String = "Add",
  feedbackMessage: String? = null,
  isErrorFeedback: Boolean = false,
  onDismissFeedback: () -> Unit = {},
  content: @Composable ColumnScope.() -> Unit,
) {
  val glass = EmsThemeTokens.glass
  LiquidGlassBackground {
    Box(
      modifier = Modifier.fillMaxSize().navigationBarsPadding().imePadding(),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 760.dp).fillMaxSize(),
      ) {
        GlassTopBar(
          title = module.title,
          subtitle = subtitle,
          onBackClick = onBackClick,
          actions = {
            if (onAddClick != null) {
              IconButton(
                onClick = onAddClick,
                modifier = Modifier.testTag("module_add_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Add,
                  contentDescription = addButtonLabel,
                  tint = glass.cyanGlow,
                  modifier = Modifier.size(24.dp),
                )
              }
            }
          },
        )

        if (!feedbackMessage.isNullOrBlank()) {
          val tone = if (isErrorFeedback) glass.dangerGlow else glass.emeraldGlow
          GlassCard(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            glowColor = tone,
            contentPadding = PaddingValues(12.dp),
            onClick = onDismissFeedback,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(Icons.Rounded.Info, contentDescription = null, tint = tone, modifier = Modifier.size(18.dp))
              Text(
                text = feedbackMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textPrimary,
                modifier = Modifier.weight(1f),
              )
              Text("Dismiss", style = MaterialTheme.typography.labelSmall, color = tone)
            }
          }
        }

        Column(
          modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          content = content,
        )
      }
    }
  }
}

@Composable
fun ModuleSearchFilterBar(
  query: String,
  onQueryChange: (String) -> Unit,
  placeholder: String,
  filters: List<String> = emptyList(),
  selectedFilter: String = "",
  onFilterSelect: (String) -> Unit = {},
  sortLabel: String? = null,
  onToggleSort: (() -> Unit)? = null,
) {
  val glass = EmsThemeTokens.glass
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      GlassSearchBar(
        query = query,
        onQueryChange = onQueryChange,
        placeholder = placeholder,
        modifier = Modifier.weight(1f).testTag("module_search_bar"),
      )
      if (onToggleSort != null && sortLabel != null) {
        IconButton(
          onClick = onToggleSort,
          modifier =
            Modifier.size(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(glass.glassSurface)
              .border(1.dp, glass.glassBorderTop.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
              .testTag("module_sort_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.Sort,
            contentDescription = "Sort: $sortLabel",
            tint = glass.goldAccent,
          )
        }
      }
    }

    if (filters.isNotEmpty()) {
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        filters.forEach { filter ->
          FilterChip(
            selected = filter == selectedFilter,
            onClick = { onFilterSelect(filter) },
            label = { Text(filter) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = glass.cyanGlow.copy(alpha = 0.22f),
                selectedLabelColor = glass.cyanGlow,
                containerColor = glass.glassSurface,
                labelColor = glass.textSecondary,
              ),
          )
        }
        if (sortLabel != null) {
          Text(
            text = "Sort: $sortLabel",
            style = MaterialTheme.typography.labelSmall,
            color = glass.goldAccent,
          )
        }
      }
    }
  }
}

@Composable
fun RecordActionButtons(
  onEdit: (() -> Unit)? = null,
  onDelete: (() -> Unit)? = null,
) {
  val glass = EmsThemeTokens.glass
  Row(verticalAlignment = Alignment.CenterVertically) {
    if (onEdit != null) {
      IconButton(onClick = onEdit) {
        Icon(
          imageVector = Icons.Rounded.Edit,
          contentDescription = "Edit record",
          tint = glass.cyanGlow,
          modifier = Modifier.size(20.dp),
        )
      }
    }
    if (onDelete != null) {
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Rounded.Delete,
          contentDescription = "Delete record",
          tint = EmsColors.CoralRed,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}

@Composable
fun EmptyModuleStateCard(message: String, onActionClick: (() -> Unit)? = null, actionLabel: String = "Add New") {
  val glass = EmsThemeTokens.glass
  GlassCard(
    modifier = Modifier.fillMaxWidth(),
    glowColor = glass.blueGlow.copy(alpha = 0.35f),
    contentPadding = PaddingValues(18.dp),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = glass.textSecondary,
        textAlign = TextAlign.Center,
      )
      if (onActionClick != null) {
        GlassOutlinedButton(
          text = actionLabel,
          onClick = onActionClick,
          leadingIcon = Icons.Rounded.Add,
          accentColor = glass.cyanGlow,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

@Composable
fun StatusPill(label: String, color: Color) {
  val glass = EmsThemeTokens.glass
  val bgAlpha = if (glass.isDark) 0.18f else 0.14f
  val borderAlpha = if (glass.isDark) 0.55f else 0.65f
  Box(
    modifier =
      Modifier.clip(RoundedCornerShape(10.dp))
        .background(color.copy(alpha = bgAlpha))
        .border(1.dp, color.copy(alpha = borderAlpha), RoundedCornerShape(10.dp))
        .padding(horizontal = 8.dp, vertical = 3.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = color,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun ModuleAvatarBadge(
  name: String,
  accent: Color,
  photoPath: String = "",
  size: Dp = 44.dp,
) {
  val photo = rememberLocalPhotoBitmap(photoPath)
  val initials =
    name
      .split(" ")
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercaseChar().toString() }
      .ifBlank { "EM" }
  Box(
    modifier =
      Modifier.size(size)
        .clip(CircleShape)
        .background(accent.copy(alpha = 0.20f))
        .border(1.5.dp, accent.copy(alpha = 0.72f), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    if (photo != null) {
      Image(
        bitmap = photo,
        contentDescription = "$name photo",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().clip(CircleShape),
      )
    } else {
      Text(
        text = initials,
        style =
          if (size >= 60.dp) MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
          else MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = accent,
      )
    }
  }
}

@Composable
fun StudentPhotoPickerRow(
  name: String,
  photoPath: String,
  accent: Color,
  onPickPhoto: () -> Unit,
  onClearPhoto: (() -> Unit)? = null,
) {
  val glass = EmsThemeTokens.glass
  GlassCard(
    modifier = Modifier.fillMaxWidth(),
    glowColor = accent.copy(alpha = 0.45f),
    contentPadding = PaddingValues(12.dp),
    onClick = onPickPhoto,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(contentAlignment = Alignment.BottomEnd) {
        ModuleAvatarBadge(name = name.ifBlank { "Student" }, accent = accent, photoPath = photoPath, size = 68.dp)
        Box(
          modifier =
            Modifier.size(24.dp)
              .clip(CircleShape)
              .background(Brush.linearGradient(listOf(accent, glass.blueGlow)))
              .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Rounded.CameraAlt, contentDescription = "Pick photo", tint = Color.White, modifier = Modifier.size(14.dp))
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = if (photoPath.isBlank()) "Add Student Photo" else "Student Photo Attached",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
        )
        Text(
          text = "Tap to pick portrait from device gallery (offline & encrypted locally)",
          style = MaterialTheme.typography.bodySmall,
          color = glass.textSecondary,
        )
      }
      if (photoPath.isNotBlank() && onClearPhoto != null) {
        IconButton(
          onClick = onClearPhoto,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = EmsColors.CoralRed)
        }
      }
    }
  }
}

@Composable
fun ConfirmDeleteDialog(
  title: String,
  message: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  GlassDialog(onDismissRequest = onDismiss, title = title) {
    Text(text = message, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
    Spacer(modifier = Modifier.height(14.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      GlassOutlinedButton(text = "Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
      GlassButton(
        text = "Delete",
        onClick = onConfirm,
        gradientColors = listOf(EmsColors.CoralRed, Color(0xFFB71C1C)),
        modifier = Modifier.weight(1f),
      )
    }
  }
}

fun formatRs(amount: Long): String = "Rs. %,d".format(amount)
