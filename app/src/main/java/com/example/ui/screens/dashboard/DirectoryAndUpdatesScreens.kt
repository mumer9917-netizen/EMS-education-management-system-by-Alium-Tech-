package com.example.ui.screens.dashboard

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.EmsRole
import com.example.ui.components.EmsBrandEmblem
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassSearchBar
import com.example.ui.components.GlassTabBar
import com.example.ui.components.GlassTextField
import com.example.ui.theme.EmsColors
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.EmsMainViewModel
import com.example.ui.viewmodel.EmsWorkspaceUiState
import com.example.util.BackupRestoreManager
import kotlinx.coroutines.launch

private enum class DirectoryTab(val label: String) {
  STUDENTS("Students"),
  TEACHERS("Teachers"),
  CLASSES("Classes"),
  COURSES("Courses"),
}

@Composable
fun DirectoryWorkspaceScreen(uiState: EmsWorkspaceUiState) {
  val glass = EmsThemeTokens.glass
  var selectedTab by remember { mutableStateOf(DirectoryTab.STUDENTS) }
  var query by remember { mutableStateOf("") }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      GlassSearchBar(
        query = query,
        onQueryChange = { query = it },
        placeholder = "Search ${selectedTab.label.lowercase()}...",
        modifier = Modifier.testTag("directory_search_bar"),
      )

      GlassTabBar(
        items = DirectoryTab.entries,
        selectedItem = selectedTab,
        labelFor = { it.label },
        onSelect = { selectedTab = it },
      )

      LazyColumn(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
      ) {
        when (selectedTab) {
          DirectoryTab.STUDENTS -> {
            val filtered =
              uiState.students.filter {
                query.isBlank() ||
                  it.fullName.contains(query, ignoreCase = true) ||
                  it.rollNumber.contains(query, ignoreCase = true) ||
                  it.className.contains(query, ignoreCase = true)
              }
            if (filtered.isEmpty()) {
              item { EmptyDirectoryCard("No students match \"$query\"") }
            } else {
              items(filtered, key = { it.id }) { s ->
                GlassCard(
                  modifier = Modifier.fillMaxWidth(),
                  glowColor = glass.cyanGlow.copy(alpha = 0.4f),
                  contentPadding = PaddingValues(14.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    InitialsAvatar(s.fullName, glass.cyanGlow)
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        s.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = "${s.rollNumber} • ${s.className}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                      Text(
                        text = "${s.attendanceRate}% Att.",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = glass.emeraldGlow,
                      )
                      Text(
                        text = "Score ${s.overallScore}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.goldAccent,
                      )
                    }
                  }
                }
              }
            }
          }

          DirectoryTab.TEACHERS -> {
            val filtered =
              uiState.teachers.filter {
                query.isBlank() ||
                  it.fullName.contains(query, ignoreCase = true) ||
                  it.department.contains(query, ignoreCase = true)
              }
            if (filtered.isEmpty()) {
              item { EmptyDirectoryCard("No teachers match \"$query\"") }
            } else {
              items(filtered, key = { it.id }) { t ->
                GlassCard(
                  modifier = Modifier.fillMaxWidth(),
                  glowColor = glass.emeraldGlow.copy(alpha = 0.4f),
                  contentPadding = PaddingValues(14.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                  ) {
                    InitialsAvatar(t.fullName, glass.emeraldGlow)
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        t.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        color = glass.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = "${t.employeeCode} • ${t.department}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      Text(
                        text = t.qualification,
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.cyanGlow,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                }
              }
            }
          }

          DirectoryTab.CLASSES -> {
            val filtered =
              uiState.classes.filter {
                query.isBlank() || it.name.contains(query, ignoreCase = true)
              }
            if (filtered.isEmpty()) {
              item { EmptyDirectoryCard("No classes added yet.") }
            } else {
              items(filtered, key = { it.id }) { c ->
                GlassCard(
                  modifier = Modifier.fillMaxWidth(),
                  glowColor = glass.violetGlow.copy(alpha = 0.4f),
                  contentPadding = PaddingValues(14.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column {
                      Text(c.name, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                      Text(c.sectionName, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
                    }
                    Text(
                      text = "Cap: ${c.capacity}",
                      style = MaterialTheme.typography.labelMedium,
                      color = glass.goldAccent,
                    )
                  }
                }
              }
            }
          }

          DirectoryTab.COURSES -> {
            val filtered =
              uiState.courses.filter {
                query.isBlank() ||
                  it.title.contains(query, ignoreCase = true) ||
                  it.code.contains(query, ignoreCase = true)
              }
            if (filtered.isEmpty()) {
              item { EmptyDirectoryCard("No courses added yet.") }
            } else {
              items(filtered, key = { it.id }) { crs ->
                GlassCard(
                  modifier = Modifier.fillMaxWidth(),
                  glowColor = glass.goldAccent.copy(alpha = 0.4f),
                  contentPadding = PaddingValues(14.dp),
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(crs.title, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                      Text(
                        text = "${crs.code} • ${crs.department}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary,
                      )
                    }
                    Text(
                      text = "${crs.credits} Cr",
                      style = MaterialTheme.typography.labelMedium,
                      color = glass.cyanGlow,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun UpdatesWorkspaceScreen(
  uiState: EmsWorkspaceUiState,
  onMarkNoticeRead: (String) -> Unit,
) {
  val glass = EmsThemeTokens.glass
  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      item {
        Text(
          text = "Offline Announcements & Updates",
          style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
          color = glass.textPrimary,
        )
      }
      if (uiState.notices.isEmpty()) {
        item { EmptyDirectoryCard("No announcements or updates posted yet.") }
      } else {
        items(uiState.notices, key = { it.id }) { notice ->
          val accent = Color(notice.accentHex)
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = accent.copy(alpha = if (notice.isRead) 0.25f else 0.65f),
            contentPadding = PaddingValues(14.dp),
            onClick = { onMarkNoticeRead(notice.id) },
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(accent))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = notice.title,
                  style = MaterialTheme.typography.titleMedium,
                  color = glass.textPrimary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "${notice.category} • ${notice.dateLabel}",
                  style = MaterialTheme.typography.bodyMedium,
                  color = glass.textSecondary,
                )
              }
              if (notice.isRead) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = "Read",
                  tint = glass.emeraldGlow,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun SettingsMoreScreen(
  uiState: EmsWorkspaceUiState,
  mainViewModel: EmsMainViewModel,
  onThemeChange: (Boolean) -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
  onOpenInstitutionSetup: () -> Unit,
  onOpenProfileSetup: () -> Unit,
  onSwitchInstitution: () -> Unit,
  onLogout: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val user = uiState.currentUser
  val backupManager = remember(mainViewModel) { BackupRestoreManager(mainViewModel.getDatabase()) }

  var statusBanner by remember { mutableStateOf<String?>(null) }
  var isStatusError by remember { mutableStateOf(false) }
  var showPermissionsDialog by remember { mutableStateOf(false) }
  var showPrivacyDialog by remember { mutableStateOf(false) }
  var showAboutDialog by remember { mutableStateOf(false) }

  val backupExportLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
      if (uri != null) {
        scope.launch {
          backupManager.exportBackupToUri(context, uri)
            .onSuccess {
              isStatusError = false
              statusBanner = it
            }
            .onFailure {
              isStatusError = true
              statusBanner = it.message ?: "Backup failed."
            }
        }
      }
    }

  val backupRestoreLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        scope.launch {
          backupManager.restoreBackupFromUri(context, uri)
            .onSuccess {
              isStatusError = false
              statusBanner = it
            }
            .onFailure {
              isStatusError = true
              statusBanner = it.message ?: "Restore failed."
            }
        }
      }
    }

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 640.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (!statusBanner.isNullOrBlank()) {
        val tone = if (isStatusError) EmsColors.CoralRed else glass.emeraldGlow
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          glowColor = tone,
          contentPadding = PaddingValues(12.dp),
          onClick = { statusBanner = null },
        ) {
          Text(text = statusBanner!!, color = glass.textPrimary, style = MaterialTheme.typography.bodyMedium)
        }
      }

      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = glass.cyanGlow,
        contentPadding = PaddingValues(16.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          val displayName =
            user?.fullName
              ?: uiState.activeInstitution?.principalName?.ifBlank { "Administrator" }
              ?: "Administrator"
          InitialsAvatar(displayName, glass.goldAccent)
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = displayName,
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = glass.textPrimary,
            )
            Text(
              text = "${user?.role?.title ?: "Admin"} • ${user?.email ?: uiState.activeInstitution?.name ?: ""}",
              style = MaterialTheme.typography.bodyMedium,
              color = glass.textSecondary,
            )
          }
        }
      }

      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = glass.goldAccent.copy(alpha = 0.5f),
        contentPadding = PaddingValues(16.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text(stringResource(R.string.app_theme), style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
              Text(
                text = if (uiState.preferences.isDarkTheme) stringResource(R.string.dark_mode) else stringResource(R.string.light_mode),
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
              )
            }
            Switch(
              checked = uiState.preferences.isDarkTheme,
              onCheckedChange = onThemeChange,
              colors = SwitchDefaults.colors(checkedTrackColor = glass.cyanGlow),
              modifier = Modifier.testTag("settings_theme_switch"),
            )
          }

          HorizontalDivider(color = glass.glassBorderTop.copy(alpha = 0.2f))

          Text(stringResource(R.string.language), style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
          GlassTabBar(
            items = AppLanguage.entries,
            selectedItem = uiState.preferences.language,
            labelFor = { it.displayLabel },
            onSelect = onLanguageChange,
            activeColor = glass.goldAccent,
          )
        }
      }

      GlassOutlinedButton(
        text = stringResource(R.string.profile_setup),
        onClick = onOpenProfileSetup,
        leadingIcon = Icons.Rounded.Person,
        accentColor = glass.cyanGlow,
        modifier = Modifier.fillMaxWidth(),
      )

      GlassOutlinedButton(
        text = stringResource(R.string.institution_setup),
        onClick = onOpenInstitutionSetup,
        leadingIcon = Icons.Rounded.School,
        accentColor = glass.goldAccent,
        modifier = Modifier.fillMaxWidth(),
      )

      GlassOutlinedButton(
        text = "Switch Institution (${uiState.activeInstitution?.type?.displayName ?: "School"})",
        onClick = onSwitchInstitution,
        leadingIcon = Icons.Rounded.AccountBalance,
        accentColor = glass.violetGlow,
        modifier = Modifier.fillMaxWidth(),
      )

      GlassOutlinedButton(
        text = "PIN Lock & Security (${if (uiState.preferences.isPinLockEnabled) "On" else "Off"})",
        onClick = { showPrivacyDialog = true },
        leadingIcon = Icons.Rounded.Lock,
        accentColor = glass.emeraldGlow,
        modifier = Modifier.fillMaxWidth().testTag("privacy_security_button"),
      )

      GlassOutlinedButton(
        text = "Role Permissions (${user?.role?.permissions?.size ?: 0})",
        onClick = { showPermissionsDialog = true },
        leadingIcon = Icons.Rounded.Security,
        accentColor = glass.cyanGlow,
        modifier = Modifier.fillMaxWidth(),
      )

      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = glass.emeraldGlow.copy(alpha = 0.45f),
        contentPadding = PaddingValues(14.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = glass.emeraldGlow)
            Text(
              text = "Offline Backup & Restore (SAF)",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = glass.textPrimary,
            )
          }
          Text(
            text = "100% On-Device Storage • SHA-256 Verified JSON Backup • Works in Airplane Mode",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textSecondary,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassOutlinedButton(
              text = "Export Backup",
              onClick = { backupExportLauncher.launch("EMS_Offline_Backup.json") },
              leadingIcon = Icons.Rounded.Backup,
              accentColor = glass.cyanGlow,
              modifier = Modifier.weight(1f).testTag("export_backup_button"),
            )
            GlassOutlinedButton(
              text = "Restore",
              onClick = { backupRestoreLauncher.launch(arrayOf("application/json", "*/*")) },
              leadingIcon = Icons.Rounded.Restore,
              accentColor = glass.goldAccent,
              modifier = Modifier.weight(1f).testTag("restore_backup_button"),
            )
          }
        }
      }

      GlassOutlinedButton(
        text = "About EMS • Alium Tech",
        onClick = { showAboutDialog = true },
        leadingIcon = Icons.Rounded.Info,
        accentColor = glass.goldAccent,
        modifier = Modifier.fillMaxWidth().testTag("about_ems_button"),
      )

      GlassButton(
        text = stringResource(R.string.logout),
        onClick = onLogout,
        leadingIcon = Icons.Rounded.Logout,
        gradientColors = listOf(EmsColors.CoralRed, Color(0xFFB71C1C)),
        modifier = Modifier.fillMaxWidth().testTag("logout_button"),
      )

      Spacer(modifier = Modifier.height(16.dp))
    }
  }

  if (showPermissionsDialog) {
    val activeRole = user?.role ?: EmsRole.INSTITUTION_ADMIN
    GlassDialog(
      onDismissRequest = { showPermissionsDialog = false },
      title = "${activeRole.title} Permissions",
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().height(260.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        activeRole.permissions.forEach { perm ->
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.AdminPanelSettings,
              contentDescription = null,
              tint = glass.emeraldGlow,
              modifier = Modifier.size(18.dp),
            )
            Text(perm.title, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
          }
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
      GlassButton(
        text = "Close",
        onClick = { showPermissionsDialog = false },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }

  if (showPrivacyDialog) {
    var currentPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var dialogMsg by remember { mutableStateOf<String?>(null) }

    GlassDialog(
      onDismissRequest = { showPrivacyDialog = false },
      title = "Privacy & Local Security",
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (dialogMsg != null) {
          Text(dialogMsg!!, color = glass.goldAccent, style = MaterialTheme.typography.bodySmall)
        }
        Text("Android Keystore App PIN Lock (4-6 digits)", color = glass.cyanGlow, style = MaterialTheme.typography.labelLarge)
        GlassTextField(
          value = newPin,
          onValueChange = { newPin = it.filter(Char::isDigit).take(6) },
          label = "New 4-6 Digit PIN (blank disables)",
          leadingIcon = Icons.Rounded.Pin,
          isPassword = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        )
        GlassOutlinedButton(
          text = if (newPin.isBlank()) "Disable PIN Lock" else "Save PIN Lock",
          onClick = {
            mainViewModel.setLocalPinLock(newPin.ifBlank { null }) { res ->
              res.onSuccess { dialogMsg = if (newPin.isBlank()) "PIN lock disabled." else "PIN encrypted in Android Keystore." }
                .onFailure { dialogMsg = it.message }
            }
          },
          accentColor = glass.emeraldGlow,
          modifier = Modifier.fillMaxWidth(),
        )

        HorizontalDivider(color = glass.glassBorderTop.copy(alpha = 0.25f))

        Text("Change Local Account Password", color = glass.cyanGlow, style = MaterialTheme.typography.labelLarge)
        GlassTextField(value = currentPass, onValueChange = { currentPass = it }, label = "Current Password", isPassword = true)
        GlassTextField(value = newPass, onValueChange = { newPass = it }, label = "New Password (min 6 chars)", isPassword = true)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Close", onClick = { showPrivacyDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Update",
            onClick = {
              mainViewModel.changePassword(currentPass, newPass) { res ->
                res.onSuccess {
                  dialogMsg = "Password updated locally."
                  currentPass = ""
                  newPass = ""
                }.onFailure { dialogMsg = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (showAboutDialog) {
    GlassDialog(
      onDismissRequest = { showAboutDialog = false },
      title = "About EMS",
    ) {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        EmsBrandEmblem(modifier = Modifier.size(64.dp))
        Text("EMS — Education Management System", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
        Text("Version 1.0.1 • Schools, Academies & Colleges", style = MaterialTheme.typography.labelLarge, color = glass.emeraldGlow)
        Text("Happy Institute, Happy Future.", style = MaterialTheme.typography.bodyMedium, color = glass.goldAccent)
        Text("Prepared by Alium Tech", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = glass.cyanGlow)
        Text(
          text = "100% Offline Architecture • Local Room SQLite • Android Keystore AES-GCM • Zero Internet Permission",
          style = MaterialTheme.typography.bodySmall,
          color = glass.textSecondary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        GlassButton(text = "Done", onClick = { showAboutDialog = false }, modifier = Modifier.fillMaxWidth())
      }
    }
  }
}

@Composable
private fun InitialsAvatar(name: String, accent: Color) {
  val initials =
    name
      .split(" ")
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercaseChar().toString() }
      .ifBlank { "EM" }
  Box(
    modifier =
      Modifier.size(44.dp)
        .clip(CircleShape)
        .background(accent.copy(alpha = 0.22f))
        .border(1.dp, accent.copy(alpha = 0.65f), CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initials,
      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
      color = accent,
    )
  }
}

@Composable
private fun EmptyDirectoryCard(message: String) {
  val glass = EmsThemeTokens.glass
  GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
    Text(text = message, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
  }
}
