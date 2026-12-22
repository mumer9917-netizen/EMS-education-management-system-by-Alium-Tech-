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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.Institution
import com.example.domain.model.InstitutionType
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.screens.dashboard.InstitutionLogoOrEmblem
import com.example.ui.theme.EmsGlassPalette
import com.example.ui.theme.EmsThemeTokens

@Composable
fun InstitutionSelectionScreen(
  institutions: List<Institution>,
  selectedInstitutionId: String,
  onSelectInstitution: (Institution) -> Unit,
  onSelectInstitutionType: (InstitutionType) -> Unit,
  onEditInstitution: (Institution) -> Unit,
  onDeleteInstitution: (Institution) -> Unit,
  onOpenCustomSetup: (InstitutionType) -> Unit,
  onBackClick: (() -> Unit)? = null,
) {
  val glass = EmsThemeTokens.glass
  var pickedType by remember(selectedInstitutionId, institutions) {
    mutableStateOf(
      institutions.firstOrNull { it.id == selectedInstitutionId }?.type ?: InstitutionType.SCHOOL
    )
  }
  var pendingDeleteInst by remember { mutableStateOf<Institution?>(null) }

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
              .imePadding()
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
            val accent = colorForType(type, glass)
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
              text = "Registered Institutions (${institutions.size})",
              style = MaterialTheme.typography.titleMedium,
              color = glass.goldAccent,
            )

            institutions.forEach { inst ->
              val isCurrent = inst.id == selectedInstitutionId
              val accent = colorForType(inst.type, glass)
              GlassCard(
                modifier = Modifier.fillMaxWidth().testTag("workspace_${inst.id}"),
                glowColor = if (isCurrent) glass.goldAccent else accent.copy(alpha = 0.35f),
                contentPadding = PaddingValues(14.dp),
                onClick = { onSelectInstitution(inst) },
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  InstitutionLogoOrEmblem(institution = inst, modifier = Modifier.size(48.dp))
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                      Text(
                        text = inst.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = glass.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                      )
                      if (isCurrent) {
                        Text(
                          text = "Active",
                          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                          color = glass.goldAccent,
                          maxLines = 1,
                        )
                      }
                    }
                    Text(
                      text = "${inst.type.displayName} • ${inst.activeSessionName}",
                      style = MaterialTheme.typography.bodySmall,
                      color = glass.cyanGlow,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    if (inst.principalName.isNotBlank()) {
                      Text(
                        text = "Principal: ${inst.principalName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    if (inst.address.isNotBlank()) {
                      Text(
                        text = "${inst.address} • ${inst.phone}",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                  IconButton(onClick = { onEditInstitution(inst) }) {
                    Icon(
                      imageVector = Icons.Rounded.Edit,
                      contentDescription = "Edit ${inst.name}",
                      tint = glass.cyanGlow,
                    )
                  }
                  IconButton(onClick = { pendingDeleteInst = inst }) {
                    Icon(
                      imageVector = Icons.Rounded.DeleteOutline,
                      contentDescription = "Delete ${inst.name}",
                      tint = glass.dangerGlow,
                    )
                  }
                }
              }
            }
          } else {
            GlassCard(
              modifier = Modifier.fillMaxWidth(),
              glowColor = glass.goldAccent.copy(alpha = 0.4f),
              contentPadding = PaddingValues(14.dp),
            ) {
              Text(
                text = "No campus registered yet. Tap Continue below to register your ${pickedType.displayName} with its name, logo, Principal name, phone, and address.",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          val hasMatchingCampus = institutions.any { it.type == pickedType }
          GlassButton(
            text =
              if (hasMatchingCampus) "Continue with ${pickedType.displayName}"
              else "Register ${pickedType.displayName}",
            onClick = { onSelectInstitutionType(pickedType) },
            trailingIcon = Icons.AutoMirrored.Rounded.ArrowForward,
            modifier = Modifier.fillMaxWidth().testTag("continue_institution_button"),
          )

          GlassOutlinedButton(
            text = "Register New Institution",
            onClick = { onOpenCustomSetup(pickedType) },
            leadingIcon = Icons.Rounded.AddBusiness,
            accentColor = glass.goldAccent,
            modifier = Modifier.fillMaxWidth().testTag("custom_institution_setup_button"),
          )

          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }

  pendingDeleteInst?.let { inst ->
    GlassDialog(
      onDismissRequest = { pendingDeleteInst = null },
      title = "Delete ${inst.name}?",
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
          text = "This permanently removes ${inst.name} and all records associated with it on this device.",
          style = MaterialTheme.typography.bodyMedium,
          color = glass.textSecondary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(
            text = "Cancel",
            onClick = { pendingDeleteInst = null },
            modifier = Modifier.weight(1f),
          )
          GlassButton(
            text = "Delete",
            onClick = {
              onDeleteInstitution(inst)
              pendingDeleteInst = null
            },
            modifier = Modifier.weight(1f),
          )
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
  }

private fun colorForType(type: InstitutionType, glass: EmsGlassPalette): Color =
  when (type) {
    InstitutionType.SCHOOL -> glass.cyanGlow
    InstitutionType.ACADEMY -> glass.emeraldGlow
    InstitutionType.COLLEGE -> glass.violetGlow
  }
