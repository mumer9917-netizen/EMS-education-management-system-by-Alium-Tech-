package com.example.ui.screens.modules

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
import com.example.data.local.entity.CourseEntity
import com.example.data.local.entity.DepartmentProgramEntity
import com.example.data.local.entity.SubjectEntity
import com.example.data.local.entity.TimetableSlotEntity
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
import java.util.UUID

@Composable
fun AcademicsModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  mainViewModel: EmsMainViewModel,
  modulesViewModel: EmsModulesViewModel,
  initialTab: String = "Classes",
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val instId = uiState.activeInstitution?.id ?: ""

  var tab by remember { mutableStateOf(initialTab) }
  var query by remember { mutableStateOf("") }
  var feedback by remember { mutableStateOf<String?>(null) }

  var showClassDialog by remember { mutableStateOf(false) }
  var showSubjectDialog by remember { mutableStateOf(false) }
  var showCourseDialog by remember { mutableStateOf(false) }
  var showDeptDialog by remember { mutableStateOf(false) }

  ModuleGlassScaffold(
    module = EmsModule.ACADEMICS,
    subtitle = "${uiState.classes.size} Classes • ${uiState.subjects.size} Subjects • ${uiState.courses.size} Courses",
    onBackClick = onBackClick,
    onAddClick = {
      when (tab) {
        "Classes" -> showClassDialog = true
        "Subjects" -> showSubjectDialog = true
        "Courses" -> showCourseDialog = true
        else -> showDeptDialog = true
      }
    },
    feedbackMessage = feedback,
    onDismissFeedback = { feedback = null },
  ) {
    GlassTabBar(
      items = listOf("Classes", "Subjects", "Courses", "Programs"),
      selectedItem = tab,
      labelFor = { it },
      onSelect = { tab = it },
      activeColor = glass.violetGlow,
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
      when (tab) {
        "Classes" -> {
          val list = uiState.classes.filter { query.isBlank() || it.name.contains(query, true) }
          items(list, key = { it.id }) { cls ->
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.violetGlow.copy(alpha = 0.4f), contentPadding = PaddingValues(14.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(cls.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
                  Text("Section / Level: ${cls.sectionName} • Capacity: ${cls.capacity}", color = glass.textSecondary)
                }
                RecordActionButtons(onDelete = { mainViewModel.deleteClass(cls.id) })
              }
            }
          }
        }

        "Subjects" -> {
          val list = uiState.subjects.filter { query.isBlank() || it.name.contains(query, true) || it.code.contains(query, true) }
          items(list, key = { it.id }) { sub ->
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.cyanGlow.copy(alpha = 0.4f), contentPadding = PaddingValues(14.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("${sub.name} (${sub.code})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
                  Text("Credit Hours: ${sub.creditHours}", color = glass.textSecondary)
                }
                RecordActionButtons(onDelete = { mainViewModel.deleteSubject(sub.id) })
              }
            }
          }
        }

        "Courses" -> {
          val list = uiState.courses.filter { query.isBlank() || it.title.contains(query, true) || it.code.contains(query, true) }
          items(list, key = { it.id }) { crs ->
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.goldAccent.copy(alpha = 0.4f), contentPadding = PaddingValues(14.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("${crs.title} (${crs.code})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
                  Text("${crs.department} • ${crs.credits} Credits", color = glass.textSecondary)
                }
                RecordActionButtons(onDelete = { mainViewModel.deleteCourse(crs.id) })
              }
            }
          }
        }

        else -> {
          val list = opsState.departmentsPrograms.filter { query.isBlank() || it.name.contains(query, true) }
          items(list, key = { it.id }) { dp ->
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.emeraldGlow.copy(alpha = 0.4f), contentPadding = PaddingValues(14.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(dp.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
                  Text("${dp.programType} • Head: ${dp.headName} • ${dp.semesterOrDuration}", color = glass.textSecondary)
                }
                RecordActionButtons(onDelete = { modulesViewModel.deleteDepartmentProgram(dp.id, instId) })
              }
            }
          }
        }
      }
    }
  }

  if (showClassDialog) {
    var name by remember { mutableStateOf("") }
    var grade by remember { mutableStateOf("Grade 10") }
    var section by remember { mutableStateOf("Section A") }
    var cap by remember { mutableStateOf("40") }
    GlassDialog(onDismissRequest = { showClassDialog = false }, title = "Add Class & Section") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassTextField(value = name, onValueChange = { name = it }, label = "Class Name (e.g. Class 12-A)")
        GlassTextField(value = grade, onValueChange = { grade = it }, label = "Level / Batch")
        GlassTextField(value = section, onValueChange = { section = it }, label = "Section Name")
        GlassTextField(value = cap, onValueChange = { cap = it.filter(Char::isDigit) }, label = "Capacity", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showClassDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              mainViewModel.saveClassAndSection("", name, grade, cap.toIntOrNull() ?: 40, section) { res ->
                res.onSuccess {
                  showClassDialog = false
                  feedback = "Class & section saved."
                }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (showSubjectDialog) {
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var credits by remember { mutableStateOf("4") }
    val firstClassId = uiState.classEntities.firstOrNull()?.id ?: ""
    GlassDialog(onDismissRequest = { showSubjectDialog = false }, title = "Add Subject") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassTextField(value = name, onValueChange = { name = it }, label = "Subject Name")
        GlassTextField(value = code, onValueChange = { code = it }, label = "Subject Code")
        GlassTextField(value = credits, onValueChange = { credits = it.filter(Char::isDigit) }, label = "Credit Hours", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showSubjectDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              mainViewModel.saveSubject(
                SubjectEntity("sub_${UUID.randomUUID().toString().take(8)}", instId, firstClassId, name.trim(), code.trim().ifBlank { "SUB-101" }, credits.toIntOrNull() ?: 3, System.currentTimeMillis())
              ) { res ->
                res.onSuccess {
                  showSubjectDialog = false
                  feedback = "Subject saved."
                }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (showCourseDialog) {
    var code by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var dept by remember { mutableStateOf("Computer Science") }
    var credits by remember { mutableStateOf("3") }
    GlassDialog(onDismissRequest = { showCourseDialog = false }, title = "Add Course") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassTextField(value = code, onValueChange = { code = it }, label = "Course Code")
        GlassTextField(value = title, onValueChange = { title = it }, label = "Course Title")
        GlassTextField(value = dept, onValueChange = { dept = it }, label = "Department")
        GlassTextField(value = credits, onValueChange = { credits = it.filter(Char::isDigit) }, label = "Credits", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showCourseDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              mainViewModel.saveCourse(
                CourseEntity("crs_${UUID.randomUUID().toString().take(8)}", instId, code.trim(), title.trim(), dept.trim(), null, credits.toIntOrNull() ?: 3, System.currentTimeMillis())
              ) { res ->
                res.onSuccess {
                  showCourseDialog = false
                  feedback = "Course saved."
                }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (showDeptDialog) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Department") }
    var head by remember { mutableStateOf("") }
    var dur by remember { mutableStateOf("4 Years / 8 Semesters") }
    GlassDialog(onDismissRequest = { showDeptDialog = false }, title = "Add Department / Program") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassTabBar(items = listOf("Department", "Program", "Semester"), selectedItem = type, labelFor = { it }, onSelect = { type = it })
        GlassTextField(value = name, onValueChange = { name = it }, label = "Name")
        GlassTextField(value = head, onValueChange = { head = it }, label = "Department Head / Coordinator")
        GlassTextField(value = dur, onValueChange = { dur = it }, label = "Duration / Semester")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showDeptDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              modulesViewModel.saveDepartmentProgram(
                DepartmentProgramEntity("dp_${UUID.randomUUID().toString().take(8)}", instId, name.trim(), type, head.trim(), dur.trim(), System.currentTimeMillis())
              ) { res ->
                res.onSuccess {
                  showDeptDialog = false
                  feedback = "$type saved."
                }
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
fun TimetableModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val instId = uiState.activeInstitution?.id ?: ""

  val days = listOf("All", "Mon", "Tue", "Wed", "Thu", "Fri")
  var selectedDay by remember { mutableStateOf("All") }
  var query by remember { mutableStateOf("") }
  var feedback by remember { mutableStateOf<String?>(null) }

  var showDialog by remember { mutableStateOf(false) }
  var editing by remember { mutableStateOf<TimetableSlotEntity?>(null) }

  val filtered =
    remember(opsState.timetableSlots, selectedDay, query) {
      opsState.timetableSlots.filter { slot ->
        (selectedDay == "All" || slot.dayOfWeek.equals(selectedDay, true)) &&
          (query.isBlank() ||
            slot.subjectName.contains(query, true) ||
            slot.teacherName.contains(query, true) ||
            slot.className.contains(query, true) ||
            slot.roomName.contains(query, true))
      }
    }

  ModuleGlassScaffold(
    module = EmsModule.TIMETABLE,
    subtitle = "${filtered.size} Scheduled Periods • Rooms & Faculty",
    onBackClick = onBackClick,
    onAddClick = {
      editing = null
      showDialog = true
    },
    feedbackMessage = feedback,
    onDismissFeedback = { feedback = null },
  ) {
    GlassTabBar(items = days, selectedItem = selectedDay, labelFor = { it }, onSelect = { selectedDay = it }, activeColor = glass.cyanGlow)

    ModuleSearchFilterBar(query = query, onQueryChange = { query = it }, placeholder = "Filter class, teacher or room...")

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (filtered.isEmpty()) {
        item { EmptyModuleStateCard("No timetable slots for $selectedDay.") }
      } else {
        items(filtered, key = { it.id }) { slot ->
          GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.cyanGlow.copy(alpha = 0.4f), contentPadding = PaddingValues(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
              Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(
                    slot.subjectName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  StatusPill("${slot.dayOfWeek} • ${slot.timeSlot}", glass.goldAccent)
                }
                Text("${slot.className} • ${slot.teacherName}", color = glass.cyanGlow, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Room: ${slot.roomName}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
              RecordActionButtons(
                onEdit = {
                  editing = slot
                  showDialog = true
                },
                onDelete = { modulesViewModel.deleteTimetableSlot(slot.id, instId) },
              )
            }
          }
        }
      }
    }
  }

  if (showDialog) {
    var day by remember { mutableStateOf(editing?.dayOfWeek ?: "Mon") }
    var time by remember { mutableStateOf(editing?.timeSlot ?: "08:00 - 09:00") }
    var cls by remember { mutableStateOf(editing?.className ?: uiState.classes.firstOrNull()?.name ?: "") }
    var subj by remember { mutableStateOf(editing?.subjectName ?: "") }
    var teacher by remember { mutableStateOf(editing?.teacherName ?: uiState.teachers.firstOrNull()?.fullName ?: "") }
    var room by remember { mutableStateOf(editing?.roomName ?: "Room 101") }

    GlassDialog(
      onDismissRequest = { showDialog = false },
      title = if (editing == null) "Schedule Period" else "Edit Period",
    ) {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassTabBar(items = listOf("Mon", "Tue", "Wed", "Thu", "Fri"), selectedItem = day, labelFor = { it }, onSelect = { day = it })
        GlassTextField(value = time, onValueChange = { time = it }, label = "Time Slot")
        GlassTextField(value = cls, onValueChange = { cls = it }, label = "Class / Section")
        GlassTextField(value = subj, onValueChange = { subj = it }, label = "Subject")
        GlassTextField(value = teacher, onValueChange = { teacher = it }, label = "Assigned Teacher")
        GlassTextField(value = room, onValueChange = { room = it }, label = "Room / Lab")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              modulesViewModel.saveTimetableSlot(
                TimetableSlotEntity(
                  id = editing?.id ?: "tt_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  dayOfWeek = day,
                  timeSlot = time.trim(),
                  className = cls.trim(),
                  subjectName = subj.trim(),
                  teacherName = teacher.trim(),
                  roomName = room.trim(),
                  createdAt = editing?.createdAt ?: System.currentTimeMillis(),
                )
              ) { res ->
                res.onSuccess {
                  showDialog = false
                  feedback = "Timetable slot saved."
                }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}
