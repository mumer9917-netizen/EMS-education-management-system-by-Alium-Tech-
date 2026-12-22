package com.example.ui.screens.modules

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.AdmissionEntity
import com.example.data.local.entity.AttendanceRecordEntity
import com.example.domain.model.EmsModule
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTabBar
import com.example.ui.components.GlassTextField
import com.example.ui.theme.EmsColors
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.EmsModulesViewModel
import com.example.ui.viewmodel.EmsOperationsUiState
import com.example.ui.viewmodel.EmsWorkspaceUiState
import java.util.UUID

@Composable
fun AdmissionsModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val instId = uiState.activeInstitution?.id ?: "inst_school_01"

  var query by remember { mutableStateOf("") }
  var filter by remember { mutableStateOf("All") }
  var sortNewest by remember { mutableStateOf(true) }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var showDialog by remember { mutableStateOf(false) }
  var editing by remember { mutableStateOf<AdmissionEntity?>(null) }
  var deleteTarget by remember { mutableStateOf<AdmissionEntity?>(null) }

  val filtered =
    remember(opsState.admissions, query, filter, sortNewest) {
      opsState.admissions
        .filter { a ->
          (filter == "All" || a.status.equals(filter, true)) &&
            (query.isBlank() ||
              a.applicantName.contains(query, true) ||
              a.guardianName.contains(query, true) ||
              a.targetClass.contains(query, true))
        }
        .let { if (sortNewest) it.sortedByDescending { a -> a.createdAt } else it.sortedBy { a -> a.applicantName } }
    }

  ModuleGlassScaffold(
    module = EmsModule.ADMISSIONS,
    subtitle = "${opsState.admissions.size} Applications • Auto-enroll on approval",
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
      placeholder = "Search applicant, guardian or class...",
      filters = listOf("All", "Pending", "Enrolled", "Rejected"),
      selectedFilter = filter,
      onFilterSelect = { filter = it },
      sortLabel = if (sortNewest) "Newest" else "Name",
      onToggleSort = { sortNewest = !sortNewest },
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (filtered.isEmpty()) {
        item { EmptyModuleStateCard("No admission applications found.") }
      } else {
        items(filtered, key = { it.id }) { adm ->
          val tone =
            when (adm.status) {
              "Enrolled" -> glass.emeraldGlow
              "Rejected" -> EmsColors.CoralRed
              else -> glass.goldAccent
            }
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = tone.copy(alpha = 0.45f),
            contentPadding = PaddingValues(14.dp),
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(adm.applicantName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
                    StatusPill(adm.status, tone)
                  }
                  Text("${adm.targetClass} • Prev: ${adm.previousSchool}", color = glass.cyanGlow, style = MaterialTheme.typography.bodyMedium)
                  Text("Guardian: ${adm.guardianName} (${adm.phone}) • Docs: ${if (adm.documentsVerified) "Verified" else "Pending"}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
                RecordActionButtons(
                  onEdit = {
                    editing = adm
                    showDialog = true
                  },
                  onDelete = { deleteTarget = adm },
                )
              }

              if (adm.status == "Pending") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  GlassOutlinedButton(
                    text = if (adm.documentsVerified) "Verified" else "Verify Docs",
                    onClick = {
                      modulesViewModel.saveAdmission(adm.copy(documentsVerified = !adm.documentsVerified)) {
                        feedback = "Document verification updated for ${adm.applicantName}."
                      }
                    },
                    leadingIcon = Icons.Rounded.Verified,
                    accentColor = glass.cyanGlow,
                    modifier = Modifier.weight(1f),
                  )
                  GlassButton(
                    text = "Approve & Enroll",
                    onClick = {
                      modulesViewModel.approveAdmission(adm) { res ->
                        res.onSuccess {
                          isError = false
                          feedback = it
                        }
                      }
                    },
                    leadingIcon = Icons.Rounded.CheckCircle,
                    modifier = Modifier.weight(1.2f),
                  )
                  GlassOutlinedButton(
                    text = "Reject",
                    onClick = {
                      modulesViewModel.rejectAdmission(adm)
                      feedback = "Application rejected."
                    },
                    leadingIcon = Icons.Rounded.Close,
                    accentColor = EmsColors.CoralRed,
                    modifier = Modifier.weight(0.8f),
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  if (showDialog) {
    var name by remember { mutableStateOf(editing?.applicantName ?: "") }
    var guardian by remember { mutableStateOf(editing?.guardianName ?: "") }
    var phone by remember { mutableStateOf(editing?.phone ?: "") }
    var cls by remember { mutableStateOf(editing?.targetClass ?: "Class 10-A") }
    var prev by remember { mutableStateOf(editing?.previousSchool ?: "") }
    var docsOk by remember { mutableStateOf(editing?.documentsVerified ?: false) }
    var notes by remember { mutableStateOf(editing?.notes ?: "") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(
      onDismissRequest = { showDialog = false },
      title = if (editing == null) "New Admission Application" else "Edit Application",
    ) {
      Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = EmsColors.CoralRed, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = name, onValueChange = { name = it }, label = "Applicant Name", leadingIcon = Icons.Rounded.PersonAdd)
        GlassTextField(value = guardian, onValueChange = { guardian = it }, label = "Guardian Name")
        GlassTextField(value = phone, onValueChange = { phone = it }, label = "Phone Number")
        GlassTextField(value = cls, onValueChange = { cls = it }, label = "Target Class / Program")
        GlassTextField(value = prev, onValueChange = { prev = it }, label = "Previous Institution")
        GlassTextField(value = notes, onValueChange = { notes = it }, label = "Notes / Remarks")
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = docsOk, onCheckedChange = { docsOk = it })
          Text("Documents Verified", color = glass.textPrimary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              val item =
                AdmissionEntity(
                  id = editing?.id ?: "adm_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  applicantName = name.trim(),
                  guardianName = guardian.trim().ifBlank { "Parent" },
                  phone = phone.trim(),
                  targetClass = cls.trim().ifBlank { "Class 10-A" },
                  previousSchool = prev.trim(),
                  documentsVerified = docsOk,
                  status = editing?.status ?: "Pending",
                  appliedDate = editing?.appliedDate ?: "Dec 21, 2026",
                  notes = notes.trim(),
                  createdAt = editing?.createdAt ?: System.currentTimeMillis(),
                )
              modulesViewModel.saveAdmission(item) { res ->
                res.onSuccess {
                  showDialog = false
                  isError = false
                  feedback = "Admission application saved."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  deleteTarget?.let { target ->
    ConfirmDeleteDialog(
      title = "Delete Application?",
      message = "Remove application for ${target.applicantName}?",
      onConfirm = {
        modulesViewModel.deleteAdmission(target.id, instId)
        deleteTarget = null
        feedback = "Application deleted."
      },
      onDismiss = { deleteTarget = null },
    )
  }
}

@Composable
fun AttendanceModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val instId = uiState.activeInstitution?.id ?: "inst_school_01"

  var personTab by remember { mutableStateOf("Student") }
  var query by remember { mutableStateOf("") }
  var statusFilter by remember { mutableStateOf("All") }
  var feedback by remember { mutableStateOf<String?>(null) }

  var showMarkDialog by remember { mutableStateOf(false) }
  var editing by remember { mutableStateOf<AttendanceRecordEntity?>(null) }
  var deleteTarget by remember { mutableStateOf<AttendanceRecordEntity?>(null) }

  val scopedRecords =
    remember(opsState.attendance, personTab, query, statusFilter) {
      opsState.attendance.filter { r ->
        r.personType.equals(personTab, true) &&
          (statusFilter == "All" || r.status.equals(statusFilter, true)) &&
          (query.isBlank() || r.personName.contains(query, true) || r.classOrDept.contains(query, true))
      }
    }

  val presentCount = scopedRecords.count { it.status == "Present" }
  val rate = if (scopedRecords.isEmpty()) 96f else (presentCount * 100f / scopedRecords.size)

  ModuleGlassScaffold(
    module = EmsModule.ATTENDANCE,
    subtitle = "${scopedRecords.size} $personTab entries • ${rate.toInt()}% Present",
    onBackClick = onBackClick,
    onAddClick = {
      editing = null
      showMarkDialog = true
    },
    feedbackMessage = feedback,
    onDismissFeedback = { feedback = null },
  ) {
    GlassTabBar(
      items = listOf("Student", "Staff"),
      selectedItem = personTab,
      labelFor = { "$it Attendance" },
      onSelect = { personTab = it },
    )

    GlassCard(
      modifier = Modifier.fillMaxWidth(),
      glowColor = glass.emeraldGlow.copy(alpha = 0.5f),
      contentPadding = PaddingValues(14.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
          Canvas(modifier = Modifier.size(64.dp)) {
            drawArc(Color.Gray.copy(alpha = 0.25f), 0f, 360f, false, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
            drawArc(EmsColors.EmeraldGlow, -90f, 3.6f * rate, false, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
          }
          Text("${rate.toInt()}%", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
        }
        Column(modifier = Modifier.weight(1f)) {
          Text("Daily Attendance Analytics", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
          Text(
            "Present: $presentCount • Absent: ${scopedRecords.count { it.status == "Absent" }} • Late: ${scopedRecords.count { it.status == "Late" }}",
            style = MaterialTheme.typography.bodySmall,
            color = glass.textSecondary,
          )
        }
      }
    }

    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search $personTab name or class...",
      filters = listOf("All", "Present", "Absent", "Late", "Leave"),
      selectedFilter = statusFilter,
      onFilterSelect = { statusFilter = it },
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (scopedRecords.isEmpty()) {
        item { EmptyModuleStateCard("No attendance entries for $personTab yet.") }
      } else {
        items(scopedRecords, key = { it.id }) { rec ->
          val pillColor =
            when (rec.status) {
              "Present" -> glass.emeraldGlow
              "Late" -> glass.goldAccent
              "Leave" -> glass.cyanGlow
              else -> EmsColors.CoralRed
            }
          GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = pillColor.copy(alpha = 0.35f), contentPadding = PaddingValues(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(rec.personName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = glass.textPrimary)
                  StatusPill(rec.status, pillColor)
                }
                Text("${rec.classOrDept} • ${rec.dateLabel}", style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
                if (rec.remarks.isNotBlank()) {
                  Text(rec.remarks, style = MaterialTheme.typography.labelSmall, color = glass.cyanGlow)
                }
              }
              RecordActionButtons(
                onEdit = {
                  editing = rec
                  showMarkDialog = true
                },
                onDelete = { deleteTarget = rec },
              )
            }
          }
        }
      }
    }
  }

  if (showMarkDialog) {
    val defaultName =
      if (personTab == "Student") uiState.students.firstOrNull()?.fullName ?: ""
      else uiState.teachers.firstOrNull()?.fullName ?: ""
    val defaultDept =
      if (personTab == "Student") uiState.students.firstOrNull()?.className ?: "Class 10-A"
      else uiState.teachers.firstOrNull()?.department ?: "Faculty"

    var name by remember { mutableStateOf(editing?.personName ?: defaultName) }
    var dept by remember { mutableStateOf(editing?.classOrDept ?: defaultDept) }
    var dateLabel by remember { mutableStateOf(editing?.dateLabel ?: "Dec 21, 2026") }
    var status by remember { mutableStateOf(editing?.status ?: "Present") }
    var remarks by remember { mutableStateOf(editing?.remarks ?: "") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(
      onDismissRequest = { showMarkDialog = false },
      title = if (editing == null) "Mark $personTab Attendance" else "Edit Attendance",
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = EmsColors.CoralRed, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = name, onValueChange = { name = it }, label = "$personTab Full Name")
        GlassTextField(value = dept, onValueChange = { dept = it }, label = "Class / Department")
        GlassTextField(value = dateLabel, onValueChange = { dateLabel = it }, label = "Date")
        GlassTabBar(items = listOf("Present", "Absent", "Late", "Leave"), selectedItem = status, labelFor = { it }, onSelect = { status = it })
        GlassTextField(value = remarks, onValueChange = { remarks = it }, label = "Remarks")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showMarkDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              val item =
                AttendanceRecordEntity(
                  id = editing?.id ?: "att_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  personType = personTab,
                  personId = editing?.personId ?: "per_${UUID.randomUUID().toString().take(6)}",
                  personName = name.trim(),
                  classOrDept = dept.trim(),
                  dateLabel = dateLabel.trim(),
                  status = status,
                  remarks = remarks.trim(),
                  createdAt = editing?.createdAt ?: System.currentTimeMillis(),
                )
              modulesViewModel.markAttendance(item) { res ->
                res.onSuccess {
                  showMarkDialog = false
                  feedback = "Attendance saved for ${item.personName}."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  deleteTarget?.let { target ->
    ConfirmDeleteDialog(
      title = "Delete Attendance Entry?",
      message = "Remove record for ${target.personName} on ${target.dateLabel}?",
      onConfirm = {
        modulesViewModel.deleteAttendance(target.id, instId)
        deleteTarget = null
        feedback = "Attendance entry removed."
      },
      onDismiss = { deleteTarget = null },
    )
  }
}
