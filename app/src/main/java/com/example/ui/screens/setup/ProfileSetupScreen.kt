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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.EmsUser
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTabBar
import com.example.ui.components.GlassTextField
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.AuthOperationState

@Composable
fun ProfileSetupScreen(
  user: EmsUser?,
  isDarkTheme: Boolean,
  currentLanguage: AppLanguage,
  authState: AuthOperationState,
  onThemeChange: (Boolean) -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
  onSaveProfile: (fullName: String, phone: String, qualificationOrGrade: String) -> Unit,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  var fullName by remember(user) { mutableStateOf(user?.fullName ?: "") }
  var phone by remember(user) { mutableStateOf(user?.phone ?: "") }
  var qualification by remember(user) { mutableStateOf(user?.qualificationOrGrade ?: "") }

  LiquidGlassBackground {
    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
      GlassTopBar(
        title = stringResource(R.string.profile_setup),
        subtitle = user?.role?.title ?: "Personalize your account",
        onBackClick = onBackClick,
      )

      Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
          modifier =
            Modifier.widthIn(max = 560.dp)
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .imePadding()
              .padding(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = glass.cyanGlow,
            contentPadding = PaddingValues(18.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text = "Personal Information",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = glass.cyanGlow,
              )

              GlassTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = "Full Name",
                leadingIcon = Icons.Rounded.Person,
                modifier = Modifier.testTag("profile_name_input"),
              )
              GlassTextField(
                value = phone,
                onValueChange = { phone = it },
                label = "Phone Number",
                leadingIcon = Icons.Rounded.Phone,
              )
              GlassTextField(
                value = qualification,
                onValueChange = { qualification = it },
                label = "Qualification / Department / Class",
                leadingIcon = Icons.Rounded.Badge,
              )
            }
          }

          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = glass.goldAccent,
            contentPadding = PaddingValues(18.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text = "Theme & Localization",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = glass.goldAccent,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                  Text(
                    text = stringResource(R.string.app_theme),
                    style = MaterialTheme.typography.bodyLarge,
                    color = glass.textPrimary,
                  )
                  Text(
                    text = if (isDarkTheme) stringResource(R.string.dark_mode) else stringResource(R.string.light_mode),
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary,
                  )
                }
                Switch(
                  checked = isDarkTheme,
                  onCheckedChange = onThemeChange,
                  colors =
                    SwitchDefaults.colors(
                      checkedThumbColor = Color.White,
                      checkedTrackColor = glass.cyanGlow,
                    ),
                )
              }

              Text(
                text = stringResource(R.string.language),
                style = MaterialTheme.typography.bodyLarge,
                color = glass.textPrimary,
              )
              GlassTabBar(
                items = AppLanguage.entries,
                selectedItem = currentLanguage,
                labelFor = { it.displayLabel },
                onSelect = onLanguageChange,
                activeColor = glass.goldAccent,
              )
            }
          }

          if (authState is AuthOperationState.Error) {
            Text(authState.message, color = glass.dangerGlow, style = MaterialTheme.typography.bodyMedium)
          }

          GlassButton(
            text = stringResource(R.string.save_changes),
            onClick = { onSaveProfile(fullName, phone, qualification) },
            isLoading = authState is AuthOperationState.Loading,
            modifier = Modifier.fillMaxWidth().testTag("save_profile_button"),
          )

          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}
