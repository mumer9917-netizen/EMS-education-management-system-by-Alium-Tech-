package com.example.ui.screens.modules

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
      modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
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
  Box(
    modifier =
      Modifier.clip(RoundedCornerShape(10.dp))
        .background(color.copy(alpha = 0.18f))
        .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
        .padding(horizontal = 8.dp, vertical = 3.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
      color = color,
    )
  }
}

@Composable
fun ModuleAvatarBadge(name: String, accent: Color) {
  val initials =
    name
      .split(" ")
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercaseChar().toString() }
      .ifBlank { "EM" }
  Box(
    modifier =
      Modifier.size(44.dp)
        .clip(CircleShape)
        .background(accent.copy(alpha = 0.20f))
        .border(1.dp, accent.copy(alpha = 0.65f), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initials,
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
      color = accent,
    )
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
