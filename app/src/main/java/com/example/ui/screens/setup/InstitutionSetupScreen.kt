package com.example.ui.screens.setup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.EmsModule
import com.example.domain.model.Institution
import com.example.domain.model.InstitutionType
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTabBar
import com.example.ui.components.GlassTextField
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LiquidGlassBackground
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.AuthOperationState
import com.example.util.LocalPhotoHelper
import com.example.util.rememberLocalPhotoBitmap

@Composable
fun InstitutionSetupScreen(
  existingInstitution: Institution?,
  createNewMode: Boolean,
  preselectedType: InstitutionType = InstitutionType.SCHOOL,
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
    principalName: String,
    logoPath: String,
  ) -> Unit,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val context = LocalContext.current

  var type by remember(existingInstitution, createNewMode, preselectedType) {
    mutableStateOf(
      if (createNewMode) preselectedType
      else existingInstitution?.type ?: preselectedType
    )
  }
  var name by remember(existingInstitution, createNewMode) {
    mutableStateOf(if (createNewMode) "" else existingInstitution?.name ?: "")
  }
  var principalName by remember(existingInstitution, createNewMode) {
    mutableStateOf(if (createNewMode) "" else existingInstitution?.principalName ?: "")
  }
  var motto by remember(existingInstitution, createNewMode) {
    mutableStateOf(if (createNewMode) "" else existingInstitution?.motto ?: "")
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
  var logoPath by remember(existingInstitution, createNewMode) {
    mutableStateOf(if (createNewMode) "" else existingInstitution?.logoPath ?: "")
  }
  var enabledModules by remember(existingInstitution, createNewMode, preselectedType) {
    mutableStateOf(
      if (createNewMode) preselectedType.defaultModules
      else existingInstitution?.enabledModules ?: preselectedType.defaultModules
    )
  }
  var localValidationError by remember { mutableStateOf<String?>(null) }

  val logoBitmap = rememberLocalPhotoBitmap(logoPath)
  val logoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        LocalPhotoHelper.savePickedPhotoToInternalStorage(context, uri, prefix = "inst_logo")
          .onSuccess { savedPath ->
            logoPath = savedPath
            localValidationError = null
          }
          .onFailure { err ->
            localValidationError = err.message ?: "Unable to import selected logo."
          }
      }
    }

  LiquidGlassBackground {
    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
      GlassTopBar(
        title =
          if (createNewMode || existingInstitution == null) "Register Institution"
          else stringResource(R.string.institution_setup),
        subtitle = "Name, Logo, Principal, Address & Modules",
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
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // Institution Logo Card (Add / Replace / Remove)
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = glass.goldAccent,
            contentPadding = PaddingValues(16.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text = "Institution Logo & Identity",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = glass.goldAccent,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
              ) {
                Box(
                  modifier =
                    Modifier.size(82.dp)
                      .clip(RoundedCornerShape(18.dp))
                      .background(glass.glassSurfaceElevated)
                      .border(1.5.dp, glass.goldAccent.copy(alpha = 0.7f), RoundedCornerShape(18.dp)),
                  contentAlignment = Alignment.Center,
                ) {
                  if (logoBitmap != null) {
                    Image(
                      bitmap = logoBitmap,
                      contentDescription = "Institution logo preview",
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
                    )
                  } else {
                    Icon(
                      imageVector = Icons.Rounded.AddPhotoAlternate,
                      contentDescription = "No logo uploaded",
                      tint = glass.goldAccent,
                      modifier = Modifier.size(34.dp),
                    )
                  }
                }
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Text(
                    text =
                      if (logoPath.isNotBlank()) "Institution Logo Active"
                      else "Upload Campus Logo",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = glass.textPrimary,
                  )
                  Text(
                    text =
                      if (logoPath.isNotBlank()) "Logo saved — automatically shown in App Header & PDFs."
                      else "Select a clear School, Academy, or College emblem from your gallery.",
                    style = MaterialTheme.typography.bodySmall,
                    color = glass.textSecondary,
                  )
                }
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                GlassButton(
                  text = if (logoPath.isBlank()) "Upload Logo" else "Change Logo",
                  onClick = {
                    logoPickerLauncher.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                  },
                  leadingIcon = Icons.Rounded.AddPhotoAlternate,
                  modifier = Modifier.weight(1f).testTag("upload_institution_logo_button"),
                )
                if (logoPath.isNotBlank()) {
                  GlassOutlinedButton(
                    text = "Remove",
                    onClick = { logoPath = "" },
                    leadingIcon = Icons.Rounded.DeleteOutline,
                    accentColor = glass.dangerGlow,
                    modifier = Modifier.weight(1f).testTag("remove_institution_logo_button"),
                  )
                }
              }
            }
          }

          // Institution Registration Proforma
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = glass.cyanGlow,
            contentPadding = PaddingValues(16.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text = "Institution Category",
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
                onValueChange = {
                  name = it
                  localValidationError = null
                },
                label = "Full Institution Name *",
                leadingIcon = Icons.Rounded.School,
                modifier = Modifier.testTag("setup_inst_name_input"),
              )
              GlassTextField(
                value = principalName,
                onValueChange = {
                  principalName = it
                  localValidationError = null
                },
                label = "Principal / Director Name *",
                leadingIcon = Icons.Rounded.Person,
                modifier = Modifier.testTag("setup_inst_principal_input"),
              )
              GlassTextField(
                value = phone,
                onValueChange = {
                  phone = it
                  localValidationError = null
                },
                label = "Contact Phone Number *",
                leadingIcon = Icons.Rounded.Phone,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.testTag("setup_inst_phone_input"),
              )
              GlassTextField(
                value = address,
                onValueChange = {
                  address = it
                  localValidationError = null
                },
                label = "Complete Campus Address *",
                leadingIcon = Icons.Rounded.LocationOn,
                modifier = Modifier.testTag("setup_inst_address_input"),
              )
              GlassTextField(
                value = email,
                onValueChange = { email = it },
                label = "Official Email (Optional)",
                leadingIcon = Icons.Rounded.Email,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              )
              GlassTextField(
                value = sessionName,
                onValueChange = { sessionName = it },
                label = "Academic Session (e.g. 2026 - 2027)",
                leadingIcon = Icons.Rounded.CalendarMonth,
              )
              GlassTextField(
                value = motto,
                onValueChange = { motto = it },
                label = "Institution Motto / Tagline (Optional)",
                leadingIcon = Icons.Rounded.Star,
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
                        checkedThumbColor = Color.White,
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

          val errorText =
            localValidationError ?: (authState as? AuthOperationState.Error)?.message
          if (!errorText.isNullOrBlank()) {
            Text(errorText, color = glass.dangerGlow, style = MaterialTheme.typography.bodyMedium)
          }

          GlassButton(
            text =
              if (createNewMode || existingInstitution == null) "Save & Register Institution"
              else stringResource(R.string.save_changes),
            onClick = {
              when {
                name.trim().length < 3 ->
                  localValidationError = "Please enter the institution name (at least 3 characters)."
                principalName.trim().length < 2 ->
                  localValidationError = "Please enter the Principal / Director name."
                phone.trim().length < 6 ->
                  localValidationError = "Please enter a valid contact phone number."
                address.trim().length < 3 ->
                  localValidationError = "Please enter the complete campus address."
                else -> {
                  localValidationError = null
                  onSaveInstitution(
                    if (createNewMode) null else existingInstitution?.id,
                    name,
                    type,
                    motto,
                    email,
                    phone,
                    address,
                    sessionName,
                    enabledModules.ifEmpty { type.defaultModules },
                    principalName,
                    logoPath,
                  )
                }
              }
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
