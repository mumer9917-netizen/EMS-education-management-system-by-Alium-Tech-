package com.example.ui.screens.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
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
import com.example.ui.viewmodel.EmsOperationsUiState
import com.example.ui.viewmodel.EmsWorkspaceUiState

@Composable
fun RoleBasedDashboardContent(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState = EmsOperationsUiState(),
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
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        EmsRole.entries.forEach { candidate ->
          val selected = candidate == role
          FilterChip(
            selected = selected,
            onClick = { onSwitchRole(candidate) },
            label = { Text(candidate.shortTag, maxLines = 1, softWrap = false) },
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

      EmsFourStatStrip(
        kpis = buildKpisForRole(role, uiState, opsState, glass),
        onStatClick = { kpi ->
          when {
            kpi.label.contains("Student", ignoreCase = true) -> onOpenDirectory()
            kpi.label.contains("Fee", ignoreCase = true) ||
              kpi.label.contains("Collected", ignoreCase = true) ||
              kpi.label.contains("Pending", ignoreCase = true) -> onOpenModule(EmsModule.FEES_ACCOUNTS)
            kpi.label.contains("Exam", ignoreCase = true) ||
              kpi.label.contains("Result", ignoreCase = true) -> onOpenModule(EmsModule.EXAMS_RESULTS)
            kpi.label.contains("Book", ignoreCase = true) ||
              kpi.label.contains("Issued", ignoreCase = true) -> onOpenModule(EmsModule.LIBRARY)
            kpi.label.contains("Route", ignoreCase = true) ||
              kpi.label.contains("Rider", ignoreCase = true) -> onOpenModule(EmsModule.TRANSPORT)
            else -> onOpenModule(EmsModule.ATTENDANCE)
          }
        },
      )

      RoleSpotlightSection(
        role = role,
        uiState = uiState,
        opsState = opsState,
        onOpenModule = onOpenModule,
      )

      Text(
        text = "${role.title} Quick Actions",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = glass.textPrimary,
      )
      EmsModuleActionGrid(
        modules = roleModules,
        onModuleClick = onOpenModule,
      )

      if (role.hasPermission(EmsPermission.VIEW_EXAMS) && uiState.exams.isNotEmpty()) {
        UpcomingExamsCard(
          uiState = uiState,
          onOpenExams = { onOpenModule(EmsModule.EXAMS_RESULTS) },
        )
      }

      EmsLatestUpdatesCard(
        notices = uiState.notices,
        onViewAllClick = onViewAllNotices,
        onNoticeClick = onNoticeClick,
      )

      EmsTaglineBanner()

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun RoleSpotlightSection(
  role: EmsRole,
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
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
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        GlassCard(
          modifier = Modifier.weight(1f).fillMaxHeight(),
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
            Column(modifier = Modifier.weight(1f)) {
              Text("Attendance", style = MaterialTheme.typography.labelLarge, color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
              Text(
                text =
                  if (uiState.students.isEmpty()) "No records yet"
                  else "${metrics.averageAttendance}% Present",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.emeraldGlow,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }

        GlassCard(
          modifier = Modifier.weight(1f).fillMaxHeight(),
          glowColor = glass.goldAccent.copy(alpha = 0.55f),
          contentPadding = PaddingValues(14.dp),
          onClick = { onOpenModule(EmsModule.FEES_ACCOUNTS) },
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Fee Collection", style = MaterialTheme.typography.labelLarge, color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
              text = "Rs. ${formatAmount(metrics.totalFeeCollected)}",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = glass.goldAccent,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "Due: Rs. ${formatAmount(metrics.totalFeeDue)}",
              style = MaterialTheme.typography.labelSmall,
              color = glass.textSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    EmsRole.TEACHER -> {
      val slots = opsState.timetableSlots
      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        glowColor = glass.cyanGlow.copy(alpha = 0.55f),
        contentPadding = PaddingValues(14.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Teaching Schedule",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = glass.cyanGlow,
          )
          Text(
            text =
              if (slots.isEmpty()) "No timetable periods scheduled yet. Add periods in Timetable."
              else slots.take(3).joinToString("   |   ") { "${it.timeSlot} • ${it.subjectName} (${it.className})" },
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
            percent = primaryStudent?.attendanceRate ?: 0,
            color = glass.cyanGlow,
          )
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (primaryStudent != null) {
              Text(
                text =
                  if (role == EmsRole.PARENT)
                    "Ward: ${primaryStudent.fullName} (${primaryStudent.className})"
                  else
                    "${primaryStudent.fullName} • ${primaryStudent.rollNumber}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = glass.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "Overall Score: ${primaryStudent.overallScore}%  •  Fee Due: Rs. ${formatAmount(primaryStudent.feeDue)}",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
              )
            } else {
              Text(
                text = "No Student Record Added Yet",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = glass.textPrimary,
              )
              Text(
                text = "Add students in Students or Admissions to track attendance, marks & fees.",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textSecondary,
              )
            }
          }
        }
      }
    }

    EmsRole.LIBRARIAN,
    EmsRole.TRANSPORT_MANAGER -> {
      val activeIssues = opsState.libraryIssues.count { !it.status.equals("Returned", ignoreCase = true) }
      val totalCopies = opsState.libraryBooks.sumOf { it.totalCopies }
      val activeRoutes = opsState.transportRoutes.count { it.maintenanceStatus.equals("Active", ignoreCase = true) }
      val totalRiders = opsState.transportRoutes.sumOf { it.assignedStudents }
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
                "${opsState.libraryBooks.size} Titles ($totalCopies Copies) • $activeIssues Active Issues"
              else
                "${opsState.transportRoutes.size} Routes • $activeRoutes Active • $totalRiders Assigned Riders",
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

private fun buildKpisForRole(
  role: EmsRole,
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  glass: com.example.ui.theme.EmsGlassPalette,
): List<DashboardKpi> {
  val m = uiState.metrics
  return when (role) {
    EmsRole.SUPER_ADMIN,
    EmsRole.INSTITUTION_ADMIN,
    EmsRole.PRINCIPAL,
    EmsRole.DIRECTOR ->
      listOf(
        DashboardKpi(m.totalStudents.toString(), "Students", Icons.Rounded.Groups, glass.blueGlow),
        DashboardKpi(m.totalTeachers.toString(), "Teachers", Icons.Rounded.Person, glass.emeraldGlow),
        DashboardKpi(m.totalClasses.toString(), "Classes", kpiIconClasses(), glass.violetGlow),
        DashboardKpi("${m.successRate}%", "Success", kpiIconTrophy(), glass.goldAccent),
      )

    EmsRole.TEACHER ->
      listOf(
        DashboardKpi(m.totalClasses.toString(), "Classes", kpiIconClasses(), glass.blueGlow),
        DashboardKpi(m.totalStudents.toString(), "Students", Icons.Rounded.Groups, glass.cyanGlow),
        DashboardKpi("${m.averageAttendance}%", "Attendance", Icons.Rounded.EventAvailable, glass.emeraldGlow),
        DashboardKpi(uiState.exams.size.toString(), "Exams", Icons.Rounded.Assignment, glass.goldAccent),
      )

    EmsRole.STUDENT,
    EmsRole.PARENT -> {
      val s = uiState.students.firstOrNull()
      listOf(
        DashboardKpi("${s?.attendanceRate ?: 0}%", "Attendance", Icons.Rounded.EventAvailable, glass.emeraldGlow),
        DashboardKpi("${s?.overallScore ?: 0.0}%", "Result", kpiIconTrophy(), glass.goldAccent),
        DashboardKpi("Rs.${formatShortAmount(s?.feeDue ?: 0L)}", "Fee Due", Icons.Rounded.AccountBalanceWallet, glass.cyanGlow),
        DashboardKpi(uiState.exams.size.toString(), "Exams", Icons.Rounded.CalendarMonth, glass.violetGlow),
      )
    }

    EmsRole.ACCOUNTANT ->
      listOf(
        DashboardKpi("Rs.${formatShortAmount(m.totalFeeCollected)}", "Collected", Icons.Rounded.AccountBalanceWallet, glass.emeraldGlow),
        DashboardKpi("Rs.${formatShortAmount(m.totalFeeDue)}", "Pending", Icons.Rounded.AccountBalanceWallet, glass.dangerGlow),
        DashboardKpi(m.totalStudents.toString(), "Accounts", Icons.Rounded.Groups, glass.cyanGlow),
        DashboardKpi(opsState.payrollRecords.size.toString(), "Payroll", Icons.Rounded.Person, glass.goldAccent),
      )

    EmsRole.LIBRARIAN -> {
      val totalCopies = opsState.libraryBooks.sumOf { it.totalCopies }
      val activeIssues = opsState.libraryIssues.count { !it.status.equals("Returned", ignoreCase = true) }
      listOf(
        DashboardKpi(totalCopies.toString(), "Books", Icons.Rounded.LocalLibrary, glass.cyanGlow),
        DashboardKpi(activeIssues.toString(), "Issued", Icons.Rounded.MenuBook, glass.goldAccent),
        DashboardKpi(uiState.courses.size.toString(), "Courses", kpiIconClasses(), glass.violetGlow),
        DashboardKpi(m.totalStudents.toString(), "Members", Icons.Rounded.Groups, glass.emeraldGlow),
      )
    }

    EmsRole.TRANSPORT_MANAGER -> {
      val activeRoutes = opsState.transportRoutes.count { it.maintenanceStatus.equals("Active", ignoreCase = true) }
      val totalRiders = opsState.transportRoutes.sumOf { it.assignedStudents }
      val alerts = opsState.transportRoutes.count { !it.maintenanceStatus.equals("Active", ignoreCase = true) }
      listOf(
        DashboardKpi(opsState.transportRoutes.size.toString(), "Routes", Icons.Rounded.DirectionsBus, glass.goldAccent),
        DashboardKpi(activeRoutes.toString(), "Active", Icons.Rounded.EventAvailable, glass.emeraldGlow),
        DashboardKpi(totalRiders.toString(), "Riders", Icons.Rounded.Groups, glass.cyanGlow),
        DashboardKpi(alerts.toString(), "Service", Icons.Rounded.Assignment, glass.blueGlow),
      )
    }
  }
}

private fun formatAmount(amount: Long): String = "%,d".format(amount)

private fun formatShortAmount(amount: Long): String =
  if (amount >= 1000L) "${amount / 1000}k" else amount.toString()
