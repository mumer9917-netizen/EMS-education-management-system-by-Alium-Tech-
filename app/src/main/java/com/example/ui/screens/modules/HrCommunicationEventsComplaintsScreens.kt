package com.example.ui.screens.modules

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ComplaintEntity
import com.example.data.local.entity.EventEntity
import com.example.data.local.entity.InternalMessageEntity
import com.example.data.local.entity.LeaveRequestEntity
import com.example.data.local.entity.NoticeEntity
import com.example.data.local.entity.PayrollRecordEntity
import com.example.domain.model.EmsModule
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTabBar
import com.example.ui.components.GlassTextField
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.EmsMainViewModel
import com.example.ui.viewmodel.EmsModulesViewModel
import com.example.ui.viewmodel.EmsOperationsUiState
import com.example.ui.viewmodel.EmsWorkspaceUiState
import com.example.util.LocalNotificationHelper
import java.util.UUID

@Composable
fun HrPayrollModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val instId = uiState.activeInstitution?.id ?: ""

  var tab by remember { mutableStateOf("Payroll") }
  var query by remember { mutableStateOf("") }
  var filter by remember { mutableStateOf("All") }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var showPayrollDialog by remember { mutableStateOf(false) }
  var editingPayroll by remember { mutableStateOf<PayrollRecordEntity?>(null) }
  var showLeaveDialog by remember { mutableStateOf(false) }

  ModuleGlassScaffold(
    module = EmsModule.HR_PAYROLL,
    subtitle = "${opsState.payrollRecords.size} Payroll Slips • ${opsState.leaveRequests.count { it.status == "Pending" }} Pending Leaves",
    onBackClick = onBackClick,
    onAddClick = {
      if (tab == "Payroll") {
        editingPayroll = null
        showPayrollDialog = true
      } else {
        showLeaveDialog = true
      }
    },
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    GlassTabBar(
      items = listOf("Payroll", "Leave Requests"),
      selectedItem = tab,
      labelFor = { it },
      onSelect = {
        tab = it
        filter = "All"
      },
      activeColor = glass.emeraldGlow,
    )

    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search employee, role or month...",
      filters = if (tab == "Payroll") listOf("All", "Paid", "Pending") else listOf("All", "Pending", "Approved", "Rejected"),
      selectedFilter = filter,
      onFilterSelect = { filter = it },
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (tab == "Payroll") {
        val list = opsState.payrollRecords.filter {
          (filter == "All" || it.status.equals(filter, true)) &&
            (query.isBlank() || it.employeeName.contains(query, true) || it.roleTitle.contains(query, true) || it.monthLabel.contains(query, true))
        }
        if (list.isEmpty()) {
          item { EmptyModuleStateCard("No payroll records found.", onActionClick = { showPayrollDialog = true }, actionLabel = "Generate Salary Slip") }
        } else {
          items(list, key = { it.id }) { pay ->
            val tone = if (pay.status == "Paid") glass.emeraldGlow else glass.goldAccent
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = tone.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(
                        pay.employeeName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = glass.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                      )
                      StatusPill(pay.status, tone)
                    }
                    Text("${pay.roleTitle} • ${pay.monthLabel}", color = glass.cyanGlow, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Basic: ${formatRs(pay.basicSalary)} + Allow: ${formatRs(pay.allowances)} - Ded: ${formatRs(pay.deductions)} = Net: ${formatRs(pay.netSalary)}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                  }
                  RecordActionButtons(
                    onEdit = {
                      editingPayroll = pay
                      showPayrollDialog = true
                    },
                    onDelete = { modulesViewModel.deletePayrollRecord(pay.id, instId) },
                  )
                }
                if (pay.status != "Paid") {
                  GlassOutlinedButton(
                    text = "Mark Salary Paid",
                    onClick = {
                      modulesViewModel.savePayrollRecord(pay.copy(status = "Paid")) {
                        feedback = "Marked ${pay.employeeName}'s salary as Paid."
                      }
                    },
                    accentColor = glass.emeraldGlow,
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }
            }
          }
        }
      } else {
        val list = opsState.leaveRequests.filter {
          (filter == "All" || it.status.equals(filter, true)) &&
            (query.isBlank() || it.applicantName.contains(query, true) || it.leaveType.contains(query, true))
        }
        if (list.isEmpty()) {
          item { EmptyModuleStateCard("No leave requests found.", onActionClick = { showLeaveDialog = true }, actionLabel = "Submit Leave Request") }
        } else {
          items(list, key = { it.id }) { lv ->
            val tone =
              when (lv.status) {
                "Approved" -> glass.emeraldGlow
                "Rejected" -> glass.dangerGlow
                else -> glass.goldAccent
              }
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = tone.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(
                        lv.applicantName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = glass.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                      )
                      StatusPill(lv.status, tone)
                    }
                    Text("${lv.applicantType} • ${lv.leaveType} Leave (${lv.dateRange})", color = glass.cyanGlow, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(lv.reason, color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                  }
                  RecordActionButtons(onDelete = { modulesViewModel.deleteLeaveRequest(lv.id, instId) })
                }
                if (lv.status == "Pending") {
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassOutlinedButton(
                      text = "Approve",
                      onClick = { modulesViewModel.saveLeaveRequest(lv.copy(status = "Approved")) { feedback = "Approved leave for ${lv.applicantName}." } },
                      leadingIcon = Icons.Rounded.Check,
                      accentColor = glass.emeraldGlow,
                      modifier = Modifier.weight(1f),
                    )
                    GlassOutlinedButton(
                      text = "Reject",
                      onClick = { modulesViewModel.saveLeaveRequest(lv.copy(status = "Rejected")) { feedback = "Rejected leave for ${lv.applicantName}." } },
                      leadingIcon = Icons.Rounded.Close,
                      accentColor = glass.dangerGlow,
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
  }

  if (showPayrollDialog) {
    var name by remember { mutableStateOf(editingPayroll?.employeeName ?: uiState.teachers.firstOrNull()?.fullName ?: "") }
    var roleTitle by remember { mutableStateOf(editingPayroll?.roleTitle ?: "Senior Lecturer") }
    var month by remember { mutableStateOf(editingPayroll?.monthLabel ?: "December 2026") }
    var basic by remember { mutableStateOf((editingPayroll?.basicSalary ?: 85000L).toString()) }
    var allow by remember { mutableStateOf((editingPayroll?.allowances ?: 10000L).toString()) }
    var ded by remember { mutableStateOf((editingPayroll?.deductions ?: 2500L).toString()) }
    var status by remember { mutableStateOf(editingPayroll?.status ?: "Pending") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(onDismissRequest = { showPayrollDialog = false }, title = if (editingPayroll == null) "Generate Payroll Slip" else "Edit Payroll") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = name, onValueChange = { name = it }, label = "Employee Name", leadingIcon = Icons.Rounded.Person)
        GlassTextField(value = roleTitle, onValueChange = { roleTitle = it }, label = "Role / Designation", leadingIcon = Icons.Rounded.Badge)
        GlassTextField(value = month, onValueChange = { month = it }, label = "Salary Month")
        GlassTextField(value = basic, onValueChange = { basic = it.filter(Char::isDigit) }, label = "Basic Salary (Rs.)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassTextField(value = allow, onValueChange = { allow = it.filter(Char::isDigit) }, label = "Allowances", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
          GlassTextField(value = ded, onValueChange = { ded = it.filter(Char::isDigit) }, label = "Deductions", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        }
        GlassTabBar(items = listOf("Pending", "Paid"), selectedItem = status, labelFor = { it }, onSelect = { status = it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showPayrollDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              modulesViewModel.savePayrollRecord(
                PayrollRecordEntity(
                  id = editingPayroll?.id ?: "pay_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  employeeName = name.trim(),
                  roleTitle = roleTitle.trim(),
                  monthLabel = month.trim(),
                  basicSalary = basic.toLongOrNull() ?: 0L,
                  allowances = allow.toLongOrNull() ?: 0L,
                  deductions = ded.toLongOrNull() ?: 0L,
                  netSalary = 0L,
                  status = status,
                  createdAt = editingPayroll?.createdAt ?: System.currentTimeMillis(),
                )
              ) { res ->
                res.onSuccess {
                  showPayrollDialog = false
                  isError = false
                  feedback = "Payroll slip saved."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (showLeaveDialog) {
    var name by remember { mutableStateOf(uiState.currentUser?.fullName ?: "") }
    var appType by remember { mutableStateOf("Teacher") }
    var leaveType by remember { mutableStateOf("Casual") }
    var range by remember { mutableStateOf("Dec 23 - Dec 24") }
    var reason by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(onDismissRequest = { showLeaveDialog = false }, title = "New Leave Application") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = name, onValueChange = { name = it }, label = "Applicant Name")
        GlassTabBar(items = listOf("Teacher", "Staff", "Student"), selectedItem = appType, labelFor = { it }, onSelect = { appType = it })
        GlassTabBar(items = listOf("Sick", "Casual", "Annual"), selectedItem = leaveType, labelFor = { it }, onSelect = { leaveType = it })
        GlassTextField(value = range, onValueChange = { range = it }, label = "Date Range")
        GlassTextField(value = reason, onValueChange = { reason = it }, label = "Reason")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showLeaveDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Submit",
            onClick = {
              modulesViewModel.saveLeaveRequest(
                LeaveRequestEntity(
                  id = "lv_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  applicantName = name.trim(),
                  applicantType = appType,
                  leaveType = leaveType,
                  dateRange = range.trim(),
                  reason = reason.trim().ifBlank { "Personal" },
                  status = "Pending",
                  createdAt = System.currentTimeMillis(),
                )
              ) { res ->
                res.onSuccess {
                  showLeaveDialog = false
                  isError = false
                  feedback = "Leave request submitted."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
fun CommunicationAndNoticesScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  mainViewModel: EmsMainViewModel,
  modulesViewModel: EmsModulesViewModel,
  initialTab: String = "Messages",
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val context = LocalContext.current
  val instId = uiState.activeInstitution?.id ?: ""

  var tab by remember { mutableStateOf(initialTab) }
  var query by remember { mutableStateOf("") }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var showMessageDialog by remember { mutableStateOf(false) }
  var showNoticeDialog by remember { mutableStateOf(false) }
  var pendingAlertTitle by remember { mutableStateOf("EMS Campus Notice") }
  var pendingAlertBody by remember { mutableStateOf("Check your offline EMS board for new updates.") }

  val notificationLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        LocalNotificationHelper.postLocalAlert(context, pendingAlertTitle, pendingAlertBody)
        isError = false
        feedback = "Local notification alert posted on this device."
      } else {
        isError = true
        feedback = "Notification permission denied. Notice is still saved inside EMS."
      }
    }

  fun sendLocalNotification(title: String, body: String) {
    pendingAlertTitle = title
    pendingAlertBody = body
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !LocalNotificationHelper.hasNotificationPermission(context)) {
      notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    } else {
      val posted = LocalNotificationHelper.postLocalAlert(context, title, body)
      feedback = if (posted) "Local alert delivered to device tray." else "Enable notifications to preview tray alerts."
    }
  }

  ModuleGlassScaffold(
    module = if (initialTab == "Notices") EmsModule.NOTIFICATIONS else EmsModule.COMMUNICATION,
    subtitle = "${opsState.messages.size} Local Messages • ${uiState.notices.size} Announcements",
    onBackClick = onBackClick,
    onAddClick = {
      if (tab == "Messages") showMessageDialog = true else showNoticeDialog = true
    },
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    GlassTabBar(
      items = listOf("Messages", "Notices"),
      selectedItem = tab,
      labelFor = { it },
      onSelect = { tab = it },
      activeColor = glass.cyanGlow,
    )

    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search ${tab.lowercase()}...",
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (tab == "Messages") {
        val list = opsState.messages.filter {
          query.isBlank() || it.subject.contains(query, true) || it.body.contains(query, true) || it.senderName.contains(query, true)
        }
        if (list.isEmpty()) {
          item { EmptyModuleStateCard("No internal messages yet.", onActionClick = { showMessageDialog = true }, actionLabel = "Compose Local Message") }
        } else {
          items(list, key = { it.id }) { msg ->
            GlassCard(
              modifier = Modifier.fillMaxWidth(),
              glowColor = if (msg.isRead) glass.blueGlow.copy(alpha = 0.25f) else glass.cyanGlow.copy(alpha = 0.55f),
              contentPadding = PaddingValues(14.dp),
              onClick = { modulesViewModel.markMessageRead(msg) },
            ) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f).padding(end = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                      msg.subject,
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                      color = glass.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    StatusPill(if (msg.isRead) "Read" else "New", if (msg.isRead) glass.textSecondary else glass.cyanGlow)
                  }
                  Text("From ${msg.senderName} → To ${msg.recipientRole} • ${msg.dateLabel}", color = glass.goldAccent, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(msg.body, color = glass.textSecondary, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
                RecordActionButtons(onDelete = { modulesViewModel.deleteMessage(msg.id, instId) })
              }
            }
          }
        }
      } else {
        item {
          GlassOutlinedButton(
            text = "Send Local Reminder Notification",
            onClick = {
              val latest = uiState.notices.firstOrNull()
              sendLocalNotification(
                latest?.title ?: "EMS Offline Reminder",
                "${uiState.activeInstitution?.name ?: "EMS"} • ${latest?.category ?: "Academic Update"} (${latest?.dateLabel ?: "Today"})",
              )
            },
            leadingIcon = Icons.Rounded.NotificationsActive,
            accentColor = glass.goldAccent,
            modifier = Modifier.fillMaxWidth(),
          )
        }
        val list = uiState.notices.filter { query.isBlank() || it.title.contains(query, true) || it.category.contains(query, true) }
        items(list, key = { it.id }) { notice ->
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = glass.emeraldGlow.copy(alpha = if (notice.isRead) 0.25f else 0.55f),
            contentPadding = PaddingValues(14.dp),
            onClick = { mainViewModel.markNoticeRead(notice.id) },
          ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                Text(notice.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${notice.category} • ${notice.dateLabel}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              StatusPill(if (notice.isRead) "Read" else "Unread", if (notice.isRead) glass.emeraldGlow else glass.goldAccent)
              RecordActionButtons(onDelete = { mainViewModel.deleteNotice(notice.id) })
            }
          }
        }
      }
    }
  }

  if (showMessageDialog) {
    var sender by remember { mutableStateOf(uiState.currentUser?.fullName ?: "Principal") }
    var targetRole by remember { mutableStateOf("Teachers") }
    var subject by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(onDismissRequest = { showMessageDialog = false }, title = "New Internal Message") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = sender, onValueChange = { sender = it }, label = "Sender Name", leadingIcon = Icons.Rounded.Person)
        GlassTabBar(items = listOf("All", "Teachers", "Parents", "Students"), selectedItem = targetRole, labelFor = { it }, onSelect = { targetRole = it })
        GlassTextField(value = subject, onValueChange = { subject = it }, label = "Subject", leadingIcon = Icons.Rounded.Mail)
        GlassTextField(value = body, onValueChange = { body = it }, label = "Message Body")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showMessageDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Send Offline",
            onClick = {
              modulesViewModel.saveMessage(
                InternalMessageEntity(
                  id = "msg_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  senderName = sender.trim(),
                  recipientRole = targetRole,
                  subject = subject.trim(),
                  body = body.trim(),
                  dateLabel = "Dec 21, 2026",
                  isRead = false,
                  createdAt = System.currentTimeMillis(),
                )
              ) { res ->
                res.onSuccess {
                  showMessageDialog = false
                  isError = false
                  feedback = "Internal message saved locally."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (showNoticeDialog) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Announcement") }
    var dateLabel by remember { mutableStateOf("Dec 21, 2026") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(onDismissRequest = { showNoticeDialog = false }, title = "Post Local Announcement") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = title, onValueChange = { title = it }, label = "Announcement Title", leadingIcon = Icons.Rounded.Campaign)
        GlassTabBar(items = listOf("Announcement", "Exam", "Fee", "Holiday"), selectedItem = category, labelFor = { it }, onSelect = { category = it })
        GlassTextField(value = dateLabel, onValueChange = { dateLabel = it }, label = "Date")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showNoticeDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Publish",
            onClick = {
              mainViewModel.saveNotice(
                NoticeEntity(
                  id = "not_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  title = title.trim(),
                  category = category,
                  dateLabel = dateLabel.trim(),
                  accentHex = 0xFF00E5FF,
                  isRead = false,
                  createdAt = System.currentTimeMillis(),
                )
              ) { res ->
                res.onSuccess {
                  showNoticeDialog = false
                  isError = false
                  sendLocalNotification(title.trim(), "${uiState.activeInstitution?.name ?: "EMS"} • $category")
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
fun EventsModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val instId = uiState.activeInstitution?.id ?: ""

  var query by remember { mutableStateOf("") }
  var categoryFilter by remember { mutableStateOf("All") }
  var sortByTitle by remember { mutableStateOf(false) }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var showDialog by remember { mutableStateOf(false) }
  var editing by remember { mutableStateOf<EventEntity?>(null) }

  val events =
    remember(opsState.events, query, categoryFilter, sortByTitle) {
      opsState.events
        .filter { e ->
          (categoryFilter == "All" || e.category.equals(categoryFilter, true)) &&
            (query.isBlank() || e.title.contains(query, true) || e.venue.contains(query, true) || e.description.contains(query, true))
        }
        .let { if (sortByTitle) it.sortedBy { e -> e.title } else it.sortedByDescending { e -> e.createdAt } }
    }

  ModuleGlassScaffold(
    module = EmsModule.EVENTS,
    subtitle = "${events.size} Campus Events, Holidays & Sports",
    onBackClick = onBackClick,
    onAddClick = {
      editing = null
      showDialog = true
    },
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search event, venue or category...",
      filters = listOf("All", "Academic", "Holiday", "Sports", "Cultural"),
      selectedFilter = categoryFilter,
      onFilterSelect = { categoryFilter = it },
      sortLabel = if (sortByTitle) "Title" else "Recent",
      onToggleSort = { sortByTitle = !sortByTitle },
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (events.isEmpty()) {
        item { EmptyModuleStateCard("No events scheduled yet.", onActionClick = { showDialog = true }, actionLabel = "Add Event") }
      } else {
        items(events, key = { it.id }) { ev ->
          val tone =
            when (ev.category) {
              "Holiday" -> glass.goldAccent
              "Sports" -> glass.emeraldGlow
              "Cultural" -> glass.violetGlow
              else -> glass.cyanGlow
            }
          GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = tone.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              Column(modifier = Modifier.weight(1f).padding(end = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(
                    ev.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  StatusPill(ev.category, tone)
                }
                Text("${ev.dateLabel} • Venue: ${ev.venue}", color = tone, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (ev.description.isNotBlank()) {
                  Text(ev.description, color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
              }
              RecordActionButtons(
                onEdit = {
                  editing = ev
                  showDialog = true
                },
                onDelete = { modulesViewModel.deleteEvent(ev.id, instId) },
              )
            }
          }
        }
      }
    }
  }

  if (showDialog) {
    var title by remember { mutableStateOf(editing?.title ?: "") }
    var category by remember { mutableStateOf(editing?.category ?: "Academic") }
    var dateLabel by remember { mutableStateOf(editing?.dateLabel ?: "Jan 15, 2027") }
    var venue by remember { mutableStateOf(editing?.venue ?: "Main Auditorium") }
    var desc by remember { mutableStateOf(editing?.description ?: "") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(onDismissRequest = { showDialog = false }, title = if (editing == null) "Schedule Event / Holiday" else "Edit Event") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = title, onValueChange = { title = it }, label = "Event Title", leadingIcon = Icons.Rounded.Event)
        GlassTabBar(items = listOf("Academic", "Holiday", "Sports", "Cultural"), selectedItem = category, labelFor = { it }, onSelect = { category = it })
        GlassTextField(value = dateLabel, onValueChange = { dateLabel = it }, label = "Date")
        GlassTextField(value = venue, onValueChange = { venue = it }, label = "Venue / Location")
        GlassTextField(value = desc, onValueChange = { desc = it }, label = "Description")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              modulesViewModel.saveEvent(
                EventEntity(
                  id = editing?.id ?: "evt_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  title = title.trim(),
                  category = category,
                  dateLabel = dateLabel.trim(),
                  venue = venue.trim().ifBlank { "Campus" },
                  description = desc.trim(),
                  createdAt = editing?.createdAt ?: System.currentTimeMillis(),
                )
              ) { res ->
                res.onSuccess {
                  showDialog = false
                  isError = false
                  feedback = "Event saved to calendar."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
fun ComplaintsModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val instId = uiState.activeInstitution?.id ?: ""

  var query by remember { mutableStateOf("") }
  var statusFilter by remember { mutableStateOf("All") }
  var sortNewest by remember { mutableStateOf(true) }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var showDialog by remember { mutableStateOf(false) }
  var editing by remember { mutableStateOf<ComplaintEntity?>(null) }

  val list =
    remember(opsState.complaints, query, statusFilter, sortNewest) {
      opsState.complaints
        .filter { c ->
          (statusFilter == "All" || c.status.equals(statusFilter, true)) &&
            (query.isBlank() || c.subject.contains(query, true) || c.submittedBy.contains(query, true) || c.category.contains(query, true))
        }
        .let { if (sortNewest) it.sortedByDescending { c -> c.createdAt } else it.sortedBy { c -> c.subject } }
    }

  ModuleGlassScaffold(
    module = EmsModule.COMPLAINTS,
    subtitle = "${list.size} Complaints & Feedback Tickets",
    onBackClick = onBackClick,
    onAddClick = {
      editing = null
      showDialog = true
    },
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search subject, category or sender...",
      filters = listOf("All", "Open", "In Review", "Resolved"),
      selectedFilter = statusFilter,
      onFilterSelect = { statusFilter = it },
      sortLabel = if (sortNewest) "Newest" else "Subject",
      onToggleSort = { sortNewest = !sortNewest },
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (list.isEmpty()) {
        item { EmptyModuleStateCard("No complaints or feedback recorded.", onActionClick = { showDialog = true }, actionLabel = "Submit Feedback / Complaint") }
      } else {
        items(list, key = { it.id }) { cmp ->
          val tone =
            when (cmp.status) {
              "Resolved" -> glass.emeraldGlow
              "In Review" -> glass.goldAccent
              else -> glass.dangerGlow
            }
          GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = tone.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                      cmp.subject,
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                      color = glass.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    StatusPill(cmp.status, tone)
                  }
                  Text("${cmp.category} • By ${cmp.submittedBy} • ${cmp.dateLabel}", color = glass.cyanGlow, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(cmp.details, color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                  if (cmp.responseNote.isNotBlank()) {
                    Text("Admin Response: ${cmp.responseNote}", color = glass.emeraldGlow, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                  }
                }
                RecordActionButtons(
                  onEdit = {
                    editing = cmp
                    showDialog = true
                  },
                  onDelete = { modulesViewModel.deleteComplaint(cmp.id, instId) },
                )
              }
            }
          }
        }
      }
    }
  }

  if (showDialog) {
    var submittedBy by remember { mutableStateOf(editing?.submittedBy ?: uiState.currentUser?.fullName ?: "Parent") }
    var category by remember { mutableStateOf(editing?.category ?: "Facilities") }
    var subject by remember { mutableStateOf(editing?.subject ?: "") }
    var details by remember { mutableStateOf(editing?.details ?: "") }
    var status by remember { mutableStateOf(editing?.status ?: "Open") }
    var responseNote by remember { mutableStateOf(editing?.responseNote ?: "") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(
      onDismissRequest = { showDialog = false },
      title = if (editing == null) "Submit Complaint / Feedback" else "Update Ticket & Response",
    ) {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = submittedBy, onValueChange = { submittedBy = it }, label = "Submitted By", leadingIcon = Icons.Rounded.Person)
        GlassTabBar(items = listOf("Academics", "Transport", "Hostel", "Facilities", "Feedback"), selectedItem = category, labelFor = { it }, onSelect = { category = it })
        GlassTextField(value = subject, onValueChange = { subject = it }, label = "Subject", leadingIcon = Icons.Rounded.Feedback)
        GlassTextField(value = details, onValueChange = { details = it }, label = "Details")
        GlassTabBar(items = listOf("Open", "In Review", "Resolved"), selectedItem = status, labelFor = { it }, onSelect = { status = it })
        GlassTextField(value = responseNote, onValueChange = { responseNote = it }, label = "Official Response Note")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              modulesViewModel.saveComplaint(
                ComplaintEntity(
                  id = editing?.id ?: "cmp_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  submittedBy = submittedBy.trim().ifBlank { "Member" },
                  category = category,
                  subject = subject.trim(),
                  details = details.trim(),
                  status = status,
                  responseNote = responseNote.trim(),
                  dateLabel = editing?.dateLabel ?: "Dec 21, 2026",
                  createdAt = editing?.createdAt ?: System.currentTimeMillis(),
                )
              ) { res ->
                res.onSuccess {
                  showDialog = false
                  isError = false
                  feedback = "Complaint / feedback ticket saved."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}
