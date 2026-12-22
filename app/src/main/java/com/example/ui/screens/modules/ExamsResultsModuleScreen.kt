package com.example.ui.screens.modules

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ExamSummaryEntity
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
import com.example.util.ReportExportManager
import com.example.util.WhatsAppShareHelper
import com.example.util.toPdfBrand
import java.util.UUID

@Composable
fun ExamsResultsModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  mainViewModel: EmsMainViewModel,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val context = LocalContext.current
  val inst = uiState.activeInstitution
  val instId = inst?.id ?: ""

  var tab by remember { mutableStateOf("Result Card") }
  var resultSubTab by remember { mutableStateOf("Transcript") }
  var query by remember { mutableStateOf("") }
  var feedback by remember { mutableStateOf<String?>(null) }

  var showExamDialog by remember { mutableStateOf(false) }
  var showMarksDialog by remember { mutableStateOf(false) }
  var selectedStudentId by remember(uiState.students) {
    mutableStateOf(uiState.students.firstOrNull()?.id ?: "")
  }
  val selectedStudent =
    remember(uiState.students, selectedStudentId) {
      uiState.students.firstOrNull { it.id == selectedStudentId } ?: uiState.students.firstOrNull()
    }

  val cardMarks =
    remember(opsState.examMarks, selectedStudent) {
      if (selectedStudent == null) emptyList()
      else opsState.examMarks.filter {
        it.studentId == selectedStudent.id || it.studentName.equals(selectedStudent.fullName, true)
      }
    }
  val totalObtained = cardMarks.sumOf { it.obtainedMarks }
  val totalMax = cardMarks.sumOf { it.maxMarks }
  val aggregatePct =
    if (totalMax > 0) ((totalObtained * 100.0) / totalMax).toInt()
    else selectedStudent?.overallScore?.toInt() ?: 0
  val overallGrade =
    when {
      aggregatePct >= 90 -> "A+"
      aggregatePct >= 80 -> "A"
      aggregatePct >= 70 -> "B"
      aggregatePct >= 60 -> "C"
      aggregatePct >= 50 -> "D"
      else -> "F"
    }

  val reportCardPdfLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
      if (uri != null && selectedStudent != null) {
        ReportExportManager.writeResultCardPdfToUri(
          context = context,
          uri = uri,
          brand = inst.toPdfBrand(),
          student = selectedStudent,
          marks = cardMarks,
          totalObtained = totalObtained,
          totalMax = totalMax,
          aggregatePct = aggregatePct,
          overallGrade = overallGrade,
        ).onSuccess { feedback = it }.onFailure { feedback = it.message }
      }
    }

  ModuleGlassScaffold(
    module = EmsModule.EXAMS_RESULTS,
    subtitle = "${uiState.exams.size} Exams • ${opsState.examMarks.size} Graded Entries",
    onBackClick = onBackClick,
    onAddClick = {
      if (tab == "Exams") showExamDialog = true else showMarksDialog = true
    },
    feedbackMessage = feedback,
    onDismissFeedback = { feedback = null },
  ) {
    GlassTabBar(
      items = listOf("Result Card", "Marks Entry", "Exams"),
      selectedItem = tab,
      labelFor = { it },
      onSelect = { tab = it },
      activeColor = glass.cyanGlow,
    )

    if (tab != "Result Card") {
      ModuleSearchFilterBar(
        query = query,
        onQueryChange = { query = it },
        placeholder = "Search exam, student or subject...",
      )
    }

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      when (tab) {
        "Exams" -> {
          val list = uiState.exams.filter { query.isBlank() || it.title.contains(query, true) || it.className.contains(query, true) }
          items(list, key = { it.id }) { ex ->
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.violetGlow.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                  Text(ex.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text("${ex.className} • ${ex.examDate}", color = glass.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                StatusPill("${ex.status} (${ex.averageScore}%)", glass.cyanGlow)
                RecordActionButtons(onDelete = { mainViewModel.deleteExam(ex.id) })
              }
            }
          }
        }

        "Marks Entry" -> {
          val list = opsState.examMarks.filter { query.isBlank() || it.studentName.contains(query, true) || it.subjectName.contains(query, true) }
          if (list.isEmpty()) {
            item { EmptyModuleStateCard("No marks entered yet.", actionLabel = "Add Marks", onActionClick = { showMarksDialog = true }) }
          } else {
            items(list, key = { it.id }) { mk ->
              GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.emeraldGlow.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                    Text("${mk.studentName} • ${mk.subjectName}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${mk.examTitle} • ${mk.remarks}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  }
                  StatusPill("${mk.obtainedMarks}/${mk.maxMarks} (${mk.grade})", glass.emeraldGlow)
                  RecordActionButtons(onDelete = { modulesViewModel.deleteExamMark(mk.id, instId) })
                }
              }
            }
          }
        }

        else -> {
          // Student selector pills
          item {
            if (uiState.students.isNotEmpty() && selectedStudent != null) {
              GlassTabBar(
                items = uiState.students,
                selectedItem = selectedStudent,
                labelFor = { "${it.fullName} (${it.rollNumber})" },
                onSelect = { selectedStudentId = it.id },
                activeColor = glass.goldAccent,
              )
            }
          }

          if (selectedStudent != null) {
            // Proforma Header Card with Student Photo & Summary
            item {
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                      Brush.linearGradient(
                        listOf(
                          glass.cyanGlow.copy(alpha = 0.22f),
                          glass.violetGlow.copy(alpha = 0.16f),
                          glass.goldAccent.copy(alpha = 0.14f),
                        )
                      )
                    )
                    .border(1.2.dp, glass.goldAccent.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                    .padding(14.dp),
              ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                      Text("OFFICIAL RESULT CARD PROFORMA", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = glass.goldAccent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      Text(inst?.name?.ifBlank { "Registered Institution" } ?: "Registered Institution", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    StatusPill("Grade $overallGrade • $aggregatePct%", if (aggregatePct >= 50) glass.emeraldGlow else glass.dangerGlow)
                  }
                  HorizontalDivider(color = glass.glassBorderTop.copy(alpha = 0.25f))
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ModuleAvatarBadge(selectedStudent.fullName, glass.cyanGlow, photoPath = selectedStudent.photoPath, size = 62.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                      Text(selectedStudent.fullName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      Text("${selectedStudent.rollNumber} • ${selectedStudent.className}", style = MaterialTheme.typography.bodySmall, color = glass.cyanGlow, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      Text("Guardian: ${selectedStudent.guardianName} • Session: ${inst?.activeSessionName?.ifBlank { "Current" } ?: "Current"}", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                  }
                }
              }
            }

            // Dedicated Result & Performance Proforma Tabs
            item {
              GlassTabBar(
                items = listOf("Transcript", "Performance", "Attendance", "Fee Clearance"),
                selectedItem = resultSubTab,
                labelFor = { it },
                onSelect = { resultSubTab = it },
                activeColor = glass.cyanGlow,
              )
            }

            when (resultSubTab) {
              "Transcript" -> {
                if (cardMarks.isEmpty()) {
                  item {
                    EmptyModuleStateCard(
                      message = "No subject marks recorded yet for ${selectedStudent.fullName}.",
                      actionLabel = "Enter Subject Marks",
                      onActionClick = { showMarksDialog = true },
                    )
                  }
                } else {
                  item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Subject", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = glass.cyanGlow, modifier = Modifier.weight(1.4f))
                        Text("Marks", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = glass.cyanGlow, modifier = Modifier.weight(0.9f))
                        Text("Grade", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = glass.cyanGlow, modifier = Modifier.weight(0.6f), textAlign = TextAlign.End)
                      }
                    }
                  }
                  items(cardMarks, key = { it.id }) { m ->
                    val pct = (m.obtainedMarks * 100) / m.maxMarks.coerceAtLeast(1)
                    GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = (if (m.grade == "F") glass.dangerGlow else glass.emeraldGlow).copy(alpha = 0.3f), contentPadding = PaddingValues(12.dp)) {
                      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1.4f).padding(end = 6.dp)) {
                          Text(m.subjectName, color = glass.textPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                          Text("${m.examTitle} • ${m.remarks}", color = glass.textSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text("${m.obtainedMarks}/${m.maxMarks} ($pct%)", color = glass.textPrimary, modifier = Modifier.weight(0.9f), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Box(modifier = Modifier.weight(0.6f), contentAlignment = Alignment.CenterEnd) {
                          StatusPill(m.grade, if (m.grade == "F") glass.dangerGlow else glass.goldAccent)
                        }
                      }
                    }
                  }
                  item {
                    GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.goldAccent.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
                      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                          Text("Grand Total", style = MaterialTheme.typography.labelMedium, color = glass.textSecondary)
                          Text("$totalObtained / $totalMax", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                          Text("Overall Percentage", style = MaterialTheme.typography.labelMedium, color = glass.textSecondary)
                          Text("$aggregatePct% • Grade $overallGrade", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.emeraldGlow)
                        }
                      }
                    }
                  }
                }
              }

              "Performance" -> {
                val best = cardMarks.maxByOrNull { (it.obtainedMarks * 100) / it.maxMarks.coerceAtLeast(1) }
                val lowest = cardMarks.minByOrNull { (it.obtainedMarks * 100) / it.maxMarks.coerceAtLeast(1) }
                val classStudents = uiState.students.filter { it.className.equals(selectedStudent.className, true) }
                  .sortedByDescending { it.overallScore }
                val rank = (classStudents.indexOfFirst { it.id == selectedStudent.id } + 1).coerceAtLeast(1)

                item {
                  GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.violetGlow.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text("Class Rank", color = glass.textSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("#$rank of ${classStudents.size.coerceAtLeast(1)}", color = glass.goldAccent, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                      }
                      Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Strongest", color = glass.textSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(best?.subjectName ?: "—", color = glass.emeraldGlow, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                      }
                      Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Text("Focus Area", color = glass.textSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(lowest?.subjectName ?: "—", color = glass.cyanGlow, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End)
                      }
                    }
                  }
                }

                items(cardMarks, key = { "perf_${it.id}" }) { m ->
                  val pct = ((m.obtainedMarks * 100f) / m.maxMarks.coerceAtLeast(1)).toInt()
                  GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(m.subjectName, color = glass.textPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(end = 8.dp))
                        Text("$pct% (${m.grade})", color = glass.cyanGlow, fontWeight = FontWeight.Bold)
                      }
                      LinearProgressIndicator(
                        progress = { (pct / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = if (pct >= 80) glass.emeraldGlow else if (pct >= 60) glass.goldAccent else glass.dangerGlow,
                        trackColor = glass.glassBorderTop.copy(alpha = 0.2f),
                      )
                    }
                  }
                }
              }

              "Attendance" -> {
                val stuAtt = opsState.attendance.filter { it.personId == selectedStudent.id }
                val present = stuAtt.count { it.status == "Present" }
                val absent = stuAtt.count { it.status == "Absent" }
                val late = stuAtt.count { it.status == "Late" }
                val leave = stuAtt.count { it.status == "Leave" }
                item {
                  GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.emeraldGlow.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill("${selectedStudent.attendanceRate}% Attendance", glass.emeraldGlow)
                        Text("Conduct: Exemplary", color = glass.goldAccent, style = MaterialTheme.typography.labelLarge)
                      }
                      Text("Logged Days: ${stuAtt.size} • Present: $present • Absent: $absent • Late: $late • Leave: $leave", color = glass.textPrimary, style = MaterialTheme.typography.bodyMedium)
                      LinearProgressIndicator(
                        progress = { (selectedStudent.attendanceRate / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = glass.emeraldGlow,
                        trackColor = glass.glassBorderTop.copy(alpha = 0.2f),
                      )
                    }
                  }
                }
                items(stuAtt, key = { "att_card_${it.id}" }) { rec ->
                  GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                      Text("${rec.dateLabel} • ${rec.remarks}", color = glass.textPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(end = 8.dp))
                      StatusPill(rec.status, if (rec.status == "Present") glass.emeraldGlow else glass.goldAccent)
                    }
                  }
                }
              }

              else -> {
                val stuTx = opsState.feeTransactions.filter { it.studentId == selectedStudent.id }
                item {
                  GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    glowColor = (if (selectedStudent.feeDue == 0L) glass.emeraldGlow else glass.goldAccent).copy(alpha = 0.45f),
                    contentPadding = PaddingValues(14.dp),
                  ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(
                          if (selectedStudent.feeDue == 0L) "Exam Cleared" else "Pending Dues",
                          if (selectedStudent.feeDue == 0L) glass.emeraldGlow else glass.dangerGlow,
                        )
                        Text("Monthly Fee: ${formatRs(selectedStudent.monthlyFee)}", color = glass.cyanGlow, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      }
                      Text("Total Fee Paid: ${formatRs(selectedStudent.feePaid)}", color = glass.emeraldGlow, fontWeight = FontWeight.Bold)
                      Text("Remaining Balance: ${formatRs(selectedStudent.feeDue)}", color = if (selectedStudent.feeDue == 0L) glass.textSecondary else glass.dangerGlow, fontWeight = FontWeight.Bold)
                    }
                  }
                }
                items(stuTx, key = { "fee_card_${it.id}" }) { tx ->
                  GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                      Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text("${tx.billingMonth} • ${tx.receiptNumber}", color = glass.textPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${tx.paymentMethod} • ${tx.dateLabel}", color = glass.textSecondary, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      }
                      StatusPill("${tx.feeStatus} (${formatRs(tx.amountPaid)})", if (tx.feeStatus == "Paid") glass.emeraldGlow else glass.goldAccent)
                    }
                  }
                }
              }
            }

            item {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  GlassOutlinedButton(
                    text = "+ Add Marks",
                    onClick = { showMarksDialog = true },
                    leadingIcon = Icons.Rounded.Add,
                    accentColor = glass.goldAccent,
                    modifier = Modifier.weight(1f),
                  )
                  GlassOutlinedButton(
                    text = "WhatsApp",
                    onClick = {
                      val msg =
                        WhatsAppShareHelper.buildResultCardMessage(
                          inst = inst,
                          student = selectedStudent,
                          marks = cardMarks,
                          totalObtained = totalObtained,
                          totalMax = totalMax,
                          aggregatePct = aggregatePct,
                          overallGrade = overallGrade,
                        )
                      WhatsAppShareHelper.shareTextToWhatsApp(context, selectedStudent.guardianPhone, msg)
                        .onSuccess { feedback = it }
                        .onFailure { feedback = it.message }
                    },
                    leadingIcon = Icons.AutoMirrored.Rounded.Send,
                    accentColor = glass.emeraldGlow,
                    modifier = Modifier.weight(1f).testTag("whatsapp_result_card_button"),
                  )
                }
                GlassButton(
                  text = "Export Word-Style Result Card PDF",
                  onClick = { reportCardPdfLauncher.launch("ResultCard_${selectedStudent.fullName.replace(" ", "_")}.pdf") },
                  leadingIcon = Icons.Rounded.PictureAsPdf,
                  modifier = Modifier.fillMaxWidth().testTag("export_result_card_pdf"),
                )
              }
            }
          }
        }
      }
    }
  }

  if (showExamDialog) {
    var title by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("Feb 10, 2027") }
    var cls by remember { mutableStateOf("All Classes") }
    var status by remember { mutableStateOf("Scheduled") }
    GlassDialog(onDismissRequest = { showExamDialog = false }, title = "Create New Exam") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassTextField(value = title, onValueChange = { title = it }, label = "Exam Title")
        GlassTextField(value = date, onValueChange = { date = it }, label = "Exam Date")
        GlassTextField(value = cls, onValueChange = { cls = it }, label = "Target Class")
        GlassTabBar(items = listOf("Scheduled", "Upcoming", "Published"), selectedItem = status, labelFor = { it }, onSelect = { status = it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showExamDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              mainViewModel.saveExam(
                ExamSummaryEntity("exm_${UUID.randomUUID().toString().take(8)}", instId, title.trim(), date.trim(), cls.trim(), status, 100, 90.0, System.currentTimeMillis())
              ) { res ->
                res.onSuccess {
                  showExamDialog = false
                  feedback = "Exam schedule saved."
                }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (showMarksDialog) {
    val defaultStu = selectedStudent ?: uiState.students.firstOrNull()
    val firstExam = uiState.exams.firstOrNull()
    var stuId by remember { mutableStateOf(defaultStu?.id ?: "") }
    var studentName by remember { mutableStateOf(defaultStu?.fullName ?: "") }
    var subject by remember { mutableStateOf("Mathematics") }
    var obtained by remember { mutableStateOf("88") }
    var maxMarks by remember { mutableStateOf("100") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(onDismissRequest = { showMarksDialog = false }, title = "Enter Marks & Auto-Grade") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        if (uiState.students.isNotEmpty()) {
          GlassTabBar(
            items = uiState.students.take(5),
            selectedItem = uiState.students.firstOrNull { it.id == stuId } ?: uiState.students.first(),
            labelFor = { it.fullName },
            onSelect = {
              stuId = it.id
              studentName = it.fullName
            },
          )
        }
        GlassTextField(value = studentName, onValueChange = { studentName = it }, label = "Student Name", leadingIcon = Icons.Rounded.Assessment)
        GlassTextField(value = subject, onValueChange = { subject = it }, label = "Subject Name")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassTextField(value = obtained, onValueChange = { obtained = it.filter(Char::isDigit) }, label = "Obtained", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
          GlassTextField(value = maxMarks, onValueChange = { maxMarks = it.filter(Char::isDigit) }, label = "Max", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showMarksDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save Marks",
            onClick = {
              modulesViewModel.saveExamMark(
                "",
                instId,
                firstExam?.id ?: "exm_general",
                firstExam?.title ?: "Term Exam",
                stuId,
                studentName.trim(),
                subject.trim(),
                obtained.toIntOrNull() ?: -1,
                maxMarks.toIntOrNull() ?: 100,
              ) { res ->
                res.onSuccess { mk ->
                  showMarksDialog = false
                  feedback = "Saved ${mk.obtainedMarks}/${mk.maxMarks} (Grade ${mk.grade})."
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
