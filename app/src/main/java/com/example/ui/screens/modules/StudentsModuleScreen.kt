package com.example.ui.screens.modules

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.LocalDocumentEntity
import com.example.domain.model.EmsModule
import com.example.domain.model.Institution
import com.example.domain.model.StudentRecord
import com.example.ui.components.GlassBottomSheet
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
import com.example.util.LocalPhotoHelper
import com.example.util.WhatsAppShareHelper
import java.util.UUID

@Composable
fun StudentsModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  mainViewModel: EmsMainViewModel,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val inst = uiState.activeInstitution
  val instId = inst?.id ?: ""

  var query by remember { mutableStateOf("") }
  var statusFilter by remember { mutableStateOf("All") }
  var sortBy by remember { mutableStateOf("Name") }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var showFormDialog by remember { mutableStateOf(false) }
  var editingStudent by remember { mutableStateOf<StudentRecord?>(null) }
  var selectedProfile by remember { mutableStateOf<StudentRecord?>(null) }
  var deleteTarget by remember { mutableStateOf<StudentRecord?>(null) }

  val filtered =
    remember(uiState.students, query, statusFilter, sortBy) {
      uiState.students
        .filter { s ->
          (statusFilter == "All" || s.status.equals(statusFilter, ignoreCase = true)) &&
            (query.isBlank() ||
              s.fullName.contains(query, ignoreCase = true) ||
              s.rollNumber.contains(query, ignoreCase = true) ||
              s.className.contains(query, ignoreCase = true) ||
              s.guardianName.contains(query, ignoreCase = true))
        }
        .let { list ->
          when (sortBy) {
            "Score" -> list.sortedByDescending { it.overallScore }
            "Fee Due" -> list.sortedByDescending { it.feeDue }
            "Roll" -> list.sortedBy { it.rollNumber }
            else -> list.sortedBy { it.fullName }
          }
        }
    }

  ModuleGlassScaffold(
    module = EmsModule.STUDENTS,
    subtitle = "${filtered.size} records • ${inst?.name ?: "No Institution Selected"}",
    onBackClick = onBackClick,
    onAddClick = {
      editingStudent = null
      showFormDialog = true
    },
    addButtonLabel = "Add Student",
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search student name, roll #, class...",
      filters = listOf("All", "Active", "Transferred", "Withdrawn"),
      selectedFilter = statusFilter,
      onFilterSelect = { statusFilter = it },
      sortLabel = sortBy,
      onToggleSort = {
        sortBy =
          when (sortBy) {
            "Name" -> "Roll"
            "Roll" -> "Score"
            "Score" -> "Fee Due"
            else -> "Name"
          }
      },
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (filtered.isEmpty()) {
        item {
          EmptyModuleStateCard(
            message = "No student records found for this filter.",
            onActionClick = {
              editingStudent = null
              showFormDialog = true
            },
            actionLabel = "Enroll New Student",
          )
        }
      } else {
        items(filtered, key = { it.id }) { student ->
          val statusColor =
            when (student.status.lowercase()) {
              "active" -> glass.emeraldGlow
              "transferred" -> glass.goldAccent
              else -> glass.dangerGlow
            }
          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            glowColor = glass.cyanGlow.copy(alpha = 0.45f),
            contentPadding = PaddingValues(14.dp),
            onClick = { selectedProfile = student },
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              ModuleAvatarBadge(student.fullName, glass.cyanGlow, photoPath = student.photoPath, size = 48.dp)
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(
                    text = student.fullName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  StatusPill(student.status, statusColor)
                }
                Text(
                  text = "${student.rollNumber} • ${student.className} • Fee: ${formatRs(student.monthlyFee)}/mo",
                  style = MaterialTheme.typography.bodyMedium,
                  color = glass.cyanGlow,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = "Guardian: ${student.guardianName} • Att: ${student.attendanceRate}% • Due: ${formatRs(student.feeDue)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = glass.textSecondary,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              RecordActionButtons(
                onEdit = {
                  editingStudent = student
                  showFormDialog = true
                },
                onDelete = { deleteTarget = student },
              )
            }
          }
        }
      }
    }
  }

  if (showFormDialog) {
    StudentFormDialog(
      existing = editingStudent,
      availableClasses = uiState.classes.map { it.name },
      onDismiss = { showFormDialog = false },
      onSave = { id, roll, name, cls, gName, gPhone, att, paid, due, score, status, photoPath, monthlyFee, gender, dob, address ->
        mainViewModel.saveStudent(
          id = id,
          rollNumber = roll,
          fullName = name,
          className = cls,
          guardianName = gName,
          guardianPhone = gPhone,
          attendanceRate = att,
          feePaid = paid,
          feeDue = due,
          overallScore = score,
          status = status,
          photoPath = photoPath,
          monthlyFee = monthlyFee,
          gender = gender,
          dateOfBirth = dob,
          address = address,
        ) { res ->
          res
            .onSuccess {
              showFormDialog = false
              isError = false
              feedback = "Student record saved to offline database."
            }
            .onFailure {
              isError = true
              feedback = it.message
            }
        }
      },
    )
  }

  selectedProfile?.let { stu ->
    StudentProfileSheet(
      student = stu,
      institution = inst,
      opsState = opsState,
      instId = instId,
      mainViewModel = mainViewModel,
      modulesViewModel = modulesViewModel,
      onClose = { selectedProfile = null },
      onNotify = { msg, err ->
        isError = err
        feedback = msg
      },
    )
  }

  deleteTarget?.let { target ->
    ConfirmDeleteDialog(
      title = "Delete Student?",
      message = "Remove ${target.fullName} (${target.rollNumber}) from local database?",
      onConfirm = {
        mainViewModel.deleteStudent(target.id)
        deleteTarget = null
        isError = false
        feedback = "Deleted ${target.fullName}."
      },
      onDismiss = { deleteTarget = null },
    )
  }
}

@Composable
private fun StudentFormDialog(
  existing: StudentRecord?,
  availableClasses: List<String>,
  onDismiss: () -> Unit,
  onSave: (String, String, String, String, String, String, Int, Long, Long, Double, String, String, Long, String, String, String) -> Unit,
) {
  val context = LocalContext.current
  val glass = EmsThemeTokens.glass
  var roll by remember { mutableStateOf(existing?.rollNumber ?: "STU-${(200..999).random()}") }
  var name by remember { mutableStateOf(existing?.fullName ?: "") }
  var className by remember { mutableStateOf(existing?.className ?: availableClasses.firstOrNull() ?: "") }
  var guardianName by remember { mutableStateOf(existing?.guardianName ?: "") }
  var guardianPhone by remember { mutableStateOf(existing?.guardianPhone ?: "") }
  var gender by remember { mutableStateOf(existing?.gender ?: "Male") }
  var dob by remember { mutableStateOf(existing?.dateOfBirth ?: "") }
  var address by remember { mutableStateOf(existing?.address ?: "") }
  var monthlyFee by remember { mutableStateOf((existing?.monthlyFee ?: 5000L).toString()) }
  var attendance by remember { mutableStateOf((existing?.attendanceRate ?: 95).toString()) }
  var feePaid by remember { mutableStateOf((existing?.feePaid ?: 0L).toString()) }
  var feeDue by remember { mutableStateOf((existing?.feeDue ?: 5000L).toString()) }
  var score by remember { mutableStateOf((existing?.overallScore ?: 88.0).toString()) }
  var status by remember { mutableStateOf(existing?.status ?: "Active") }
  var photoPath by remember { mutableStateOf(existing?.photoPath ?: "") }
  var error by remember { mutableStateOf<String?>(null) }

  val photoPickerLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        LocalPhotoHelper.savePickedPhotoToInternalStorage(context, uri, "stu")
          .onSuccess { photoPath = it }
          .onFailure { error = it.message }
      }
    }

  GlassDialog(
    onDismissRequest = onDismiss,
    title = if (existing == null) "Student Admission Card" else "Edit Student Record",
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().heightIn(max = 470.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (error != null) Text(error!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
      StudentPhotoPickerRow(
        name = name,
        photoPath = photoPath,
        accent = glass.cyanGlow,
        onPickPhoto = {
          photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onClearPhoto = { photoPath = "" },
      )
      GlassTextField(value = roll, onValueChange = { roll = it }, label = "Roll Number", leadingIcon = Icons.Rounded.Badge)
      GlassTextField(value = name, onValueChange = { name = it }, label = "Student Full Name", leadingIcon = Icons.Rounded.Person)
      GlassTabBar(items = listOf("Male", "Female", "Other"), selectedItem = gender, labelFor = { it }, onSelect = { gender = it })
      GlassTextField(value = className, onValueChange = { className = it }, label = "Class / Batch", leadingIcon = Icons.Rounded.Class)
      GlassTextField(value = guardianName, onValueChange = { guardianName = it }, label = "Father / Guardian Name", leadingIcon = Icons.Rounded.Person)
      GlassTextField(value = guardianPhone, onValueChange = { guardianPhone = it }, label = "Guardian Phone", leadingIcon = Icons.Rounded.Phone)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassTextField(value = dob, onValueChange = { dob = it }, label = "DOB (e.g. 14 Mar 2010)", leadingIcon = Icons.Rounded.Cake, modifier = Modifier.weight(1f))
        GlassTextField(
          value = monthlyFee,
          onValueChange = { monthlyFee = it.filter(Char::isDigit) },
          label = "Monthly Fee",
          leadingIcon = Icons.Rounded.Payments,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f),
        )
      }
      GlassTextField(value = address, onValueChange = { address = it }, label = "Home Address", leadingIcon = Icons.Rounded.LocationOn)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassTextField(
          value = attendance,
          onValueChange = { attendance = it.filter(Char::isDigit) },
          label = "Att %",
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f),
        )
        GlassTextField(
          value = score,
          onValueChange = { score = it },
          label = "Score %",
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          modifier = Modifier.weight(1f),
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassTextField(
          value = feePaid,
          onValueChange = { feePaid = it.filter(Char::isDigit) },
          label = "Fee Paid",
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f),
        )
        GlassTextField(
          value = feeDue,
          onValueChange = { feeDue = it.filter(Char::isDigit) },
          label = "Fee Due",
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          modifier = Modifier.weight(1f),
        )
      }
      GlassTabBar(
        items = listOf("Active", "Transferred", "Withdrawn"),
        selectedItem = status,
        labelFor = { it },
        onSelect = { status = it },
      )
      Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassOutlinedButton(text = "Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
        GlassButton(
          text = "Save",
          onClick = {
            if (name.trim().length < 2 || roll.isBlank()) {
              error = "Enter a valid student name and roll number."
            } else {
              onSave(
                existing?.id ?: "",
                roll,
                name,
                className,
                guardianName,
                guardianPhone,
                attendance.toIntOrNull() ?: 95,
                feePaid.toLongOrNull() ?: 0L,
                feeDue.toLongOrNull() ?: 0L,
                score.toDoubleOrNull() ?: 85.0,
                status,
                photoPath,
                monthlyFee.toLongOrNull() ?: 5000L,
                gender,
                dob,
                address,
              )
            }
          },
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun StudentProfileSheet(
  student: StudentRecord,
  institution: Institution?,
  opsState: EmsOperationsUiState,
  instId: String,
  mainViewModel: EmsMainViewModel,
  modulesViewModel: EmsModulesViewModel,
  onClose: () -> Unit,
  onNotify: (String, Boolean) -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val context = LocalContext.current
  var tab by remember { mutableStateOf("Overview") }
  var promoteClass by remember { mutableStateOf(student.className) }
  var showPromoteDialog by remember { mutableStateOf(false) }

  val studentMarks = opsState.examMarks.filter { it.studentId == student.id || it.studentName.equals(student.fullName, true) }
  val studentDocs = opsState.documents.filter { it.ownerId == student.id }

  val docPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        val doc =
          LocalDocumentEntity(
            id = "doc_${UUID.randomUUID().toString().take(8)}",
            institutionId = instId,
            ownerId = student.id,
            ownerType = "Student",
            title = uri.lastPathSegment?.substringAfterLast('/') ?: "Student_Document.pdf",
            mimeType = "application/pdf",
            fileUriOrPath = uri.toString(),
            dateLabel = "Dec 22, 2026",
            createdAt = System.currentTimeMillis(),
          )
        modulesViewModel.saveLocalDocument(doc) { res ->
          res.onSuccess { onNotify("Document attached locally to ${student.fullName}.", false) }
        }
      }
    }

  GlassBottomSheet(onDismissRequest = onClose, title = "${student.fullName} (${student.rollNumber})") {
    GlassTabBar(
      items = listOf("Overview", "History", "Documents"),
      selectedItem = tab,
      labelFor = { it },
      onSelect = { tab = it },
    )
    Column(
      modifier = Modifier.fillMaxWidth().heightIn(max = 500.dp).verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      when (tab) {
        "Overview" -> {
          GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
              ModuleAvatarBadge(student.fullName, glass.cyanGlow, photoPath = student.photoPath, size = 64.dp)
              Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Class: ${student.className} • ${student.gender} • ${student.status}", color = glass.cyanGlow, fontWeight = FontWeight.Bold)
                if (student.dateOfBirth.isNotBlank()) {
                  Text("DOB: ${student.dateOfBirth}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Text("Guardian: ${student.guardianName} (${student.guardianPhone})", color = glass.textPrimary)
                if (student.address.isNotBlank()) {
                  Text("Address: ${student.address}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Text("Attendance: ${student.attendanceRate}% • Score: ${student.overallScore}%", color = glass.emeraldGlow)
                Text("Monthly Fee: ${formatRs(student.monthlyFee)} • Paid: ${formatRs(student.feePaid)} • Due: ${formatRs(student.feeDue)}", color = glass.goldAccent, style = MaterialTheme.typography.bodySmall)
              }
            }
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassOutlinedButton(
              text = "WhatsApp",
              onClick = {
                val msg = WhatsAppShareHelper.buildStudentProfileMessage(institution, student)
                WhatsAppShareHelper.shareTextToWhatsApp(context, student.guardianPhone, msg)
                  .onSuccess { onNotify(it, false) }
                  .onFailure { onNotify(it.message ?: "Unable to open WhatsApp.", true) }
              },
              leadingIcon = Icons.AutoMirrored.Rounded.Send,
              accentColor = glass.emeraldGlow,
              modifier = Modifier.weight(1f).testTag("whatsapp_student_button"),
            )
            GlassOutlinedButton(
              text = "Promote",
              onClick = { showPromoteDialog = true },
              leadingIcon = Icons.Rounded.SwapHoriz,
              accentColor = glass.goldAccent,
              modifier = Modifier.weight(1f),
            )
          }
          GlassButton(text = "Done", onClick = onClose, modifier = Modifier.fillMaxWidth())
        }
        "History" -> {
          if (studentMarks.isEmpty()) {
            Text("No exam marks recorded yet for ${student.fullName}.", color = glass.textSecondary)
          } else {
            studentMarks.forEach { mk ->
              GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text("${mk.examTitle} • ${mk.subjectName}", color = glass.textPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(mk.remarks, color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  }
                  Text("${mk.obtainedMarks}/${mk.maxMarks} (${mk.grade})", color = glass.emeraldGlow, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
        "Documents" -> {
          GlassOutlinedButton(
            text = "Attach Local Document (PDF / Image)",
            onClick = { docPicker.launch(arrayOf("application/pdf", "image/*")) },
            leadingIcon = Icons.Rounded.AttachFile,
            accentColor = glass.cyanGlow,
            modifier = Modifier.fillMaxWidth(),
          )
          if (studentDocs.isEmpty()) {
            Text("No local documents attached yet.", color = glass.textSecondary)
          } else {
            studentDocs.forEach { d ->
              GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f)) {
                    Text(d.title, color = glass.textPrimary, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Saved ${d.dateLabel}", color = glass.textSecondary, style = MaterialTheme.typography.labelSmall)
                  }
                  IconButton(onClick = { modulesViewModel.deleteLocalDocument(d.id, instId) }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete document", tint = glass.dangerGlow)
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showPromoteDialog) {
    var targetStatus by remember { mutableStateOf("Active") }
    GlassDialog(onDismissRequest = { showPromoteDialog = false }, title = "Promote / Transfer / Withdraw") {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassTextField(value = promoteClass, onValueChange = { promoteClass = it }, label = "Target Class / Section")
        GlassTabBar(
          items = listOf("Active", "Transferred", "Withdrawn"),
          selectedItem = targetStatus,
          labelFor = { it },
          onSelect = { targetStatus = it },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showPromoteDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Confirm",
            onClick = {
              mainViewModel.promoteOrTransferStudent(student.id, promoteClass, targetStatus) { res ->
                showPromoteDialog = false
                onClose()
                res.onSuccess { onNotify("Updated ${student.fullName} to $promoteClass ($targetStatus).", false) }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}
