package com.example.ui.screens.modules

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Receipt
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
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ExpenseIncomeEntity
import com.example.data.local.entity.FeeStructureEntity
import com.example.data.local.entity.FeeTransactionEntity
import com.example.data.local.entity.ExamSummaryEntity
import com.example.domain.model.EmsModule
import com.example.ui.components.GlassButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassDialog
import com.example.ui.components.GlassOutlinedButton
import com.example.ui.components.GlassTabBar
import com.example.ui.components.GlassTextField
import com.example.ui.theme.EmsColors
import com.example.ui.theme.EmsThemeTokens
import com.example.ui.viewmodel.EmsMainViewModel
import com.example.ui.viewmodel.EmsModulesViewModel
import com.example.ui.viewmodel.EmsOperationsUiState
import com.example.ui.viewmodel.EmsWorkspaceUiState
import com.example.util.ReportExportManager
import java.util.UUID

@Composable
fun FeesAccountsModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val context = LocalContext.current
  val inst = uiState.activeInstitution
  val instId = inst?.id ?: "inst_school_01"

  var tab by remember { mutableStateOf("Payments") }
  var query by remember { mutableStateOf("") }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var showPaymentDialog by remember { mutableStateOf(false) }
  var showStructureDialog by remember { mutableStateOf(false) }
  var showLedgerDialog by remember { mutableStateOf(false) }
  var pendingReceiptForPdf by remember { mutableStateOf<FeeTransactionEntity?>(null) }

  val pdfLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
      val tx = pendingReceiptForPdf
      if (uri != null && tx != null) {
        val lines =
          listOf(
            "## Official Fee Receipt",
            "Receipt No: ${tx.receiptNumber}",
            "Student: ${tx.studentName}",
            "Amount Paid: ${formatRs(tx.amountPaid)}",
            "Discount / Scholarship: ${formatRs(tx.discount)} (${tx.scholarshipNote.ifBlank { "None" }})",
            "Payment Method: ${tx.paymentMethod}",
            "Date: ${tx.dateLabel}",
          )
        ReportExportManager.writePdfToUri(
          context,
          uri,
          inst?.name ?: "EMS Institution",
          "Offline Fee Voucher • ${tx.receiptNumber}",
          lines,
        ).onSuccess { feedback = it }.onFailure { isError = true; feedback = it.message }
      }
    }

  val totalIncome = opsState.expenseIncome.filter { it.entryType == "Income" }.sumOf { it.amount }
  val totalExpense = opsState.expenseIncome.filter { it.entryType == "Expense" }.sumOf { it.amount }

  ModuleGlassScaffold(
    module = EmsModule.FEES_ACCOUNTS,
    subtitle = "Collected: ${formatRs(uiState.metrics.totalFeeCollected)} • Due: ${formatRs(uiState.metrics.totalFeeDue)}",
    onBackClick = onBackClick,
    onAddClick = {
      when (tab) {
        "Payments" -> showPaymentDialog = true
        "Structures" -> showStructureDialog = true
        else -> showLedgerDialog = true
      }
    },
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    GlassTabBar(
      items = listOf("Payments", "Structures", "Ledger"),
      selectedItem = tab,
      labelFor = { it },
      onSelect = { tab = it },
      activeColor = glass.goldAccent,
    )

    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search receipt, student or ledger entry...",
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      when (tab) {
        "Payments" -> {
          val list = opsState.feeTransactions.filter {
            query.isBlank() || it.studentName.contains(query, true) || it.receiptNumber.contains(query, true)
          }
          if (list.isEmpty()) {
            item { EmptyModuleStateCard("No fee receipts recorded yet.") }
          } else {
            items(list, key = { it.id }) { tx ->
              GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.emeraldGlow.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text("${tx.studentName} • ${tx.receiptNumber}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
                      Text("Paid: ${formatRs(tx.amountPaid)} via ${tx.paymentMethod} • ${tx.dateLabel}", color = glass.emeraldGlow, style = MaterialTheme.typography.bodyMedium)
                      if (tx.discount > 0L) {
                        Text("Discount/Scholarship: ${formatRs(tx.discount)} (${tx.scholarshipNote})", color = glass.goldAccent, style = MaterialTheme.typography.bodySmall)
                      }
                    }
                    RecordActionButtons(onDelete = { modulesViewModel.deleteFeeTransaction(tx.id, instId) })
                  }
                  GlassOutlinedButton(
                    text = "Export PDF Receipt",
                    onClick = {
                      pendingReceiptForPdf = tx
                      pdfLauncher.launch("${tx.receiptNumber}.pdf")
                    },
                    leadingIcon = Icons.Rounded.PictureAsPdf,
                    accentColor = glass.cyanGlow,
                    modifier = Modifier.fillMaxWidth(),
                  )
                }
              }
            }
          }
        }

        "Structures" -> {
          val list = opsState.feeStructures.filter { query.isBlank() || it.title.contains(query, true) || it.className.contains(query, true) }
          items(list, key = { it.id }) { fs ->
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.goldAccent.copy(alpha = 0.4f), contentPadding = PaddingValues(14.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(fs.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
                  Text("${fs.className} • ${fs.frequency}", color = glass.textSecondary)
                }
                Text(formatRs(fs.amount), color = glass.goldAccent, fontWeight = FontWeight.Bold)
                RecordActionButtons(onDelete = { modulesViewModel.deleteFeeStructure(fs.id, instId) })
              }
            }
          }
        }

        else -> {
          item {
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.cyanGlow.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                  Text("Total Income", color = glass.textSecondary, style = MaterialTheme.typography.labelMedium)
                  Text(formatRs(totalIncome), color = glass.emeraldGlow, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                Column {
                  Text("Expenses", color = glass.textSecondary, style = MaterialTheme.typography.labelMedium)
                  Text(formatRs(totalExpense), color = EmsColors.CoralRed, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                Column {
                  Text("Net Balance", color = glass.textSecondary, style = MaterialTheme.typography.labelMedium)
                  Text(formatRs(totalIncome - totalExpense), color = glass.goldAccent, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
              }
            }
          }
          val list = opsState.expenseIncome.filter { query.isBlank() || it.title.contains(query, true) || it.category.contains(query, true) }
          items(list, key = { it.id }) { ei ->
            val tone = if (ei.entryType == "Income") glass.emeraldGlow else EmsColors.CoralRed
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = tone.copy(alpha = 0.35f), contentPadding = PaddingValues(12.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(ei.title, color = glass.textPrimary, fontWeight = FontWeight.SemiBold)
                    StatusPill(ei.entryType, tone)
                  }
                  Text("${ei.category} • ${ei.dateLabel}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Text(formatRs(ei.amount), color = tone, fontWeight = FontWeight.Bold)
                RecordActionButtons(onDelete = { modulesViewModel.deleteExpenseIncome(ei.id, instId) })
              }
            }
          }
        }
      }
    }
  }

  if (showPaymentDialog) {
    val firstStudent = uiState.students.firstOrNull()
    var selectedStudentId by remember { mutableStateOf(firstStudent?.id ?: "") }
    var studentName by remember { mutableStateOf(firstStudent?.fullName ?: "") }
    var amount by remember { mutableStateOf("5000") }
    var discount by remember { mutableStateOf("0") }
    var note by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("Cash") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(onDismissRequest = { showPaymentDialog = false }, title = "Collect Fee & Issue Receipt") {
      Column(modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = EmsColors.CoralRed, style = MaterialTheme.typography.bodySmall)
        if (uiState.students.isNotEmpty()) {
          GlassTabBar(
            items = uiState.students.take(5),
            selectedItem = uiState.students.firstOrNull { it.id == selectedStudentId } ?: uiState.students.first(),
            labelFor = { it.fullName },
            onSelect = {
              selectedStudentId = it.id
              studentName = it.fullName
            },
          )
        }
        GlassTextField(value = studentName, onValueChange = { studentName = it }, label = "Student Name", leadingIcon = Icons.Rounded.Receipt)
        GlassTextField(value = amount, onValueChange = { amount = it.filter(Char::isDigit) }, label = "Amount Paid (Rs.)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        GlassTextField(value = discount, onValueChange = { discount = it.filter(Char::isDigit) }, label = "Discount / Scholarship (Rs.)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        GlassTextField(value = note, onValueChange = { note = it }, label = "Scholarship / Note")
        GlassTabBar(items = listOf("Cash", "Bank Transfer", "Cheque"), selectedItem = method, labelFor = { it }, onSelect = { method = it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showPaymentDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Record Payment",
            onClick = {
              modulesViewModel.recordFeePayment(
                instId,
                selectedStudentId,
                studentName,
                amount.toLongOrNull() ?: 0L,
                discount.toLongOrNull() ?: 0L,
                note,
                method,
                "Dec 21, 2026",
              ) { res ->
                res.onSuccess { tx ->
                  showPaymentDialog = false
                  isError = false
                  feedback = "Receipt ${tx.receiptNumber} recorded & student due updated."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (showStructureDialog) {
    var title by remember { mutableStateOf("") }
    var cls by remember { mutableStateOf("Class 10-A") }
    var amt by remember { mutableStateOf("25000") }
    var freq by remember { mutableStateOf("Term") }
    GlassDialog(onDismissRequest = { showStructureDialog = false }, title = "New Fee Structure") {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassTextField(value = title, onValueChange = { title = it }, label = "Fee Title")
        GlassTextField(value = cls, onValueChange = { cls = it }, label = "Class / Program")
        GlassTextField(value = amt, onValueChange = { amt = it.filter(Char::isDigit) }, label = "Amount (Rs.)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        GlassTabBar(items = listOf("Monthly", "Term", "Annual"), selectedItem = freq, labelFor = { it }, onSelect = { freq = it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showStructureDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              modulesViewModel.saveFeeStructure(
                FeeStructureEntity("fs_${UUID.randomUUID().toString().take(8)}", instId, title.trim(), cls.trim(), amt.toLongOrNull() ?: 0L, freq, System.currentTimeMillis())
              ) { res ->
                res.onSuccess {
                  showStructureDialog = false
                  feedback = "Fee structure saved."
                }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  if (showLedgerDialog) {
    var entryType by remember { mutableStateOf("Expense") }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Operations") }
    var amt by remember { mutableStateOf("5000") }
    GlassDialog(onDismissRequest = { showLedgerDialog = false }, title = "New Income / Expense Entry") {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassTabBar(items = listOf("Income", "Expense"), selectedItem = entryType, labelFor = { it }, onSelect = { entryType = it })
        GlassTextField(value = title, onValueChange = { title = it }, label = "Entry Description")
        GlassTextField(value = category, onValueChange = { category = it }, label = "Category")
        GlassTextField(value = amt, onValueChange = { amt = it.filter(Char::isDigit) }, label = "Amount (Rs.)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showLedgerDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Save",
            onClick = {
              modulesViewModel.saveExpenseIncome(
                ExpenseIncomeEntity("ei_${UUID.randomUUID().toString().take(8)}", instId, entryType, title.trim(), category.trim(), amt.toLongOrNull() ?: 0L, "Dec 21, 2026", "", System.currentTimeMillis())
              ) { res ->
                res.onSuccess {
                  showLedgerDialog = false
                  feedback = "Ledger entry saved."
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
  val instId = inst?.id ?: "inst_school_01"

  var tab by remember { mutableStateOf("Exams") }
  var query by remember { mutableStateOf("") }
  var feedback by remember { mutableStateOf<String?>(null) }

  var showExamDialog by remember { mutableStateOf(false) }
  var showMarksDialog by remember { mutableStateOf(false) }
  var selectedStudentForCard by remember { mutableStateOf(uiState.students.firstOrNull()?.fullName ?: "Ayesha Khan") }

  val reportCardPdfLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
      if (uri != null) {
        val marks = opsState.examMarks.filter { it.studentName.equals(selectedStudentForCard, true) }
        val lines =
          mutableListOf("## Official Academic Report Card", "Student: $selectedStudentForCard", "Session: ${inst?.activeSessionName ?: "2026-2027"}", "")
        marks.forEach { m ->
          lines += "${m.examTitle} | ${m.subjectName}: ${m.obtainedMarks}/${m.maxMarks} (Grade ${m.grade}) - ${m.remarks}"
        }
        val avg = if (marks.isEmpty()) 0 else marks.map { (it.obtainedMarks * 100) / it.maxMarks.coerceAtLeast(1) }.average().toInt()
        lines += ""
        lines += "## Overall Aggregate: $avg%"
        ReportExportManager.writePdfToUri(
          context,
          uri,
          inst?.name ?: "EMS Institution",
          "Report Card • $selectedStudentForCard",
          lines,
        ).onSuccess { feedback = it }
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
      items = listOf("Exams", "Marks Entry", "Report Card"),
      selectedItem = tab,
      labelFor = { it },
      onSelect = { tab = it },
    )

    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search exam, student or subject...",
    )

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
                Column(modifier = Modifier.weight(1f)) {
                  Text(ex.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
                  Text("${ex.className} • ${ex.examDate}", color = glass.textSecondary)
                }
                StatusPill("${ex.status} (${ex.averageScore}%)", glass.cyanGlow)
                RecordActionButtons(onDelete = { mainViewModel.deleteExam(ex.id) })
              }
            }
          }
        }

        "Marks Entry" -> {
          val list = opsState.examMarks.filter { query.isBlank() || it.studentName.contains(query, true) || it.subjectName.contains(query, true) }
          items(list, key = { it.id }) { mk ->
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.emeraldGlow.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("${mk.studentName} • ${mk.subjectName}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
                  Text("${mk.examTitle} • ${mk.remarks}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
                StatusPill("${mk.obtainedMarks}/${mk.maxMarks} (${mk.grade})", glass.emeraldGlow)
                RecordActionButtons(onDelete = { modulesViewModel.deleteExamMark(mk.id, instId) })
              }
            }
          }
        }

        else -> {
          item {
            if (uiState.students.isNotEmpty()) {
              GlassTabBar(
                items = uiState.students,
                selectedItem = uiState.students.firstOrNull { it.fullName == selectedStudentForCard } ?: uiState.students.first(),
                labelFor = { it.fullName },
                onSelect = { selectedStudentForCard = it.fullName },
              )
            }
          }
          val cardMarks = opsState.examMarks.filter { it.studentName.equals(selectedStudentForCard, true) }
          items(cardMarks, key = { it.id }) { m ->
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${m.examTitle} • ${m.subjectName}", color = glass.textPrimary, fontWeight = FontWeight.SemiBold)
                Text("${m.obtainedMarks}/${m.maxMarks} • Grade ${m.grade}", color = glass.goldAccent, fontWeight = FontWeight.Bold)
              }
            }
          }
          item {
            GlassButton(
              text = "Export Report Card PDF",
              onClick = { reportCardPdfLauncher.launch("ReportCard_${selectedStudentForCard.replace(" ", "_")}.pdf") },
              leadingIcon = Icons.Rounded.PictureAsPdf,
              modifier = Modifier.fillMaxWidth(),
            )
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
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
    val firstStudent = uiState.students.firstOrNull()
    val firstExam = uiState.exams.firstOrNull()
    var studentId by remember { mutableStateOf(firstStudent?.id ?: "stu_01") }
    var studentName by remember { mutableStateOf(firstStudent?.fullName ?: "Ayesha Khan") }
    var subject by remember { mutableStateOf("Mathematics") }
    var obtained by remember { mutableStateOf("88") }
    var maxMarks by remember { mutableStateOf("100") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(onDismissRequest = { showMarksDialog = false }, title = "Enter Marks & Auto-Grade") {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = EmsColors.CoralRed, style = MaterialTheme.typography.bodySmall)
        GlassTextField(value = studentName, onValueChange = { studentName = it }, label = "Student Name")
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
                firstExam?.id ?: "exm_1",
                firstExam?.title ?: "Mid Term Exam",
                studentId,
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
