package com.example.ui.screens.dashboard

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalLibrary
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.EmsModule
import com.example.domain.model.EmsPermission
import com.example.domain.model.EmsRole
import com.example.domain.model.NoticeItem
import com.example.ui.components.EmsTaglineBanner
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.theme.EmsColors
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.EmsWorkspaceUiState

@Composable
fun RoleBasedDashboardContent(
  uiState: EmsWorkspaceUiState,
  onSwitchRole: (EmsRole) -> Unit,
  onOpenModule: (EmsModule) -> Unit,
  onOpenInstitutionSetup: () -> Unit,
  onOpenDirectory: () -> Unit,
  onViewAllNotices: () -> Unit,
  onNoticeClick: (NoticeItem) -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val user = uiState.currentUser
  val role = user?.role ?: EmsRole.INSTITUTION_ADMIN
  val institution = uiState.activeInstitution
  val enabledModules = institution?.enabledModules ?: EmsModule.entries.toSet()

  val roleModules =
    role.visibleModules.filter { it in enabledModules || it == EmsModule.NOTIFICATIONS }.take(9)

  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 720.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Role Preview Strip for fast multi-role testing (matching Image 2 Admin/Teacher/Student/Parent switcher)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        EmsRole.entries.forEach { candidate ->
          val selected = candidate == role
          FilterChip(
            selected = selected,
            onClick = { onSwitchRole(candidate) },
            label = { Text(candidate.shortTag) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = glass.goldAccent.copy(alpha = 0.25f),
                selectedLabelColor = glass.goldAccent,
                containerColor = glass.glassSurface,
                labelColor = glass.textSecondary,
              ),
            modifier = Modifier.testTag("dashboard_role_chip_${candidate.name.lowercase()}"),
          )
        }
      }

      EmsHeroWelcomeCard(
        user = user,
        institution = institution,
        onInstitutionBadgeClick = onOpenInstitutionSetup,
      )

      // 4-Column KPI strip tailored to the active user's role & permissions
      EmsFourStatStrip(
        kpis = buildKpisForRole(role, uiState),
        onStatClick = { kpi ->
          when {
            kpi.label.contains("Student", ignoreCase = true) -> onOpenDirectory()
            kpi.label.contains("Fee", ignoreCase = true) -> onOpenModule(EmsModule.FEES_ACCOUNTS)
            kpi.label.contains("Exam", ignoreCase = true) -> onOpenModule(EmsModule.EXAMS_RESULTS)
            else -> onOpenModule(EmsModule.ATTENDANCE)
          }
        },
      )

      // Role-specific spotlight panel (Attendance & Fee Summary, Exams, or Ward/Schedule overview)
      RoleSpotlightSection(
        role = role,
        uiState = uiState,
        onOpenModule = onOpenModule,
      )

      // 3x3 Frosted Action Modules Grid (strictly gated by role permissions & enabled institution modules)
      Text(
        text = "${role.title} Quick Actions",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = glass.textPrimary,
      )
      EmsModuleActionGrid(
        modules = roleModules,
        onModuleClick = onOpenModule,
      )

      // Upcoming Examinations Summary (if user has exam visibility)
      if (role.hasPermission(EmsPermission.VIEW_EXAMS) && uiState.exams.isNotEmpty()) {
        UpcomingExamsCard(
          uiState = uiState,
          onOpenExams = { onOpenModule(EmsModule.EXAMS_RESULTS) },
        )
      }

      // Latest Updates
      EmsLatestUpdatesCard(
        notices = uiState.notices,
        onViewAllClick = onViewAllNotices,
        onNoticeClick = onNoticeClick,
      )

      // Bottom Signature Banner
      EmsTaglineBanner()

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun RoleSpotlightSection(
  role: EmsRole,
  uiState: EmsWorkspaceUiState,
  onOpenModule: (EmsModule) -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val metrics = uiState.metrics
  val primaryStudent = uiState.students.firstOrNull()

  when (role) {
    EmsRole.SUPER_ADMIN,
    EmsRole.INSTITUTION_ADMIN,
    EmsRole.PRINCIPAL,
    EmsRole.DIRECTOR,
    EmsRole.ACCOUNTANT -> {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        GlassCard(
          modifier = Modifier.weight(1f),
          glowColor = glass.emeraldGlow.copy(alpha = 0.55f),
          contentPadding = PaddingValues(14.dp),
          onClick = { onOpenModule(EmsModule.ATTENDANCE) },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            MiniAttendanceRing(percent = metrics.averageAttendance, color = glass.emeraldGlow)
            Column {
              Text("Attendance", style = MaterialTheme.typography.labelLarge, color = glass.textPrimary)
              Text(
                text = "${metrics.averageAttendance}% Present",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.emeraldGlow,
              )
            }
          }
        }

        GlassCard(
          modifier = Modifier.weight(1f),
          glowColor = glass.goldAccent.copy(alpha = 0.55f),
          contentPadding = PaddingValues(14.dp),
          onClick = { onOpenModule(EmsModule.FEES_ACCOUNTS) },
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Fee Collection", style = MaterialTheme.typography.labelLarge, color = glass.textPrimary)
            Text(
              text = "Rs. ${formatAmount(metrics.totalFeeCollected)}",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = glass.goldAccent,
            )
            Text(
              text = "Due: Rs. ${formatAmount(metrics.totalFeeDue)}",
              style = MaterialTheme.typography.labelSmall,
              color = glass.textSecondary,
            )
          }
        }
      }
    }

    EmsRole.TEACHER -> {
      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = glass.cyanGlow.copy(alpha = 0.55f),
        contentPadding = PaddingValues(14.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Today's Teaching Schedule",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = glass.cyanGlow,
          )
          Text(
            text = "08:00 AM • Mathematics (Class 10-A)   |   10:00 AM • Applied Algebra (Class 11-A)",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textPrimary,
          )
          GlassOutlinedButton(
            text = "Mark Class Attendance",
            onClick = { onOpenModule(EmsModule.ATTENDANCE) },
            leadingIcon = Icons.Rounded.EventAvailable,
            accentColor = glass.emeraldGlow,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }

    EmsRole.STUDENT,
    EmsRole.PARENT -> {
      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = glass.cyanGlow.copy(alpha = 0.55f),
        contentPadding = PaddingValues(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          MiniAttendanceRing(
            percent = primaryStudent?.attendanceRate ?: 96,
            color = glass.cyanGlow,
          )
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text =
                if (role == EmsRole.PARENT)
                  "Ward: ${primaryStudent?.fullName ?: "Ayesha Khan"} (${primaryStudent?.className ?: "Class 10-A"})"
                else
                  "${primaryStudent?.fullName ?: "Ayesha Khan"} • ${primaryStudent?.rollNumber ?: "STU001"}",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = glass.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Overall Score: ${primaryStudent?.overallScore ?: 92.5}%  •  Fee Due: Rs. ${formatAmount(primaryStudent?.feeDue ?: 7000L)}",
              style = MaterialTheme.typography.bodyMedium,
              color = glass.textSecondary,
            )
          }
        }
      }
    }

    EmsRole.LIBRARIAN,
    EmsRole.TRANSPORT_MANAGER -> {
      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = glass.goldAccent.copy(alpha = 0.55f),
        contentPadding = PaddingValues(14.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text =
              if (role == EmsRole.LIBRARIAN) "Library Circulation Snapshot"
              else "Campus Fleet & Route Status",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = glass.goldAccent,
          )
          Text(
            text =
              if (role == EmsRole.LIBRARIAN)
                "1,420 Books Cataloged • 38 Issued Today • 12 E-Journals Active"
              else
                "Bus Route 1 On Time (8:30 AM) • 6 Active Shuttles • 0 Delays",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun UpcomingExamsCard(
  uiState: EmsWorkspaceUiState,
  onOpenExams: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  GlassCard(
    modifier = Modifier.fillMaxWidth(),
    glowColor = glass.violetGlow.copy(alpha = 0.45f),
    contentPadding = PaddingValues(14.dp),
    onClick = onOpenExams,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "Upcoming Examinations",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = glass.textPrimary,
      )
      uiState.exams.take(2).forEach { exam ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(exam.title, style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
            Text(
              text = "${exam.className} • ${exam.examDate}",
              style = MaterialTheme.typography.bodyMedium,
              color = glass.textSecondary,
            )
          }
          Text(
            text = exam.status,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = glass.cyanGlow,
          )
        }
      }
    }
  }
}

@Composable
private fun MiniAttendanceRing(percent: Int, color: Color) {
  val glass = EmsThemeTokens.glass
  Box(modifier = Modifier.size(52.dp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawArc(
        color = glass.glassBorderTop.copy(alpha = 0.25f),
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        style = Stroke(width = 7f, cap = StrokeCap.Round),
      )
      drawArc(
        color = color,
        startAngle = -90f,
        sweepAngle = (percent.coerceIn(0, 100) / 100f) * 360f,
        useCenter = false,
        style = Stroke(width = 7f, cap = StrokeCap.Round),
      )
    }
    Text(
      text = "$percent%",
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
      color = glass.textPrimary,
    )
  }
}

private fun buildKpisForRole(role: EmsRole, uiState: EmsWorkspaceUiState): List<DashboardKpi> {
  val m = uiState.metrics
  return when (role) {
    EmsRole.SUPER_ADMIN,
    EmsRole.INSTITUTION_ADMIN,
    EmsRole.PRINCIPAL,
    EmsRole.DIRECTOR ->
      listOf(
        DashboardKpi(m.totalStudents.toString(), "Students", Icons.Rounded.Groups, EmsColors.ElectricBlue),
        DashboardKpi(m.totalTeachers.toString(), "Teachers", Icons.Rounded.Person, EmsColors.EmeraldGlow),
        DashboardKpi(m.totalClasses.toString(), "Classes", kpiIconClasses(), EmsColors.VioletGlow),
        DashboardKpi("${m.successRate}%", "Success", kpiIconTrophy(), EmsColors.GoldAccent),
      )

    EmsRole.TEACHER ->
      listOf(
        DashboardKpi(m.totalClasses.toString(), "My Classes", kpiIconClasses(), EmsColors.ElectricBlue),
        DashboardKpi(m.totalStudents.toString(), "Students", Icons.Rounded.Groups, EmsColors.CyanGlow),
        DashboardKpi("${m.averageAttendance}%", "Attendance", Icons.Rounded.EventAvailable, EmsColors.EmeraldGlow),
        DashboardKpi(uiState.exams.size.toString(), "Exams", Icons.Rounded.Assignment, EmsColors.GoldAccent),
      )

    EmsRole.STUDENT,
    EmsRole.PARENT -> {
      val s = uiState.students.firstOrNull()
      listOf(
        DashboardKpi("${s?.attendanceRate ?: 96}%", "Attendance", Icons.Rounded.EventAvailable, EmsColors.EmeraldGlow),
        DashboardKpi("${s?.overallScore ?: 92.5}%", "Result", kpiIconTrophy(), EmsColors.GoldAccent),
        DashboardKpi("Rs.${formatShortAmount(s?.feeDue ?: 7000L)}", "Fee Due", Icons.Rounded.AccountBalanceWallet, EmsColors.CyanGlow),
        DashboardKpi(uiState.exams.size.toString(), "Exams", Icons.Rounded.CalendarMonth, EmsColors.VioletGlow),
      )
    }

    EmsRole.ACCOUNTANT ->
      listOf(
        DashboardKpi("Rs.${formatShortAmount(m.totalFeeCollected)}", "Collected", Icons.Rounded.AccountBalanceWallet, EmsColors.EmeraldGlow),
        DashboardKpi("Rs.${formatShortAmount(m.totalFeeDue)}", "Pending", Icons.Rounded.AccountBalanceWallet, EmsColors.CoralRed),
        DashboardKpi(m.totalStudents.toString(), "Accounts", Icons.Rounded.Groups, EmsColors.CyanGlow),
        DashboardKpi(m.totalTeachers.toString(), "Payroll", Icons.Rounded.Person, EmsColors.GoldAccent),
      )

    EmsRole.LIBRARIAN ->
      listOf(
        DashboardKpi("1,420", "Books", Icons.Rounded.LocalLibrary, EmsColors.CyanGlow),
        DashboardKpi("38", "Issued", Icons.Rounded.MenuBook, EmsColors.GoldAccent),
        DashboardKpi(uiState.courses.size.toString(), "Courses", kpiIconClasses(), EmsColors.VioletGlow),
        DashboardKpi(m.totalStudents.toString(), "Members", Icons.Rounded.Groups, EmsColors.EmeraldGlow),
      )

    EmsRole.TRANSPORT_MANAGER ->
      listOf(
        DashboardKpi("6", "Routes", Icons.Rounded.DirectionsBus, EmsColors.GoldAccent),
        DashboardKpi("100%", "On Time", Icons.Rounded.EventAvailable, EmsColors.EmeraldGlow),
        DashboardKpi(m.totalStudents.toString(), "Riders", Icons.Rounded.Groups, EmsColors.CyanGlow),
        DashboardKpi("0", "Alerts", Icons.Rounded.Assignment, EmsColors.ElectricBlue),
      )
  }
}

private fun formatAmount(amount: Long): String = "%,d".format(amount)

private fun formatShortAmount(amount: Long): String =
  if (amount >= 1000L) "${amount / 1000}k" else amount.toString()
