package com.example.ui.screens.modules

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.AttendanceRecordEntity
import com.example.domain.model.EmsModule
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTabBar
import com.example.ui.components.GlassTextField
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.EmsModulesViewModel
import com.example.ui.viewmodel.EmsOperationsUiState
import com.example.ui.viewmodel.EmsWorkspaceUiState
import com.example.util.ReportExportManager
import com.example.util.WhatsAppShareHelper
import com.example.util.toPdfBrand
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private data class AttendanceSubjectRow(
  val personId: String,
  val name: String,
  val classOrDept: String,
  val subtitle: String,
  val photoPath: String,
  val phone: String = "",
)

@Composable
fun AttendanceModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val context = LocalContext.current
  val inst = uiState.activeInstitution
  val instId = inst?.id ?: ""

  val todayLabel = remember {
    SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())
  }
  var personTab by remember { mutableStateOf("Student") }
  var modeTab by remember { mutableStateOf("Mark Daily") }
  var selectedDate by remember { mutableStateOf("Dec 22, 2026") }
  var classFilter by remember { mutableStateOf("All") }
  var query by remember { mutableStateOf("") }
  var statusFilter by remember { mutableStateOf("All") }
  var feedback by remember { mutableStateOf<String?>(null) }

  var showManualDialog by remember { mutableStateOf(false) }
  var editing by remember { mutableStateOf<AttendanceRecordEntity?>(null) }
  var deleteTarget by remember { mutableStateOf<AttendanceRecordEntity?>(null) }

  val datePresets = remember(todayLabel) { listOf("Dec 22, 2026", "Dec 21, 2026", todayLabel).distinct() }

  val roster =
    remember(personTab, uiState.students, uiState.teacherEntities, uiState.staffEntities) {
      if (personTab == "Student") {
        uiState.students
          .filter { it.status.equals("Active", true) }
          .map {
            AttendanceSubjectRow(
              personId = it.id,
              name = it.fullName,
              classOrDept = it.className,
              subtitle = "${it.rollNumber} • ${it.className}",
              photoPath = it.photoPath,
              phone = it.guardianPhone,
            )
          }
      } else {
        val teachers =
          uiState.teacherEntities.map {
            AttendanceSubjectRow(
              personId = it.id,
              name = it.fullName,
              classOrDept = it.department,
              subtitle = "${it.employeeCode} • Faculty (${it.department})",
              photoPath = "",
              phone = it.phone,
            )
          }
        val staff =
          uiState.staffEntities.map {
            AttendanceSubjectRow(
              personId = it.id,
              name = it.fullName,
              classOrDept = it.department,
              subtitle = "${it.employeeCode} • ${it.designation}",
              photoPath = "",
              phone = it.phone,
            )
          }
        teachers + staff
      }
    }

  val classOptions = remember(roster) { listOf("All") + roster.map { it.classOrDept }.distinct().sorted() }

  val filteredRoster =
    remember(roster, classFilter, query) {
      roster.filter { row ->
        (classFilter == "All" || row.classOrDept.equals(classFilter, true)) &&
          (query.isBlank() || row.name.contains(query, true) || row.classOrDept.contains(query, true))
      }
    }

  val dateRecordsByPerson =
    remember(opsState.attendance, personTab, selectedDate) {
      opsState.attendance
        .filter { it.personType.equals(personTab, true) && it.dateLabel.equals(selectedDate, true) }
        .associateBy { it.personId }
    }

  val scopedRecords =
    remember(opsState.attendance, personTab, query, statusFilter) {
      opsState.attendance.filter { r ->
        r.personType.equals(personTab, true) &&
          (statusFilter == "All" || r.status.equals(statusFilter, true)) &&
          (query.isBlank() || r.personName.contains(query, true) || r.classOrDept.contains(query, true))
      }
    }

  val pdfLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
      if (uri != null) {
        val lines = mutableListOf("## $personTab Attendance Register ($selectedDate)", "")
        if (roster.isEmpty()) {
          lines += "No active $personTab records available."
        } else {
          roster.forEach { person ->
            val rec = dateRecordsByPerson[person.personId]
            val all = opsState.attendance.filter { it.personId == person.personId }
            val p = all.count { it.status == "Present" }
            val total = all.size.coerceAtLeast(1)
            val pctLabel = if (all.isEmpty()) "0%" else "${(p * 100) / total}%"
            lines += "${person.name} (${person.classOrDept}) | $selectedDate: ${rec?.status ?: "Unmarked"} | Overall: $pctLabel"
          }
        }
        ReportExportManager.writePdfToUri(
          context = context,
          uri = uri,
          title = "${personTab.uppercase()} ATTENDANCE REGISTER",
          subtitle = "Date: $selectedDate • Total Roster: ${roster.size}",
          lines = lines,
          brand = inst.toPdfBrand(),
        ).onSuccess { feedback = it }
      }
    }

  val dailyMarkedCount = dateRecordsByPerson.size
  val dailyPresentCount = dateRecordsByPerson.values.count { it.status == "Present" }
  val dailyRate =
    if (dailyMarkedCount > 0) (dailyPresentCount * 100f / dailyMarkedCount)
    else if (scopedRecords.isNotEmpty()) (scopedRecords.count { it.status == "Present" } * 100f / scopedRecords.size)
    else 0f

  ModuleGlassScaffold(
    module = EmsModule.ATTENDANCE,
    subtitle = "$personTab Register • $selectedDate • ${dailyRate.toInt()}% Present",
    onBackClick = onBackClick,
    onAddClick = {
      editing = null
      showManualDialog = true
    },
    addButtonLabel = "Manual Entry",
    feedbackMessage = feedback,
    onDismissFeedback = { feedback = null },
  ) {
    GlassTabBar(
      items = listOf("Student", "Staff"),
      selectedItem = personTab,
      labelFor = { "$it Attendance" },
      onSelect = {
        personTab = it
        classFilter = "All"
      },
    )

    GlassTabBar(
      items = listOf("Mark Daily", "Records Log", "Monthly Summary"),
      selectedItem = modeTab,
      labelFor = { it },
      onSelect = { modeTab = it },
      activeColor = glass.goldAccent,
    )

    // Summary Ring Card
    GlassCard(
      modifier = Modifier.fillMaxWidth(),
      glowColor = glass.emeraldGlow.copy(alpha = 0.5f),
      contentPadding = PaddingValues(14.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
          val emeraldColor = glass.emeraldGlow
          Canvas(modifier = Modifier.size(60.dp)) {
            drawArc(Color.Gray.copy(alpha = 0.25f), 0f, 360f, false, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
            drawArc(emeraldColor, -90f, 3.6f * dailyRate, false, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round))
          }
          Text("${dailyRate.toInt()}%", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text("$personTab Attendance • $selectedDate", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
          Text(
            "Present: $dailyPresentCount • Absent: ${dateRecordsByPerson.values.count { it.status == "Absent" }} • Late: ${dateRecordsByPerson.values.count { it.status == "Late" }} • Leave: ${dateRecordsByPerson.values.count { it.status == "Leave" }}",
            style = MaterialTheme.typography.bodySmall,
            color = glass.textSecondary,
          )
          Text(
            "Marked: $dailyMarkedCount / ${roster.size} ${personTab.lowercase()}s",
            style = MaterialTheme.typography.labelSmall,
            color = glass.cyanGlow,
          )
        }
      }
    }

    when (modeTab) {
      "Mark Daily" -> {
        // Date & Class chips + Bulk Mark All buttons
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          datePresets.forEach { d ->
            FilterChip(
              selected = selectedDate == d,
              onClick = { selectedDate = d },
              label = { Text(d) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = glass.cyanGlow.copy(alpha = 0.22f),
                selectedLabelColor = glass.cyanGlow,
              ),
            )
          }
          classOptions.forEach { cls ->
            FilterChip(
              selected = classFilter == cls,
              onClick = { classFilter = cls },
              label = { Text(if (cls == "All") "All Classes/Depts" else cls) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = glass.goldAccent.copy(alpha = 0.22f),
                selectedLabelColor = glass.goldAccent,
              ),
            )
          }
        }

        GlassTextField(
          value = selectedDate,
          onValueChange = { selectedDate = it },
          label = "Attendance Date",
          leadingIcon = Icons.Rounded.CalendarToday,
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassButton(
            text = "All Present",
            onClick = {
              val batch =
                filteredRoster.map { person ->
                  val existingId = dateRecordsByPerson[person.personId]?.id
                  AttendanceRecordEntity(
                    id = existingId ?: "att_${person.personId}_${selectedDate.replace(" ", "").replace(",", "")}",
                    institutionId = instId,
                    personType = personTab,
                    personId = person.personId,
                    personName = person.name,
                    classOrDept = person.classOrDept,
                    dateLabel = selectedDate,
                    status = "Present",
                    remarks = "Marked Present",
                    createdAt = System.currentTimeMillis(),
                  )
                }
              modulesViewModel.markBatchAttendance(batch) { res ->
                res.onSuccess { count -> feedback = "Marked $count ${personTab.lowercase()}s Present for $selectedDate." }
              }
            },
            leadingIcon = Icons.Rounded.CheckCircle,
            modifier = Modifier.weight(1f).testTag("mark_all_present_button"),
          )
          GlassOutlinedButton(
            text = "All Absent",
            onClick = {
              val batch =
                filteredRoster.map { person ->
                  val existingId = dateRecordsByPerson[person.personId]?.id
                  AttendanceRecordEntity(
                    id = existingId ?: "att_${person.personId}_${selectedDate.replace(" ", "").replace(",", "")}",
                    institutionId = instId,
                    personType = personTab,
                    personId = person.personId,
                    personName = person.name,
                    classOrDept = person.classOrDept,
                    dateLabel = selectedDate,
                    status = "Absent",
                    remarks = "Marked Absent",
                    createdAt = System.currentTimeMillis(),
                  )
                }
              modulesViewModel.markBatchAttendance(batch) { res ->
                res.onSuccess { count -> feedback = "Marked $count ${personTab.lowercase()}s Absent for $selectedDate." }
              }
            },
            leadingIcon = Icons.Rounded.Close,
            accentColor = glass.dangerGlow,
            modifier = Modifier.weight(0.9f),
          )
        }

        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(bottom = 16.dp),
        ) {
          if (filteredRoster.isEmpty()) {
            item { EmptyModuleStateCard("No active $personTab members found for $classFilter.") }
          } else {
            items(filteredRoster, key = { it.personId }) { person ->
              val currentStatus = dateRecordsByPerson[person.personId]?.status ?: "Unmarked"
              GlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = statusColorFor(currentStatus, glass).copy(alpha = 0.45f),
                contentPadding = PaddingValues(12.dp),
              ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                  ) {
                    ModuleAvatarBadge(person.name, glass.cyanGlow, photoPath = person.photoPath, size = 44.dp)
                    Column(modifier = Modifier.weight(1f)) {
                      Text(person.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      Text(person.subtitle, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    StatusPill(currentStatus, statusColorFor(currentStatus, glass))
                  }

                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Present", "Absent", "Late", "Leave").forEach { statusOption ->
                      val isSelected = currentStatus == statusOption
                      val tone = statusColorFor(statusOption, glass)
                      Box(
                        modifier =
                          Modifier.weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) tone.copy(alpha = 0.28f) else glass.glassSurface)
                            .border(
                              width = if (isSelected) 1.5.dp else 1.dp,
                              color = if (isSelected) tone else glass.glassBorderTop.copy(alpha = 0.25f),
                              shape = RoundedCornerShape(12.dp),
                            )
                            .clickable {
                              val existingId = dateRecordsByPerson[person.personId]?.id
                              modulesViewModel.markAttendance(
                                AttendanceRecordEntity(
                                  id = existingId ?: "att_${person.personId}_${selectedDate.replace(" ", "").replace(",", "")}",
                                  institutionId = instId,
                                  personType = personTab,
                                  personId = person.personId,
                                  personName = person.name,
                                  classOrDept = person.classOrDept,
                                  dateLabel = selectedDate,
                                  status = statusOption,
                                  remarks = "Marked $statusOption",
                                  createdAt = System.currentTimeMillis(),
                                )
                              ) { res ->
                                res.onSuccess {
                                  feedback = "${person.name}: $statusOption ($selectedDate)"
                                }
                              }
                            }
                            .padding(horizontal = 4.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                      ) {
                        Text(
                          text = statusOption,
                          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                          color = if (isSelected) tone else glass.textSecondary,
                          maxLines = 1,
                          softWrap = false,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }
                  }
                  if (currentStatus != "Unmarked") {
                    GlassOutlinedButton(
                      text = "Send $currentStatus on WhatsApp",
                      onClick = {
                        val msg =
                          WhatsAppShareHelper.buildAttendanceMessage(
                            inst = inst,
                            personName = person.name,
                            classOrDept = person.classOrDept,
                            dateLabel = selectedDate,
                            status = currentStatus,
                            remarks = dateRecordsByPerson[person.personId]?.remarks ?: "",
                          )
                        WhatsAppShareHelper.shareTextToWhatsApp(context, person.phone, msg)
                          .onSuccess { feedback = it }
                          .onFailure { feedback = it.message }
                      },
                      leadingIcon = Icons.AutoMirrored.Rounded.Send,
                      accentColor = glass.emeraldGlow,
                      modifier = Modifier.fillMaxWidth().testTag("whatsapp_attendance_button_${person.personId}"),
                    )
                  }
                }
              }
            }
          }
        }
      }

      "Records Log" -> {
        ModuleSearchFilterBar(
          query = query,
          onQueryChange = { query = it },
          placeholder = "Search $personTab name, class or date...",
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
              val pillColor = statusColorFor(rec.status, glass)
              GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = pillColor.copy(alpha = 0.35f), contentPadding = PaddingValues(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(
                      rec.personName,
                      style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                      color = glass.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f).padding(end = 8.dp),
                    )
                    StatusPill(rec.status, pillColor)
                  }
                  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text("${rec.classOrDept} • ${rec.dateLabel}", style = MaterialTheme.typography.bodySmall, color = glass.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      if (rec.remarks.isNotBlank()) {
                        Text(rec.remarks, style = MaterialTheme.typography.labelSmall, color = glass.cyanGlow, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      }
                    }
                    val matchedPhone =
                      roster.firstOrNull { it.personId == rec.personId || it.name.equals(rec.personName, true) }?.phone ?: ""
                    androidx.compose.material3.IconButton(
                      onClick = {
                        val msg =
                          WhatsAppShareHelper.buildAttendanceMessage(
                            inst = inst,
                            personName = rec.personName,
                            classOrDept = rec.classOrDept,
                            dateLabel = rec.dateLabel,
                            status = rec.status,
                            remarks = rec.remarks,
                          )
                        WhatsAppShareHelper.shareTextToWhatsApp(context, matchedPhone, msg)
                          .onSuccess { feedback = it }
                          .onFailure { feedback = it.message }
                      },
                    ) {
                      androidx.compose.material3.Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send on WhatsApp",
                        tint = glass.emeraldGlow,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                    RecordActionButtons(
                      onEdit = {
                        editing = rec
                        showManualDialog = true
                      },
                      onDelete = { deleteTarget = rec },
                    )
                  }
                }
              }
            }
          }
        }
      }

      else -> {
        GlassOutlinedButton(
          text = "Export $personTab Attendance PDF",
          onClick = { pdfLauncher.launch("${personTab}_Attendance_${selectedDate.replace(" ", "_")}.pdf") },
          leadingIcon = Icons.Rounded.PictureAsPdf,
          accentColor = glass.cyanGlow,
          modifier = Modifier.fillMaxWidth(),
        )
        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(bottom = 16.dp),
        ) {
          items(filteredRoster, key = { it.personId }) { person ->
            val history = opsState.attendance.filter { it.personId == person.personId && it.personType.equals(personTab, true) }
            val p = history.count { it.status == "Present" }
            val a = history.count { it.status == "Absent" }
            val l = history.count { it.status == "Late" }
            val lv = history.count { it.status == "Leave" }
            val pct = if (history.isEmpty()) 0 else ((p + l) * 100) / history.size
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.cyanGlow.copy(alpha = 0.35f), contentPadding = PaddingValues(12.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  ModuleAvatarBadge(person.name, glass.goldAccent, photoPath = person.photoPath, size = 40.dp)
                  Column(modifier = Modifier.weight(1f)) {
                    Text(person.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(person.subtitle, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  }
                  StatusPill("$pct%", if (pct >= 80) glass.emeraldGlow else glass.dangerGlow)
                }
                LinearProgressIndicator(
                  progress = { (pct / 100f).coerceIn(0f, 1f) },
                  modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                  color = if (pct >= 80) glass.emeraldGlow else glass.goldAccent,
                  trackColor = glass.glassBorderTop.copy(alpha = 0.2f),
                )
                Text("Days Logged: ${history.size} • Present: $p • Absent: $a • Late: $l • Leave: $lv", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
              }
            }
          }
        }
      }
    }
  }

  if (showManualDialog) {
    val defaultRow = roster.firstOrNull()
    var name by remember { mutableStateOf(editing?.personName ?: defaultRow?.name ?: "") }
    var dept by remember { mutableStateOf(editing?.classOrDept ?: defaultRow?.classOrDept ?: "") }
    var dateLabel by remember { mutableStateOf(editing?.dateLabel ?: selectedDate) }
    var status by remember { mutableStateOf(editing?.status ?: "Present") }
    var remarks by remember { mutableStateOf(editing?.remarks ?: "") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(
      onDismissRequest = { showManualDialog = false },
      title = if (editing == null) "Manual $personTab Attendance" else "Edit Attendance",
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = name, onValueChange = { name = it }, label = "$personTab Full Name")
        GlassTextField(value = dept, onValueChange = { dept = it }, label = "Class / Department")
        GlassTextField(value = dateLabel, onValueChange = { dateLabel = it }, label = "Date")
        GlassTabBar(items = listOf("Present", "Absent", "Late", "Leave"), selectedItem = status, labelFor = { it }, onSelect = { status = it })
        GlassTextField(value = remarks, onValueChange = { remarks = it }, label = "Remarks")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showManualDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              val matchedId =
                editing?.personId
                  ?: roster.firstOrNull { it.name.equals(name.trim(), true) }?.personId
                  ?: "per_${UUID.randomUUID().toString().take(6)}"
              val item =
                AttendanceRecordEntity(
                  id = editing?.id ?: "att_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  personType = personTab,
                  personId = matchedId,
                  personName = name.trim(),
                  classOrDept = dept.trim(),
                  dateLabel = dateLabel.trim(),
                  status = status,
                  remarks = remarks.trim(),
                  createdAt = editing?.createdAt ?: System.currentTimeMillis(),
                )
              modulesViewModel.markAttendance(item) { res ->
                res.onSuccess {
                  showManualDialog = false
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

private fun statusColorFor(status: String, glass: com.example.ui.theme.EmsGlassPalette): Color =
  when (status) {
    "Present" -> glass.emeraldGlow
    "Late" -> glass.goldAccent
    "Leave" -> glass.cyanGlow
    "Absent" -> glass.dangerGlow
    else -> glass.textSecondary
  }
