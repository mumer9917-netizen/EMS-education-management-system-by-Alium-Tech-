package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmsColors
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.theme.GlassRadii

@Composable
fun GlassButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  trailingIcon: ImageVector? = null,
  enabled: Boolean = true,
  isLoading: Boolean = false,
  gradientColors: List<Color>? = null,
) {
  val glass = EmsThemeTokens.glass
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && enabled) 0.97f else 1f,
      animationSpec = spring(stiffness = 500f),
      label = "glass_btn_scale",
    )

  val shape = RoundedCornerShape(GlassRadii.pill)
  val activeGradient = gradientColors ?: glass.primaryButtonGradient
  val brush =
    if (enabled) {
      Brush.horizontalGradient(activeGradient)
    } else {
      Brush.horizontalGradient(listOf(Color.Gray.copy(alpha = 0.55f), Color.Gray.copy(alpha = 0.45f)))
    }

  Box(
    modifier =
      modifier
        .defaultMinSize(minHeight = 48.dp)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(shape)
        .background(brush)
        .border(BorderStroke(1.dp, Color.White.copy(alpha = 0.38f)), shape)
        .clickable(
          enabled = enabled && !isLoading,
          interactionSource = interactionSource,
          indication = ripple(color = Color.White),
          onClick = onClick,
        )
        .padding(horizontal = 12.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    if (isLoading) {
      CircularProgressIndicator(
        modifier = Modifier.size(22.dp),
        color = Color.White,
        strokeWidth = 2.5.dp,
      )
    } else {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        if (leadingIcon != null) {
          Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
          text = text,
          style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
          color = Color.White,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
        if (trailingIcon != null) {
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = trailingIcon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
fun GlassOutlinedButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  accentColor: Color? = null,
  enabled: Boolean = true,
) {
  val glass = EmsThemeTokens.glass
  val borderColor = accentColor ?: glass.glassBorderBottom
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed && enabled) 0.98f else 1f,
      animationSpec = spring(stiffness = 500f),
      label = "glass_outlined_btn_scale",
    )

  val shape = RoundedCornerShape(GlassRadii.pill)
  Box(
    modifier =
      modifier
        .defaultMinSize(minHeight = 48.dp)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(shape)
        .background(glass.glassSurface)
        .border(BorderStroke(1.dp, borderColor), shape)
        .clickable(
          enabled = enabled,
          interactionSource = interactionSource,
          indication = ripple(color = accentColor ?: glass.cyanGlow),
          onClick = onClick,
        )
        .padding(horizontal = 12.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = accentColor ?: glass.cyanGlow,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        color = glass.textPrimary,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun GlassTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  isPassword: Boolean = false,
  isError: Boolean = false,
  errorText: String? = null,
  singleLine: Boolean = true,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
  val glass = EmsThemeTokens.glass
  var passwordVisible by remember { mutableStateOf(false) }

  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    modifier = modifier.fillMaxWidth(),
    label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
    leadingIcon =
      leadingIcon?.let { icon ->
        {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isError) glass.dangerGlow else glass.cyanGlow,
          )
        }
      },
    trailingIcon =
      if (isPassword) {
        {
          IconButton(onClick = { passwordVisible = !passwordVisible }) {
            Icon(
              imageVector =
                if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
              contentDescription = if (passwordVisible) "Hide password" else "Show password",
              tint = glass.textSecondary,
            )
          }
        }
      } else {
        null
      },
    visualTransformation =
      if (isPassword && !passwordVisible) PasswordVisualTransformation()
      else VisualTransformation.None,
    isError = isError,
    supportingText =
      if (isError && !errorText.isNullOrBlank()) {
        { Text(errorText, color = glass.dangerGlow) }
      } else {
        null
      },
    singleLine = singleLine,
    keyboardOptions = keyboardOptions,
    keyboardActions = keyboardActions,
    shape = RoundedCornerShape(18.dp),
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedContainerColor = glass.glassSurfaceElevated,
        unfocusedContainerColor = glass.glassSurface,
        errorContainerColor = glass.glassSurface,
        focusedBorderColor = glass.cyanGlow,
        unfocusedBorderColor =
          if (glass.isDark) glass.glassBorderTop.copy(alpha = 0.45f)
          else glass.glassBorderTop,
        errorBorderColor = glass.dangerGlow,
        focusedTextColor = glass.textPrimary,
        unfocusedTextColor = glass.textPrimary,
        focusedLabelColor = glass.cyanGlow,
        unfocusedLabelColor = glass.textSecondary,
        cursorColor = glass.cyanGlow,
      ),
  )
}

@Composable
fun GlassSearchBar(
  query: String,
  onQueryChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
) {
  val glass = EmsThemeTokens.glass
  OutlinedTextField(
    value = query,
    onValueChange = onQueryChange,
    modifier = modifier.fillMaxWidth().defaultMinSize(minHeight = 52.dp),
    placeholder = {
      Text(
        text = placeholder,
        color = glass.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    },
    leadingIcon = {
      Icon(
        imageVector = Icons.Rounded.Search,
        contentDescription = placeholder,
        tint = glass.cyanGlow,
      )
    },
    trailingIcon =
      if (query.isNotEmpty()) {
        {
          IconButton(onClick = { onQueryChange("") }) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Clear search",
              tint = glass.textSecondary,
            )
          }
        }
      } else {
        null
      },
    singleLine = true,
    shape = RoundedCornerShape(24.dp),
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedContainerColor = glass.glassSurfaceElevated,
        unfocusedContainerColor = glass.glassSurface,
        focusedBorderColor = glass.cyanGlow,
        unfocusedBorderColor =
          if (glass.isDark) glass.glassBorderTop.copy(alpha = 0.4f)
          else glass.glassBorderTop,
        focusedTextColor = glass.textPrimary,
        unfocusedTextColor = glass.textPrimary,
        cursorColor = glass.cyanGlow,
      ),
  )
}

@Composable
fun <T> GlassTabBar(
  items: List<T>,
  selectedItem: T,
  labelFor: (T) -> String,
  onSelect: (T) -> Unit,
  modifier: Modifier = Modifier,
  activeColor: Color? = null,
) {
  val glass = EmsThemeTokens.glass
  val highlight = activeColor ?: glass.cyanGlow

  Row(
    modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    items.forEach { item ->
      val selected = item == selectedItem
      val shape = RoundedCornerShape(16.dp)
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .defaultMinSize(minHeight = 44.dp)
            .clip(shape)
            .background(
              if (selected) {
                Brush.horizontalGradient(
                  listOf(highlight.copy(alpha = 0.35f), glass.blueGlow.copy(alpha = 0.25f))
                )
              } else {
                Brush.horizontalGradient(listOf(glass.glassSurface, glass.glassSurface))
              }
            )
            .border(
              BorderStroke(
                width = 1.dp,
                color = if (selected) highlight else glass.glassBorderTop.copy(alpha = 0.35f),
              ),
              shape = shape,
            )
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = ripple(color = highlight),
              onClick = { onSelect(item) },
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = labelFor(item),
          style =
            MaterialTheme.typography.labelLarge.copy(
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
          color = if (selected) glass.textPrimary else glass.textSecondary,
          maxLines = 1,
          softWrap = false,
        )
      }
    }
  }
}
