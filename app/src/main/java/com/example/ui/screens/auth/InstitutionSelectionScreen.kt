package com.example.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.Institution
import com.example.domain.model.InstitutionType
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.theme.EmsColors
import com.example.ui.theme.EmsThemeTokens

@Composable
fun InstitutionSelectionScreen(
  institutions: List<Institution>,
  selectedInstitutionId: String,
  onSelectInstitution: (Institution) -> Unit,
  onSelectInstitutionType: (InstitutionType) -> Unit,
  onOpenCustomSetup: () -> Unit,
  onBackClick: (() -> Unit)? = null,
) {
  val glass = EmsThemeTokens.glass
  var pickedType by remember(selectedInstitutionId, institutions) {
    mutableStateOf(
      institutions.firstOrNull { it.id == selectedInstitutionId }?.type ?: InstitutionType.SCHOOL
    )
  }

  LiquidGlassBackground {
    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
      GlassTopBar(
        title = stringResource(R.string.select_institution_title),
        subtitle = stringResource(R.string.select_institution_subtitle),
        onBackClick = onBackClick,
      )

      Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
          modifier =
            Modifier.widthIn(max = 600.dp)
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = "Choose Institution Category",
            style = MaterialTheme.typography.titleMedium,
            color = glass.cyanGlow,
          )

          InstitutionType.entries.forEach { type ->
            val selected = type == pickedType
            val accent = colorForType(type)
            GlassCard(
              modifier = Modifier.fillMaxWidth().testTag("inst_type_${type.name.lowercase()}"),
              glowColor = if (selected) accent else null,
              elevated = selected,
              contentPadding = PaddingValues(14.dp),
              onClick = { pickedType = type },
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(48.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .background(accent.copy(alpha = 0.18f))
                      .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = iconForType(type),
                    contentDescription = type.displayName,
                    tint = accent,
                    modifier = Modifier.size(26.dp),
                  )
                }
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = type.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = glass.textPrimary,
                  )
                  Text(
                    text = type.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary,
                  )
                }
                if (selected) {
                  Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = accent,
                    modifier = Modifier.size(24.dp),
                  )
                }
              }
            }
          }

          if (institutions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Active Campus Workspaces (${institutions.size} Isolated)",
              style = MaterialTheme.typography.titleMedium,
              color = glass.goldAccent,
            )

            institutions.forEach { inst ->
              val isCurrent = inst.id == selectedInstitutionId
              val accent = colorForType(inst.type)
              GlassCard(
                modifier = Modifier.fillMaxWidth().testTag("workspace_${inst.id}"),
                glowColor = if (isCurrent) glass.goldAccent else accent.copy(alpha = 0.35f),
                contentPadding = PaddingValues(14.dp),
                onClick = { onSelectInstitution(inst) },
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = inst.name,
                      style = MaterialTheme.typography.titleMedium,
                      color = glass.textPrimary,
                    )
                    Text(
                      text = "${inst.type.displayName} • ${inst.activeSessionName} • ${inst.enabledModules.size} modules",
                      style = MaterialTheme.typography.bodyMedium,
                      color = glass.textSecondary,
                    )
                  }
                  if (isCurrent) {
                    Text(
                      text = "Active",
                      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                      color = glass.goldAccent,
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          GlassButton(
            text = "Continue with ${pickedType.displayName}",
            onClick = { onSelectInstitutionType(pickedType) },
            trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
            modifier = Modifier.fillMaxWidth().testTag("continue_institution_button"),
          )

          GlassOutlinedButton(
            text = "Register / Configure New Institution",
            onClick = onOpenCustomSetup,
            leadingIcon = Icons.Rounded.AddBusiness,
            accentColor = glass.goldAccent,
            modifier = Modifier.fillMaxWidth().testTag("custom_institution_setup_button"),
          )

          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}

private fun iconForType(type: InstitutionType): ImageVector =
  when (type) {
    InstitutionType.SCHOOL -> Icons.Rounded.School
    InstitutionType.ACADEMY -> Icons.Rounded.MenuBook
    InstitutionType.COLLEGE -> Icons.Rounded.Apartment
    InstitutionType.UNIVERSITY -> Icons.Rounded.AccountBalance
  }

private fun colorForType(type: InstitutionType): Color =
  when (type) {
    InstitutionType.SCHOOL -> EmsColors.CyanGlow
    InstitutionType.ACADEMY -> EmsColors.EmeraldGlow
    InstitutionType.COLLEGE -> EmsColors.VioletGlow
    InstitutionType.UNIVERSITY -> EmsColors.GoldAccent
  }
