package com.example.ui.screens.setup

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.EmsModule
import com.example.domain.model.Institution
import com.example.domain.model.InstitutionType
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTabBar
import com.example.ui.components.GlassTextField
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.AuthOperationState

@Composable
fun InstitutionSetupScreen(
  existingInstitution: Institution?,
  createNewMode: Boolean,
  authState: AuthOperationState,
  onSaveInstitution: (
    institutionId: String?,
    name: String,
    type: InstitutionType,
    motto: String,
    email: String,
    phone: String,
    address: String,
    sessionName: String,
    enabledModules: Set<EmsModule>,
  ) -> Unit,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  var type by remember(existingInstitution, createNewMode) {
    mutableStateOf(
      if (createNewMode) InstitutionType.SCHOOL
      else existingInstitution?.type ?: InstitutionType.SCHOOL
    )
  }
  var name by remember(existingInstitution, createNewMode) {
    mutableStateOf(if (createNewMode) "" else existingInstitution?.name ?: "")
  }
  var motto by remember(existingInstitution, createNewMode) {
    mutableStateOf(if (createNewMode) "Happy Institute, Happy Future" else existingInstitution?.motto ?: "")
  }
  var email by remember(existingInstitution, createNewMode) {
    mutableStateOf(if (createNewMode) "" else existingInstitution?.email ?: "")
  }
  var phone by remember(existingInstitution, createNewMode) {
    mutableStateOf(if (createNewMode) "" else existingInstitution?.phone ?: "")
  }
  var address by remember(existingInstitution, createNewMode) {
    mutableStateOf(if (createNewMode) "" else existingInstitution?.address ?: "")
  }
  var sessionName by remember(existingInstitution, createNewMode) {
    mutableStateOf(if (createNewMode) "2026 - 2027" else existingInstitution?.activeSessionName ?: "2026 - 2027")
  }
  var enabledModules by remember(existingInstitution, createNewMode) {
    mutableStateOf(
      if (createNewMode) type.defaultModules
      else existingInstitution?.enabledModules ?: type.defaultModules
    )
  }

  LiquidGlassBackground {
    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
      GlassTopBar(
        title = stringResource(R.string.institution_setup),
        subtitle = "Customize branding, session & active modules",
        onBackClick = onBackClick,
      )

      Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
          modifier =
            Modifier.widthIn(max = 600.dp)
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = glass.cyanGlow,
            contentPadding = PaddingValues(16.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text = "Institution Type",
                style = MaterialTheme.typography.titleMedium,
                color = glass.cyanGlow,
              )
              GlassTabBar(
                items = InstitutionType.entries,
                selectedItem = type,
                labelFor = { it.displayName },
                onSelect = { newType ->
                  type = newType
                  if (createNewMode) {
                    enabledModules = newType.defaultModules
                  }
                },
              )

              GlassTextField(
                value = name,
                onValueChange = { name = it },
                label = "Institution Name",
                leadingIcon = Icons.Rounded.School,
                modifier = Modifier.testTag("setup_inst_name_input"),
              )
              GlassTextField(
                value = motto,
                onValueChange = { motto = it },
                label = "Motto / Tagline",
                leadingIcon = Icons.Rounded.Star,
              )
              GlassTextField(
                value = sessionName,
                onValueChange = { sessionName = it },
                label = "Academic Session (e.g. 2026 - 2027)",
                leadingIcon = Icons.Rounded.CalendarMonth,
              )
              GlassTextField(
                value = email,
                onValueChange = { email = it },
                label = "Official Email",
                leadingIcon = Icons.Rounded.Email,
              )
              GlassTextField(
                value = phone,
                onValueChange = { phone = it },
                label = "Contact Phone",
                leadingIcon = Icons.Rounded.Phone,
              )
              GlassTextField(
                value = address,
                onValueChange = { address = it },
                label = "Campus Address",
                leadingIcon = Icons.Rounded.LocationOn,
              )
            }
          }

          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = glass.goldAccent,
            contentPadding = PaddingValues(16.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text(
                text = "Dynamic Modules Configuration",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = glass.goldAccent,
              )
              Text(
                text = "Enable or disable modules tailored for your ${type.displayName}",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
              )

              EmsModule.entries.forEachIndexed { idx, module ->
                val checked = module in enabledModules
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                      text = module.title,
                      style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                      color = glass.textPrimary,
                    )
                    Text(
                      text = module.shortDescription,
                      style = MaterialTheme.typography.bodyMedium,
                      color = glass.textSecondary,
                    )
                  }
                  Switch(
                    checked = checked,
                    onCheckedChange = { isChecked ->
                      enabledModules =
                        if (isChecked) enabledModules + module else enabledModules - module
                    },
                    colors =
                      SwitchDefaults.colors(
                        checkedThumbColor = glass.textPrimary,
                        checkedTrackColor = glass.cyanGlow,
                      ),
                  )
                }
                if (idx < EmsModule.entries.lastIndex) {
                  HorizontalDivider(color = glass.glassBorderTop.copy(alpha = 0.16f))
                }
              }
            }
          }

          if (authState is AuthOperationState.Error) {
            Text(authState.message, color = glass.dangerGlow, style = MaterialTheme.typography.bodyMedium)
          }

          GlassButton(
            text = stringResource(R.string.save_changes),
            onClick = {
              onSaveInstitution(
                if (createNewMode) null else existingInstitution?.id,
                name,
                type,
                motto,
                email,
                phone,
                address,
                sessionName,
                enabledModules,
              )
            },
            isLoading = authState is AuthOperationState.Loading,
            modifier = Modifier.fillMaxWidth().testTag("save_institution_button"),
          )

          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}
