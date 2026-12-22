package com.example.ui.screens.auth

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.EmsRole
import com.example.domain.model.Institution
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTabBar
import com.example.ui.components.GlassTextField
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.AuthOperationState

import androidx.compose.material.icons.rounded.AddBusiness
import com.example.ui.components.GlassOutlinedButton

@Composable
fun RegisterScreen(
  institutions: List<Institution>,
  selectedInstitutionId: String,
  authState: AuthOperationState,
  onRegister: (
    fullName: String,
    email: String,
    phone: String,
    password: String,
    confirmPassword: String,
    role: EmsRole,
    institutionId: String,
  ) -> Unit,
  onOpenInstitutionSetup: () -> Unit = {},
  onNavigateToLogin: () -> Unit,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  var fullName by remember { mutableStateOf("") }
  var email by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }
  var selectedRole by remember { mutableStateOf(EmsRole.INSTITUTION_ADMIN) }
  var selectedInst by remember(selectedInstitutionId, institutions) {
    mutableStateOf(
      selectedInstitutionId.takeIf { id -> institutions.any { it.id == id } }
        ?: institutions.firstOrNull()?.id
        ?: ""
    )
  }

  LiquidGlassBackground {
    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
      GlassTopBar(
        title = stringResource(R.string.register_title),
        subtitle = "Create a role-isolated EMS account",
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
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = glass.cyanGlow,
            contentPadding = PaddingValues(18.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              Text(
                text = "Select Institution",
                style = MaterialTheme.typography.labelLarge,
                color = glass.cyanGlow,
              )
              if (institutions.isNotEmpty()) {
                val active = institutions.firstOrNull { it.id == selectedInst } ?: institutions.first()
                GlassTabBar(
                  items = institutions,
                  selectedItem = active,
                  labelFor = { it.name },
                  onSelect = { selectedInst = it.id },
                )
              } else {
                Text(
                  text = "No institution registered yet. Please add your School, Academy, or College first.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = glass.goldAccent,
                )
                GlassOutlinedButton(
                  text = "Register Institution First",
                  onClick = onOpenInstitutionSetup,
                  leadingIcon = Icons.Rounded.AddBusiness,
                  accentColor = glass.goldAccent,
                  modifier = Modifier.fillMaxWidth(),
                )
              }

              Text(
                text = "Select User Role",
                style = MaterialTheme.typography.labelLarge,
                color = glass.goldAccent,
              )
              GlassTabBar(
                items = EmsRole.entries,
                selectedItem = selectedRole,
                labelFor = { it.title },
                onSelect = { selectedRole = it },
                activeColor = glass.goldAccent,
              )

              GlassTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = "Full Name",
                leadingIcon = Icons.Rounded.Person,
                modifier = Modifier.testTag("register_name_input"),
              )
              GlassTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email Address",
                leadingIcon = Icons.Rounded.Email,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.testTag("register_email_input"),
              )
              GlassTextField(
                value = phone,
                onValueChange = { phone = it },
                label = "Phone Number",
                leadingIcon = Icons.Rounded.Phone,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.testTag("register_phone_input"),
              )
              GlassTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password (min 6 chars)",
                leadingIcon = Icons.Rounded.Lock,
                isPassword = true,
                modifier = Modifier.testTag("register_password_input"),
              )
              GlassTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirm Password",
                leadingIcon = Icons.Rounded.Lock,
                isPassword = true,
                modifier = Modifier.testTag("register_confirm_input"),
              )

              if (authState is AuthOperationState.Error) {
                Text(
                  text = authState.message,
                  style = MaterialTheme.typography.bodyMedium,
                  color = glass.dangerGlow,
                )
              }

              GlassButton(
                text = stringResource(R.string.sign_up),
                onClick = {
                  onRegister(fullName, email, phone, password, confirmPassword, selectedRole, selectedInst)
                },
                isLoading = authState is AuthOperationState.Loading,
                modifier = Modifier.fillMaxWidth().testTag("register_submit_button"),
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.have_account),
              style = MaterialTheme.typography.bodyMedium,
              color = glass.textSecondary,
            )
            TextButton(onClick = onNavigateToLogin) {
              Text(
                text = stringResource(R.string.login),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = glass.cyanGlow,
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))
        }
      }
    }
  }
}
