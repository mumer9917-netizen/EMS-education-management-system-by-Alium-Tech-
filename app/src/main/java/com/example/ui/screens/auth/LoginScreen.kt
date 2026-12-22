package com.example.ui.screens.auth

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.EmsRole
import com.example.domain.model.Institution
import com.example.ui.components.EmsBrandEmblem
import com.example.ui.components.GlassBottomSheet
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTextField
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.AuthOperationState

@Composable
fun LoginScreen(
  activeInstitution: Institution?,
  rememberedEmail: String,
  authState: AuthOperationState,
  onLogin: (email: String, password: String, rememberMe: Boolean) -> Unit,
  onQuickRoleLogin: (EmsRole) -> Unit,
  onForgotPassword: () -> Unit,
  onSignUp: () -> Unit,
  onSwitchInstitution: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  var email by remember(rememberedEmail) {
    mutableStateOf(rememberedEmail.ifBlank { "admin@ems.edu" })
  }
  var password by remember { mutableStateOf("ems12345") }
  var rememberMe by remember { mutableStateOf(true) }
  var showRoleSheet by remember { mutableStateOf(false) }

  LiquidGlassBackground(intenseWaves = true) {
    Box(
      modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier =
          Modifier.widthIn(max = 560.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        EmsBrandEmblem(modifier = Modifier.size(86.dp))

        Text(
          text = "EMS",
          style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
          color = glass.textPrimary,
        )
        Text(
          text = activeInstitution?.name ?: stringResource(R.string.ems_full_title),
          style = MaterialTheme.typography.bodyMedium,
          color = glass.goldAccent,
          textAlign = TextAlign.Center,
        )

        TextButton(onClick = onSwitchInstitution, modifier = Modifier.testTag("switch_inst_btn")) {
          Text(
            text = "Institution: ${activeInstitution?.type?.displayName ?: "School"} (Change)",
            color = glass.cyanGlow,
            style = MaterialTheme.typography.labelLarge,
          )
        }

        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          glowColor = glass.cyanGlow,
          contentPadding = PaddingValues(18.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
              text = stringResource(R.string.login_title),
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
              color = glass.textPrimary,
              modifier = Modifier.fillMaxWidth(),
              textAlign = TextAlign.Center,
            )

            GlassTextField(
              value = email,
              onValueChange = { email = it },
              label = stringResource(R.string.email_or_username),
              leadingIcon = Icons.Rounded.Person,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
              modifier = Modifier.testTag("login_email_input"),
            )

            GlassTextField(
              value = password,
              onValueChange = { password = it },
              label = stringResource(R.string.password),
              leadingIcon = Icons.Rounded.Lock,
              isPassword = true,
              modifier = Modifier.testTag("login_password_input"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                  checked = rememberMe,
                  onCheckedChange = { rememberMe = it },
                  colors =
                    CheckboxDefaults.colors(
                      checkedColor = glass.cyanGlow,
                      uncheckedColor = glass.textSecondary,
                    ),
                )
                Text(
                  text = stringResource(R.string.remember_me),
                  style = MaterialTheme.typography.bodyMedium,
                  color = glass.textPrimary,
                )
              }
              TextButton(
                onClick = onForgotPassword,
                modifier = Modifier.testTag("forgot_password_button"),
              ) {
                Text(
                  text = stringResource(R.string.forgot_password),
                  style = MaterialTheme.typography.labelMedium,
                  color = glass.cyanGlow,
                )
              }
            }

            if (authState is AuthOperationState.Error) {
              Text(
                text = authState.message,
                style = MaterialTheme.typography.bodyMedium,
                color = glass.dangerGlow,
              )
            } else if (authState is AuthOperationState.SuccessMessage) {
              Text(
                text = authState.message,
                style = MaterialTheme.typography.bodyMedium,
                color = glass.emeraldGlow,
              )
            }

            GlassButton(
              text = stringResource(R.string.login),
              onClick = { onLogin(email, password, rememberMe) },
              isLoading = authState is AuthOperationState.Loading,
              modifier = Modifier.fillMaxWidth().testTag("login_submit_button"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              HorizontalDivider(modifier = Modifier.weight(1f), color = glass.glassBorderTop.copy(alpha = 0.25f))
              Text("OFFLINE ACCESS", style = MaterialTheme.typography.labelMedium, color = glass.textSecondary)
              HorizontalDivider(modifier = Modifier.weight(1f), color = glass.glassBorderTop.copy(alpha = 0.25f))
            }

            GlassOutlinedButton(
              text = "Choose Local Role Profile (10 Roles)",
              onClick = { showRoleSheet = true },
              leadingIcon = Icons.Rounded.AdminPanelSettings,
              accentColor = glass.cyanGlow,
              modifier = Modifier.fillMaxWidth().testTag("choose_local_role_button"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              androidx.compose.material3.Icon(
                imageVector = Icons.Rounded.OfflinePin,
                contentDescription = null,
                tint = glass.emeraldGlow,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.size(6.dp))
              Text(
                text = "100% Offline • Encrypted Local SQLite + Android Keystore",
                style = MaterialTheme.typography.labelSmall,
                color = glass.emeraldGlow,
              )
            }
          }
        }

        Text(
          text = "Instant Role Access (Offline Accounts)",
          style = MaterialTheme.typography.labelMedium,
          color = glass.textSecondary,
        )

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(
            EmsRole.INSTITUTION_ADMIN,
            EmsRole.PRINCIPAL,
            EmsRole.TEACHER,
            EmsRole.STUDENT,
            EmsRole.PARENT,
            EmsRole.ACCOUNTANT,
          ).forEach { role ->
            FilterChip(
              selected = false,
              onClick = { onQuickRoleLogin(role) },
              label = { Text(role.shortTag) },
              colors =
                FilterChipDefaults.filterChipColors(
                  containerColor = glass.glassSurface,
                  labelColor = glass.textPrimary,
                ),
              modifier = Modifier.testTag("quick_role_${role.name.lowercase()}"),
            )
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Text(
            text = stringResource(R.string.no_account),
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textSecondary,
          )
          TextButton(
            onClick = onSignUp,
            modifier = Modifier.testTag("go_to_register_button"),
          ) {
            Text(
              text = stringResource(R.string.sign_up),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = glass.cyanGlow,
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
      }
    }

    if (showRoleSheet) {
      GlassBottomSheet(
        onDismissRequest = { showRoleSheet = false },
        title = "Choose Local EMS Role",
      ) {
        Text(
          text = "100% Offline SQLite Workspace — Pick any role profile stored on this device:",
          style = MaterialTheme.typography.bodyMedium,
          color = glass.textSecondary,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          EmsRole.entries.chunked(2).forEach { pair ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              pair.forEach { role ->
                GlassOutlinedButton(
                  text = role.shortTag,
                  onClick = {
                    showRoleSheet = false
                    onQuickRoleLogin(role)
                  },
                  accentColor = glass.cyanGlow,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }
    }
  }
}
