package com.example.ui.screens.modules

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.StaffEntity
import com.example.data.local.entity.TeacherEntity
import com.example.domain.model.EmsModule
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTabBar
import com.example.ui.components.GlassTextField
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.EmsMainViewModel
import com.example.ui.viewmodel.EmsWorkspaceUiState
import java.util.UUID

@Composable
fun TeachersAndStaffModuleScreen(
  uiState: EmsWorkspaceUiState,
  mainViewModel: EmsMainViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val instId = uiState.activeInstitution?.id ?: ""

  var tab by remember { mutableStateOf("Teachers") }
  var query by remember { mutableStateOf("") }
  var sortAsc by remember { mutableStateOf(true) }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var editTeacher by remember { mutableStateOf<TeacherEntity?>(null) }
  var showTeacherDialog by remember { mutableStateOf(false) }
  var deleteTeacher by remember { mutableStateOf<TeacherEntity?>(null) }

  var editStaff by remember { mutableStateOf<StaffEntity?>(null) }
  var showStaffDialog by remember { mutableStateOf(false) }
  var deleteStaff by remember { mutableStateOf<StaffEntity?>(null) }

  val filteredTeachers =
    remember(uiState.teacherEntities, query, sortAsc) {
      uiState.teacherEntities
        .filter {
          query.isBlank() ||
            it.fullName.contains(query, true) ||
            it.department.contains(query, true) ||
            it.employeeCode.contains(query, true)
        }
        .let { if (sortAsc) it.sortedBy { t -> t.fullName } else it.sortedByDescending { t -> t.salary } }
    }

  val filteredStaff =
    remember(uiState.staffEntities, query, sortAsc) {
      uiState.staffEntities
        .filter {
          query.isBlank() ||
            it.fullName.contains(query, true) ||
            it.designation.contains(query, true) ||
            it.department.contains(query, true)
        }
        .let { if (sortAsc) it.sortedBy { s -> s.fullName } else it.sortedByDescending { s -> s.salary } }
    }

  ModuleGlassScaffold(
    module = EmsModule.TEACHERS,
    subtitle = "${uiState.teacherEntities.size} Faculty • ${uiState.staffEntities.size} Support Staff",
    onBackClick = onBackClick,
    onAddClick = {
      if (tab == "Teachers") {
        editTeacher = null
        showTeacherDialog = true
      } else {
        editStaff = null
        showStaffDialog = true
      }
    },
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    GlassTabBar(
      items = listOf("Teachers", "Staff"),
      selectedItem = tab,
      labelFor = { it },
      onSelect = { tab = it },
      activeColor = glass.emeraldGlow,
    )

    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search ${tab.lowercase()} name, code, dept...",
      sortLabel = if (sortAsc) "Name" else "Salary",
      onToggleSort = { sortAsc = !sortAsc },
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (tab == "Teachers") {
        if (filteredTeachers.isEmpty()) {
          item { EmptyModuleStateCard("No teachers match this search.") }
        } else {
          items(filteredTeachers, key = { it.id }) { t ->
            GlassCard(
              modifier = Modifier.fillMaxWidth(),
              glowColor = glass.emeraldGlow.copy(alpha = 0.45f),
              contentPadding = PaddingValues(14.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                ModuleAvatarBadge(t.fullName, glass.emeraldGlow)
                Column(modifier = Modifier.weight(1f)) {
                  Text(t.fullName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text("${t.employeeCode} • ${t.department}", color = glass.emeraldGlow, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text("${t.qualification} • ${t.phone} • Salary: ${formatRs(t.salary)}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                RecordActionButtons(
                  onEdit = {
                    editTeacher = t
                    showTeacherDialog = true
                  },
                  onDelete = { deleteTeacher = t },
                )
              }
            }
          }
        }
      } else {
        if (filteredStaff.isEmpty()) {
          item { EmptyModuleStateCard("No staff members match this search.") }
        } else {
          items(filteredStaff, key = { it.id }) { s ->
            GlassCard(
              modifier = Modifier.fillMaxWidth(),
              glowColor = glass.goldAccent.copy(alpha = 0.45f),
              contentPadding = PaddingValues(14.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                ModuleAvatarBadge(s.fullName, glass.goldAccent)
                Column(modifier = Modifier.weight(1f)) {
                  Text(s.fullName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text("${s.employeeCode} • ${s.designation}", color = glass.goldAccent, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text("${s.department} • ${s.phone} • Salary: ${formatRs(s.salary)}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                RecordActionButtons(
                  onEdit = {
                    editStaff = s
                    showStaffDialog = true
                  },
                  onDelete = { deleteStaff = s },
                )
              }
            }
          }
        }
      }
    }
  }

  if (showTeacherDialog) {
    var code by remember { mutableStateOf(editTeacher?.employeeCode ?: "TCH-${(10..99).random()}") }
    var name by remember { mutableStateOf(editTeacher?.fullName ?: "") }
    var dept by remember { mutableStateOf(editTeacher?.department ?: "") }
    var qual by remember { mutableStateOf(editTeacher?.qualification ?: "") }
    var phone by remember { mutableStateOf(editTeacher?.phone ?: "") }
    var salary by remember { mutableStateOf((editTeacher?.salary ?: 85000L).toString()) }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(
      onDismissRequest = { showTeacherDialog = false },
      title = if (editTeacher == null) "Add Faculty Member" else "Edit Faculty Member",
    ) {
      Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = code, onValueChange = { code = it }, label = "Employee Code", leadingIcon = Icons.Rounded.Badge)
        GlassTextField(value = name, onValueChange = { name = it }, label = "Full Name", leadingIcon = Icons.Rounded.Person)
        GlassTextField(value = dept, onValueChange = { dept = it }, label = "Department / Subject", leadingIcon = Icons.Rounded.Work)
        GlassTextField(value = qual, onValueChange = { qual = it }, label = "Qualification", leadingIcon = Icons.Rounded.School)
        GlassTextField(value = phone, onValueChange = { phone = it }, label = "Phone", leadingIcon = Icons.Rounded.Phone)
        GlassTextField(value = salary, onValueChange = { salary = it.filter(Char::isDigit) }, label = "Monthly Salary (Rs.)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showTeacherDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              val item =
                TeacherEntity(
                  id = editTeacher?.id ?: "tch_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  userId = editTeacher?.userId,
                  employeeCode = code.trim(),
                  fullName = name.trim(),
                  department = dept.trim().ifBlank { "General" },
                  qualification = qual.trim().ifBlank { "M.Phil" },
                  phone = phone.trim(),
                  salary = salary.toLongOrNull() ?: 80000L,
                  createdAt = editTeacher?.createdAt ?: System.currentTimeMillis(),
                )
              mainViewModel.saveTeacher(item) { res ->
                res.onSuccess {
                  showTeacherDialog = false
                  isError = false
                  feedback = "Teacher record saved."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (showStaffDialog) {
    var code by remember { mutableStateOf(editStaff?.employeeCode ?: "STF-${(10..99).random()}") }
    var name by remember { mutableStateOf(editStaff?.fullName ?: "") }
    var desig by remember { mutableStateOf(editStaff?.designation ?: "") }
    var dept by remember { mutableStateOf(editStaff?.department ?: "") }
    var phone by remember { mutableStateOf(editStaff?.phone ?: "") }
    var salary by remember { mutableStateOf((editStaff?.salary ?: 60000L).toString()) }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(
      onDismissRequest = { showStaffDialog = false },
      title = if (editStaff == null) "Add Staff Member" else "Edit Staff Member",
    ) {
      Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = code, onValueChange = { code = it }, label = "Staff Code", leadingIcon = Icons.Rounded.Badge)
        GlassTextField(value = name, onValueChange = { name = it }, label = "Full Name", leadingIcon = Icons.Rounded.Person)
        GlassTextField(value = desig, onValueChange = { desig = it }, label = "Designation", leadingIcon = Icons.Rounded.Work)
        GlassTextField(value = dept, onValueChange = { dept = it }, label = "Department", leadingIcon = Icons.Rounded.School)
        GlassTextField(value = phone, onValueChange = { phone = it }, label = "Phone", leadingIcon = Icons.Rounded.Phone)
        GlassTextField(value = salary, onValueChange = { salary = it.filter(Char::isDigit) }, label = "Monthly Salary (Rs.)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showStaffDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              val item =
                StaffEntity(
                  id = editStaff?.id ?: "stf_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  userId = editStaff?.userId,
                  employeeCode = code.trim(),
                  fullName = name.trim(),
                  designation = desig.trim().ifBlank { "Administrator" },
                  department = dept.trim().ifBlank { "Operations" },
                  phone = phone.trim(),
                  salary = salary.toLongOrNull() ?: 55000L,
                  createdAt = editStaff?.createdAt ?: System.currentTimeMillis(),
                )
              mainViewModel.saveStaff(item) { res ->
                res.onSuccess {
                  showStaffDialog = false
                  isError = false
                  feedback = "Staff record saved."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  deleteTeacher?.let { t ->
    ConfirmDeleteDialog(
      title = "Delete Teacher?",
      message = "Remove ${t.fullName} from this institution?",
      onConfirm = {
        mainViewModel.deleteTeacher(t.id)
        deleteTeacher = null
        feedback = "Removed ${t.fullName}."
      },
      onDismiss = { deleteTeacher = null },
    )
  }

  deleteStaff?.let { s ->
    ConfirmDeleteDialog(
      title = "Delete Staff?",
      message = "Remove ${s.fullName} from this institution?",
      onConfirm = {
        mainViewModel.deleteStaff(s.id)
        deleteStaff = null
        feedback = "Removed ${s.fullName}."
      },
      onDismiss = { deleteStaff = null },
    )
  }
}
