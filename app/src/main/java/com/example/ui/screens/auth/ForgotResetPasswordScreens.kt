package com.example.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.GlassTopBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.AuthOperationState

@Composable
fun ForgotPasswordScreen(
  authState: AuthOperationState,
  onSendRecovery: (String) -> Unit,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  var email by remember { mutableStateOf("") }

  LiquidGlassBackground {
    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
      GlassTopBar(
        title = stringResource(R.string.forgot_password),
        subtitle = "Recover access to your EMS account",
        onBackClick = onBackClick,
      )

      Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
          modifier =
            Modifier.widthIn(max = 560.dp)
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .imePadding()
              .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = glass.cyanGlow,
            contentPadding = PaddingValues(18.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
              Text(
                text = "Enter your registered EMS email address to verify your identity and receive a recovery code.",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
              )

              GlassTextField(
                value = email,
                onValueChange = { email = it },
                label = "Registered Email",
                leadingIcon = Icons.Rounded.Email,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.testTag("forgot_email_input"),
              )

              if (authState is AuthOperationState.Error) {
                Text(authState.message, color = glass.dangerGlow, style = MaterialTheme.typography.bodyMedium)
              }

              GlassButton(
                text = stringResource(R.string.send_recovery_code),
                onClick = { onSendRecovery(email) },
                isLoading = authState is AuthOperationState.Loading,
                modifier = Modifier.fillMaxWidth().testTag("send_recovery_button"),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun ResetPasswordScreen(
  recoveryEmail: String,
  authState: AuthOperationState,
  onResetPassword: (code: String, newPassword: String, confirmPassword: String) -> Unit,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  var code by remember { mutableStateOf("482910") }
  var newPassword by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }

  LiquidGlassBackground {
    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
      GlassTopBar(
        title = stringResource(R.string.reset_password),
        subtitle = recoveryEmail.ifBlank { "Update your account credentials" },
        onBackClick = onBackClick,
      )

      Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
          modifier =
            Modifier.widthIn(max = 560.dp)
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .imePadding()
              .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = glass.emeraldGlow,
            contentPadding = PaddingValues(18.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
              if (authState is AuthOperationState.SuccessMessage) {
                Text(authState.message, color = glass.emeraldGlow, style = MaterialTheme.typography.bodyMedium)
              }

              GlassTextField(
                value = code,
                onValueChange = { code = it },
                label = "Verification Code",
                leadingIcon = Icons.Rounded.Key,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.testTag("reset_code_input"),
              )
              GlassTextField(
                value = newPassword,
                onValueChange = { newPassword = it },
                label = "New Password",
                leadingIcon = Icons.Rounded.Lock,
                isPassword = true,
                modifier = Modifier.testTag("reset_new_password_input"),
              )
              GlassTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirm New Password",
                leadingIcon = Icons.Rounded.Lock,
                isPassword = true,
                modifier = Modifier.testTag("reset_confirm_password_input"),
              )

              if (authState is AuthOperationState.Error) {
                Text(authState.message, color = glass.dangerGlow, style = MaterialTheme.typography.bodyMedium)
              }

              GlassButton(
                text = stringResource(R.string.reset_password),
                onClick = { onResetPassword(code, newPassword, confirmPassword) },
                isLoading = authState is AuthOperationState.Loading,
                modifier = Modifier.fillMaxWidth().testTag("reset_submit_button"),
              )
            }
          }
        }
      }
    }
  }
}
