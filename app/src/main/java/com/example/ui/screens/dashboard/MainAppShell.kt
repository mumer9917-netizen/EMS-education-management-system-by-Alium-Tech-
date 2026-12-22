package com.example.ui.screens.dashboard

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.AppLanguage
import com.example.domain.model.EmsModule
import com.example.domain.model.EmsRole
import com.example.ui.components.GlassNavItem
import com.example.ui.components.GlassNavigationBar
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.EmsMainViewModel
import com.example.ui.viewmodel.EmsWorkspaceUiState

import com.example.ui.viewmodel.EmsOperationsUiState

private enum class MainTab(val id: String) {
  HOME("home"),
  MODULES("dashboard"),
  DIRECTORY("directory"),
  UPDATES("updates"),
  MORE("more"),
}

@Composable
fun MainAppShell(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState = EmsOperationsUiState(),
  mainViewModel: EmsMainViewModel,
  onSwitchRole: (EmsRole) -> Unit,
  onOpenModule: (EmsModule) -> Unit,
  onOpenInstitutionSetup: () -> Unit,
  onOpenProfileSetup: () -> Unit,
  onSwitchInstitution: () -> Unit,
  onThemeChange: (Boolean) -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
  onMarkNoticeRead: (String) -> Unit,
  onLogout: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  var activeTab by rememberSaveable { mutableStateOf(MainTab.HOME.id) }
  val unreadNotices = uiState.notices.count { !it.isRead }

  BackHandler(enabled = activeTab != MainTab.HOME.id) {
    activeTab = MainTab.HOME.id
  }

  val navItems =
    listOf(
      GlassNavItem(MainTab.HOME.id, stringResource(R.string.nav_home), Icons.Rounded.Home),
      GlassNavItem(MainTab.MODULES.id, stringResource(R.string.nav_dashboard), Icons.Rounded.Dashboard),
      GlassNavItem(MainTab.DIRECTORY.id, stringResource(R.string.nav_directory), Icons.Rounded.Groups),
      GlassNavItem(MainTab.UPDATES.id, stringResource(R.string.nav_updates), Icons.Rounded.Mail, unreadNotices),
      GlassNavItem(MainTab.MORE.id, stringResource(R.string.nav_more), Icons.Rounded.MoreHoriz),
    )

  LiquidGlassBackground {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useRail = maxWidth >= 840.dp

      if (useRail) {
        Row(modifier = Modifier.fillMaxSize()) {
          NavigationRail(
            modifier = Modifier.fillMaxHeight().statusBarsPadding().navigationBarsPadding(),
            containerColor = glass.navBarSurface,
          ) {
            navItems.forEach { item ->
              NavigationRailItem(
                selected = item.id == activeTab,
                onClick = { activeTab = item.id },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                colors =
                  NavigationRailItemDefaults.colors(
                    selectedIconColor = glass.cyanGlow,
                    selectedTextColor = glass.cyanGlow,
                    indicatorColor = glass.cyanGlow.copy(alpha = 0.16f),
                    unselectedIconColor = glass.textSecondary,
                    unselectedTextColor = glass.textSecondary,
                  ),
              )
            }
          }
          Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            EmsDashboardHeader(
              institution = uiState.activeInstitution,
              unreadCount = unreadNotices,
              onNotificationsClick = { activeTab = MainTab.UPDATES.id },
              onSettingsClick = { activeTab = MainTab.MORE.id },
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
              MainTabContent(
                activeTab = activeTab,
                uiState = uiState,
                opsState = opsState,
                mainViewModel = mainViewModel,
                onSwitchRole = onSwitchRole,
                onOpenModule = onOpenModule,
                onOpenInstitutionSetup = onOpenInstitutionSetup,
                onOpenProfileSetup = onOpenProfileSetup,
                onSwitchInstitution = onSwitchInstitution,
                onThemeChange = onThemeChange,
                onLanguageChange = onLanguageChange,
                onMarkNoticeRead = onMarkNoticeRead,
                onNavigateTab = { activeTab = it.id },
                onLogout = onLogout,
              )
            }
          }
        }
      } else {
        Column(modifier = Modifier.fillMaxSize()) {
          EmsDashboardHeader(
            institution = uiState.activeInstitution,
            unreadCount = unreadNotices,
            onNotificationsClick = { activeTab = MainTab.UPDATES.id },
            onSettingsClick = { activeTab = MainTab.MORE.id },
          )
          Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            MainTabContent(
              activeTab = activeTab,
              uiState = uiState,
              opsState = opsState,
              mainViewModel = mainViewModel,
              onSwitchRole = onSwitchRole,
              onOpenModule = onOpenModule,
              onOpenInstitutionSetup = onOpenInstitutionSetup,
              onOpenProfileSetup = onOpenProfileSetup,
              onSwitchInstitution = onSwitchInstitution,
              onThemeChange = onThemeChange,
              onLanguageChange = onLanguageChange,
              onMarkNoticeRead = onMarkNoticeRead,
              onNavigateTab = { activeTab = it.id },
              onLogout = onLogout,
            )
          }
          GlassNavigationBar(
            items = navItems,
            selectedId = activeTab,
            onSelect = { activeTab = it.id },
          )
        }
      }
    }
  }
}

@Composable
private fun MainTabContent(
  activeTab: String,
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  mainViewModel: EmsMainViewModel,
  onSwitchRole: (EmsRole) -> Unit,
  onOpenModule: (EmsModule) -> Unit,
  onOpenInstitutionSetup: () -> Unit,
  onOpenProfileSetup: () -> Unit,
  onSwitchInstitution: () -> Unit,
  onThemeChange: (Boolean) -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
  onMarkNoticeRead: (String) -> Unit,
  onNavigateTab: (MainTab) -> Unit,
  onLogout: () -> Unit,
) {
  when (activeTab) {
    MainTab.HOME.id ->
      RoleBasedDashboardContent(
        uiState = uiState,
        opsState = opsState,
        onSwitchRole = onSwitchRole,
        onOpenModule = onOpenModule,
        onOpenInstitutionSetup = onOpenInstitutionSetup,
        onOpenDirectory = { onNavigateTab(MainTab.DIRECTORY) },
        onViewAllNotices = { onNavigateTab(MainTab.UPDATES) },
        onNoticeClick = {
          onMarkNoticeRead(it.id)
          onNavigateTab(MainTab.UPDATES)
        },
      )

    MainTab.MODULES.id -> {
      val role = uiState.currentUser?.role ?: EmsRole.INSTITUTION_ADMIN
      val allowedModules =
        EmsModule.entries.filter {
          it in (uiState.activeInstitution?.enabledModules ?: EmsModule.entries.toSet()) &&
            it in role.visibleModules
        }
      Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
          Box(modifier = Modifier.weight(1f)) {
            ModuleHubGridView(
              modules = allowedModules.ifEmpty { role.visibleModules },
              onModuleClick = onOpenModule,
            )
          }
        }
      }
    }

    MainTab.DIRECTORY.id -> DirectoryWorkspaceScreen(uiState = uiState)

    MainTab.UPDATES.id ->
      UpdatesWorkspaceScreen(
        uiState = uiState,
        onMarkNoticeRead = onMarkNoticeRead,
      )

    MainTab.MORE.id ->
      SettingsMoreScreen(
        uiState = uiState,
        mainViewModel = mainViewModel,
        onThemeChange = onThemeChange,
        onLanguageChange = onLanguageChange,
        onOpenInstitutionSetup = onOpenInstitutionSetup,
        onOpenProfileSetup = onOpenProfileSetup,
        onSwitchInstitution = onSwitchInstitution,
        onLogout = onLogout,
      )
  }
}

@Composable
private fun ModuleHubGridView(
  modules: List<EmsModule>,
  onModuleClick: (EmsModule) -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    EmsModuleActionGrid(modules = modules, onModuleClick = onModuleClick)
  }
}
