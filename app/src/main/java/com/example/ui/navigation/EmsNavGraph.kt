package com.example.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.domain.model.EmsModule
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.screens.auth.ForgotPasswordScreen
import com.example.ui.screens.auth.InstitutionSelectionScreen
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.RegisterScreen
import com.example.ui.screens.auth.ResetPasswordScreen
import com.example.ui.screens.auth.SplashScreen
import com.example.ui.screens.auth.WelcomeScreen
import com.example.ui.screens.dashboard.MainAppShell
import com.example.ui.screens.dashboard.ModuleDetailScreen
import com.example.ui.screens.setup.InstitutionSetupScreen
import com.example.ui.screens.setup.ProfileSetupScreen
import com.example.ui.theme.EmsTheme
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.EmsMainViewModel
import com.example.ui.viewmodel.EmsModulesViewModel
import kotlinx.coroutines.launch

import com.example.domain.model.Institution
import com.example.domain.model.InstitutionType

@Composable
fun EmsRootApp(
  viewModel: EmsMainViewModel,
  modulesViewModel: EmsModulesViewModel,
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val opsState by modulesViewModel.opsState.collectAsStateWithLifecycle()
  val authState by viewModel.authOpState.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  var createNewInstitutionMode by remember { mutableStateOf(false) }
  var preselectedInstitutionType by remember { mutableStateOf(InstitutionType.SCHOOL) }
  var editingInstitution by remember { mutableStateOf<Institution?>(null) }
  var pinUnlocked by rememberSaveable { mutableStateOf(false) }

  EmsTheme(
    darkTheme = uiState.preferences.isDarkTheme,
    isRtl = uiState.preferences.language.isRtl,
  ) {
    if (uiState.preferences.isPinLockEnabled && uiState.currentUser != null && !pinUnlocked) {
      LocalPinLockOverlay(
        onVerifyPin = { pin -> viewModel.verifyLocalPin(pin) },
        onUnlocked = { pinUnlocked = true },
      )
    } else {
      NavHost(
        navController = navController,
        startDestination = EmsRoutes.SPLASH,
      ) {
        composable(EmsRoutes.SPLASH) {
          SplashScreen(
            isInitialized = uiState.isInitialized,
            hasCompletedOnboarding = uiState.preferences.hasCompletedOnboarding,
            hasInstitutions = uiState.institutions.isNotEmpty(),
            isAuthenticated = uiState.currentUser != null,
            onNavigateNext = { destination ->
              navController.navigate(destination) {
                popUpTo(EmsRoutes.SPLASH) { inclusive = true }
              }
            },
          )
        }

        composable(EmsRoutes.WELCOME) {
          WelcomeScreen(
            onGetStarted = {
              navController.navigate(EmsRoutes.INSTITUTION_SELECTION)
            },
            onSkip = {
              viewModel.markOnboardingCompleted()
              val next =
                if (uiState.institutions.isEmpty()) EmsRoutes.INSTITUTION_SELECTION
                else EmsRoutes.LOGIN
              navController.navigate(next) {
                popUpTo(EmsRoutes.WELCOME) { inclusive = true }
              }
            },
          )
        }

        composable(EmsRoutes.INSTITUTION_SELECTION) {
          InstitutionSelectionScreen(
            institutions = uiState.institutions,
            selectedInstitutionId = uiState.preferences.activeInstitutionId,
            onSelectInstitution = { inst ->
              viewModel.selectInstitution(inst.id)
              if (uiState.currentUser != null) {
                navController.popBackStack()
              } else {
                navController.navigate(EmsRoutes.LOGIN)
              }
            },
            onSelectInstitutionType = { type ->
              viewModel.selectInstitutionType(
                type = type,
                onExistingFound = {
                  if (uiState.currentUser != null) {
                    navController.popBackStack()
                  } else {
                    navController.navigate(EmsRoutes.LOGIN)
                  }
                },
                onNeedsRegistration = {
                  createNewInstitutionMode = true
                  preselectedInstitutionType = type
                  editingInstitution = null
                  viewModel.clearAuthMessage()
                  navController.navigate(EmsRoutes.INSTITUTION_SETUP)
                },
              )
            },
            onEditInstitution = { inst ->
              createNewInstitutionMode = false
              preselectedInstitutionType = inst.type
              editingInstitution = inst
              viewModel.selectInstitution(inst.id)
              viewModel.clearAuthMessage()
              navController.navigate(EmsRoutes.INSTITUTION_SETUP)
            },
            onDeleteInstitution = { inst ->
              viewModel.deleteInstitution(inst.id)
            },
            onOpenCustomSetup = { type ->
              createNewInstitutionMode = true
              preselectedInstitutionType = type
              editingInstitution = null
              viewModel.clearAuthMessage()
              navController.navigate(EmsRoutes.INSTITUTION_SETUP)
            },
            onBackClick =
              if (navController.previousBackStackEntry != null) {
                { navController.popBackStack() }
              } else null,
          )
        }

        composable(EmsRoutes.LOGIN) {
          LoginScreen(
            activeInstitution = uiState.activeInstitution,
            rememberedEmail = uiState.preferences.rememberedEmail,
            authState = authState,
            onLogin = { email, pass, remember ->
              viewModel.login(email, pass, remember) {
                pinUnlocked = true
                navController.navigate(EmsRoutes.MAIN_HOME) {
                  popUpTo(EmsRoutes.LOGIN) { inclusive = true }
                }
              }
            },
            onForgotPassword = {
              viewModel.clearAuthMessage()
              navController.navigate(EmsRoutes.FORGOT_PASSWORD)
            },
            onSignUp = {
              viewModel.clearAuthMessage()
              navController.navigate(EmsRoutes.REGISTER)
            },
            onSwitchInstitution = {
              navController.navigate(EmsRoutes.INSTITUTION_SELECTION)
            },
          )
        }

        composable(EmsRoutes.REGISTER) {
          RegisterScreen(
            institutions = uiState.institutions,
            selectedInstitutionId = uiState.preferences.activeInstitutionId,
            authState = authState,
            onRegister = { fullName, email, phone, password, confirmPassword, role, instId ->
              viewModel.register(fullName, email, phone, password, confirmPassword, role, instId) { needsProfile ->
                pinUnlocked = true
                val nextRoute = if (needsProfile) EmsRoutes.PROFILE_SETUP else EmsRoutes.MAIN_HOME
                navController.navigate(nextRoute) {
                  popUpTo(EmsRoutes.LOGIN) { inclusive = true }
                }
              }
            },
            onOpenInstitutionSetup = {
              createNewInstitutionMode = true
              preselectedInstitutionType = InstitutionType.SCHOOL
              editingInstitution = null
              viewModel.clearAuthMessage()
              navController.navigate(EmsRoutes.INSTITUTION_SETUP)
            },
            onNavigateToLogin = { navController.navigate(EmsRoutes.LOGIN) },
            onBackClick = { navController.popBackStack() },
          )
        }

        composable(EmsRoutes.FORGOT_PASSWORD) {
          ForgotPasswordScreen(
            authState = authState,
            onSendRecovery = { email ->
              viewModel.requestPasswordRecovery(email) {
                navController.navigate(EmsRoutes.RESET_PASSWORD)
              }
            },
            onBackClick = { navController.popBackStack() },
          )
        }

        composable(EmsRoutes.RESET_PASSWORD) {
          ResetPasswordScreen(
            recoveryEmail = uiState.recoveryEmail,
            authState = authState,
            onResetPassword = { code, newPass, confirmPass ->
              viewModel.resetPassword(code, newPass, confirmPass) {
                navController.navigate(EmsRoutes.LOGIN) {
                  popUpTo(EmsRoutes.FORGOT_PASSWORD) { inclusive = true }
                }
              }
            },
            onBackClick = { navController.popBackStack() },
          )
        }

        composable(EmsRoutes.INSTITUTION_SETUP) {
          InstitutionSetupScreen(
            existingInstitution = editingInstitution ?: uiState.activeInstitution,
            createNewMode = createNewInstitutionMode,
            preselectedType = preselectedInstitutionType,
            authState = authState,
            onSaveInstitution = { id, name, type, motto, email, phone, address, session, modules, principal, logo ->
              viewModel.saveInstitutionSetup(
                institutionId = id,
                name = name,
                type = type,
                motto = motto,
                email = email,
                phone = phone,
                address = address,
                sessionName = session,
                enabledModules = modules,
                principalName = principal,
                logoPath = logo,
              ) {
                val wasCreating = createNewInstitutionMode
                createNewInstitutionMode = false
                editingInstitution = null
                if (uiState.currentUser != null) {
                  navController.popBackStack()
                } else if (wasCreating) {
                  navController.navigate(EmsRoutes.REGISTER) {
                    popUpTo(EmsRoutes.INSTITUTION_SELECTION) { inclusive = false }
                  }
                } else {
                  navController.navigate(EmsRoutes.LOGIN) {
                    popUpTo(EmsRoutes.INSTITUTION_SELECTION) { inclusive = false }
                  }
                }
              }
            },
            onBackClick = {
              createNewInstitutionMode = false
              editingInstitution = null
              navController.popBackStack()
            },
          )
        }

        composable(EmsRoutes.PROFILE_SETUP) {
          ProfileSetupScreen(
            user = uiState.currentUser,
            isDarkTheme = uiState.preferences.isDarkTheme,
            currentLanguage = uiState.preferences.language,
            authState = authState,
            onThemeChange = viewModel::setDarkTheme,
            onLanguageChange = viewModel::setLanguage,
            onSaveProfile = { name, phone, qual ->
              viewModel.saveProfileSetup(name, phone, qual) {
                if (navController.previousBackStackEntry?.destination?.route == EmsRoutes.MAIN_HOME) {
                  navController.popBackStack()
                } else {
                  navController.navigate(EmsRoutes.MAIN_HOME) {
                    popUpTo(EmsRoutes.PROFILE_SETUP) { inclusive = true }
                  }
                }
              }
            },
            onBackClick = {
              if (navController.previousBackStackEntry != null) {
                navController.popBackStack()
              } else {
                navController.navigate(EmsRoutes.MAIN_HOME)
              }
            },
          )
        }

        composable(EmsRoutes.MAIN_HOME) {
          MainAppShell(
            uiState = uiState,
            opsState = opsState,
            mainViewModel = viewModel,
            onSwitchRole = viewModel::switchRole,
            onOpenModule = { module ->
              navController.navigate(EmsRoutes.moduleWorkspace(module.name))
            },
            onOpenInstitutionSetup = {
              createNewInstitutionMode = false
              editingInstitution = uiState.activeInstitution
              viewModel.clearAuthMessage()
              navController.navigate(EmsRoutes.INSTITUTION_SETUP)
            },
            onOpenProfileSetup = {
              viewModel.clearAuthMessage()
              navController.navigate(EmsRoutes.PROFILE_SETUP)
            },
            onSwitchInstitution = {
              navController.navigate(EmsRoutes.INSTITUTION_SELECTION)
            },
            onThemeChange = viewModel::setDarkTheme,
            onLanguageChange = viewModel::setLanguage,
            onMarkNoticeRead = viewModel::markNoticeRead,
            onLogout = {
              pinUnlocked = false
              viewModel.logout {
                navController.navigate(EmsRoutes.LOGIN) {
                  popUpTo(EmsRoutes.MAIN_HOME) { inclusive = true }
                }
              }
            },
          )
        }

        composable(
          route = EmsRoutes.MODULE_WORKSPACE,
          arguments = listOf(navArgument("moduleName") { type = NavType.StringType }),
        ) { entry ->
          val modName = entry.arguments?.getString("moduleName").orEmpty()
          val module = EmsModule.fromNameOrNull(modName) ?: EmsModule.STUDENTS
          ModuleDetailScreen(
            module = module,
            uiState = uiState,
            opsState = opsState,
            mainViewModel = viewModel,
            modulesViewModel = modulesViewModel,
            onBackClick = { navController.popBackStack() },
          )
        }
      }
    }
  }
}

@Composable
private fun LocalPinLockOverlay(
  onVerifyPin: suspend (String) -> Boolean,
  onUnlocked: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val scope = rememberCoroutineScope()
  var pin by remember { mutableStateOf("") }
  var error by remember { mutableStateOf<String?>(null) }

  LiquidGlassBackground(intenseWaves = true) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .imePadding()
          .verticalScroll(rememberScrollState())
          .padding(24.dp),
      contentAlignment = Alignment.Center,
    ) {
      GlassCard(
        modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
        glowColor = glass.cyanGlow,
        contentPadding = PaddingValues(20.dp),
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = glass.goldAccent, modifier = Modifier.size(44.dp))
          Text("EMS Keystore Lock", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary, textAlign = TextAlign.Center)
          Text("Enter your 4-6 digit offline security PIN", style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary, textAlign = TextAlign.Center)
          GlassTextField(
            value = pin,
            onValueChange = { pin = it.filter(Char::isDigit).take(6) },
            label = "Security PIN",
            isPassword = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
          )
          if (error != null) {
            Text(error!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
          }
          GlassButton(
            text = "Unlock EMS",
            onClick = {
              scope.launch {
                if (onVerifyPin(pin)) {
                  onUnlocked()
                } else {
                  error = "Incorrect PIN. Try again."
                }
              }
            },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}
