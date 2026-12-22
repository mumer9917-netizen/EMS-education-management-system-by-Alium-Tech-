package com.example.ui.screens.modules

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Receipt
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ExpenseIncomeEntity
import com.example.data.local.entity.FeeStructureEntity
import com.example.data.local.entity.FeeTransactionEntity
import com.example.domain.model.EmsModule
import com.example.domain.model.StudentRecord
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
import java.util.UUID

private val BILLING_MONTHS =
  listOf("Nov 2026", "Dec 2026", "Jan 2027", "Feb 2027", "Mar 2027", "Apr 2027")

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
  val instId = inst?.id ?: ""

  var tab by remember { mutableStateOf("Monthly Register") }
  var selectedMonth by remember { mutableStateOf("Dec 2026") }
  var query by remember { mutableStateOf("") }
  var statusFilter by remember { mutableStateOf("All") }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var showPaymentDialog by remember { mutableStateOf(false) }
  var preselectedStudent by remember { mutableStateOf<StudentRecord?>(null) }
  var showStructureDialog by remember { mutableStateOf(false) }
  var showLedgerDialog by remember { mutableStateOf(false) }
  var pendingReceiptForPdf by remember { mutableStateOf<FeeTransactionEntity?>(null) }

  val pdfLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
      val tx = pendingReceiptForPdf
      if (uri != null && tx != null) {
        val stu = uiState.students.firstOrNull { it.id == tx.studentId || it.fullName.equals(tx.studentName, true) }
        val lines =
          buildList {
            add("## Official Fee Voucher / Receipt Details")
            add("Receipt / Challan No: ${tx.receiptNumber}")
            add("Billing Month: ${tx.billingMonth}")
            add("Student Name: ${tx.studentName}" + (stu?.let { " (${it.rollNumber} • ${it.className})" } ?: ""))
            if (stu != null && stu.guardianName.isNotBlank()) {
              add("Father / Guardian: ${stu.guardianName}" + (if (stu.guardianPhone.isNotBlank()) " (${stu.guardianPhone})" else ""))
            }
            add("Payment Status: ${tx.feeStatus}")
            if (stu != null && stu.monthlyFee > 0L) {
              add("Monthly Tuition Fee: ${formatRs(stu.monthlyFee)}")
            }
            add("Amount Paid: ${formatRs(tx.amountPaid)}")
            add("Discount / Scholarship: ${formatRs(tx.discount)} (${tx.scholarshipNote.ifBlank { "None" }})")
            if (stu != null) {
              add("Total Remaining Due: ${formatRs(stu.feeDue)}")
            }
            add("Payment Method: ${tx.paymentMethod}")
            add("Date Issued: ${tx.dateLabel}")
            add("")
            add("## Accounts Office Authorization")
            if (inst != null && inst.principalName.isNotBlank()) {
              add("Principal / Director: ${inst.principalName}")
            }
          }
        ReportExportManager.writePdfToUri(
          context = context,
          uri = uri,
          title = "OFFICIAL MONTHLY FEE VOUCHER / RECEIPT",
          subtitle = "${tx.billingMonth} • Receipt ${tx.receiptNumber}",
          lines = lines,
          brand = inst.toPdfBrand(),
        ).onSuccess {
          isError = false
          feedback = it
        }.onFailure {
          isError = true
          feedback = it.message
        }
      }
    }

  val activeStudents = remember(uiState.students) { uiState.students.filter { it.status.equals("Active", true) } }
  val monthTransactions = remember(opsState.feeTransactions, selectedMonth) {
    opsState.feeTransactions.filter { it.billingMonth.equals(selectedMonth, true) }
  }
  val expectedMonthTotal = activeStudents.sumOf { it.monthlyFee }
  val collectedMonthTotal = monthTransactions.filter { it.feeStatus != "Pending" }.sumOf { it.amountPaid }
  val monthPct = if (expectedMonthTotal > 0) ((collectedMonthTotal * 100f) / expectedMonthTotal).toInt().coerceIn(0, 100) else 0

  val totalIncome = opsState.expenseIncome.filter { it.entryType == "Income" }.sumOf { it.amount }
  val totalExpense = opsState.expenseIncome.filter { it.entryType == "Expense" }.sumOf { it.amount }

  ModuleGlassScaffold(
    module = EmsModule.FEES_ACCOUNTS,
    subtitle = "$selectedMonth Collected: ${formatRs(collectedMonthTotal)} • Due: ${formatRs(uiState.metrics.totalFeeDue)}",
    onBackClick = onBackClick,
    onAddClick = {
      preselectedStudent = null
      when (tab) {
        "Structures" -> showStructureDialog = true
        "Ledger" -> showLedgerDialog = true
        else -> showPaymentDialog = true
      }
    },
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    GlassTabBar(
      items = listOf("Monthly Register", "Receipts", "Structures", "Ledger"),
      selectedItem = tab,
      labelFor = { it },
      onSelect = { tab = it },
      activeColor = glass.goldAccent,
    )

    if (tab == "Monthly Register") {
      GlassTabBar(
        items = BILLING_MONTHS,
        selectedItem = selectedMonth,
        labelFor = { it },
        onSelect = { selectedMonth = it },
        activeColor = glass.cyanGlow,
      )
    }

    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search student, roll #, receipt or ledger...",
      filters = if (tab == "Monthly Register") listOf("All", "Paid", "Partial", "Pending") else emptyList(),
      selectedFilter = statusFilter,
      onFilterSelect = { statusFilter = it },
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      when (tab) {
        "Monthly Register" -> {
          item {
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.goldAccent.copy(alpha = 0.5f), contentPadding = PaddingValues(14.dp)) {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text("$selectedMonth Fee Summary", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Expected: ${formatRs(expectedMonthTotal)} • Collected: ${formatRs(collectedMonthTotal)}", style = MaterialTheme.typography.bodySmall, color = glass.emeraldGlow, maxLines = 2, overflow = TextOverflow.Ellipsis)
                  }
                  StatusPill("$monthPct%", glass.goldAccent)
                }
                LinearProgressIndicator(
                  progress = { (monthPct / 100f).coerceIn(0f, 1f) },
                  modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                  color = glass.emeraldGlow,
                  trackColor = glass.glassBorderTop.copy(alpha = 0.2f),
                )
                GlassOutlinedButton(
                  text = "Generate $selectedMonth Vouchers (${activeStudents.size} Students)",
                  onClick = {
                    modulesViewModel.generateMonthlyVouchers(instId, selectedMonth, "Dec 22, 2026") { res ->
                      res.onSuccess { count ->
                        isError = false
                        feedback =
                          if (count > 0) "Generated $count monthly fee vouchers for $selectedMonth."
                          else "All active students already have vouchers for $selectedMonth."
                      }
                    }
                  },
                  leadingIcon = Icons.Rounded.AutoAwesome,
                  accentColor = glass.cyanGlow,
                  modifier = Modifier.fillMaxWidth().testTag("generate_monthly_vouchers_button"),
                )
              }
            }
          }

          val rows =
            activeStudents
              .map { stu ->
                val stuMonthTxs = monthTransactions.filter { it.studentId == stu.id }
                val paidThisMonth = stuMonthTxs.sumOf { it.amountPaid + it.discount }
                val computedStatus =
                  when {
                    paidThisMonth >= stu.monthlyFee -> "Paid"
                    paidThisMonth > 0L -> "Partial"
                    else -> "Pending"
                  }
                Triple(stu, stuMonthTxs.firstOrNull(), computedStatus)
              }
              .filter { (stu, _, st) ->
                (statusFilter == "All" || st.equals(statusFilter, true)) &&
                  (query.isBlank() || stu.fullName.contains(query, true) || stu.rollNumber.contains(query, true) || stu.className.contains(query, true))
              }

          if (rows.isEmpty()) {
            item { EmptyModuleStateCard("No students match $selectedMonth ($statusFilter).") }
          } else {
            items(rows, key = { it.first.id }) { (stu, tx, monthlyStatus) ->
              val tone =
                when (monthlyStatus) {
                  "Paid" -> glass.emeraldGlow
                  "Partial" -> glass.goldAccent
                  else -> glass.dangerGlow
                }
              val paidThisMonth = monthTransactions.filter { it.studentId == stu.id }.sumOf { it.amountPaid }
              val remainingMonth = (stu.monthlyFee - paidThisMonth).coerceAtLeast(0L)

              GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = tone.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModuleAvatarBadge(stu.fullName, tone, photoPath = stu.photoPath, size = 46.dp)
                    Column(modifier = Modifier.weight(1f)) {
                      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                          stu.fullName,
                          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                          color = glass.textPrimary,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                          modifier = Modifier.weight(1f, fill = false),
                        )
                        StatusPill(monthlyStatus, tone)
                      }
                      Text("${stu.rollNumber} • ${stu.className}", style = MaterialTheme.typography.bodySmall, color = glass.cyanGlow, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      Text(
                        "Monthly: ${formatRs(stu.monthlyFee)} • Paid: ${formatRs(paidThisMonth)} • Balance: ${formatRs(remainingMonth)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                  }
                  val slipEntity =
                    tx ?: FeeTransactionEntity(
                      id = "temp_${stu.id}",
                      institutionId = instId,
                      studentId = stu.id,
                      studentName = stu.fullName,
                      receiptNumber = "CHLN-${stu.rollNumber}",
                      amountPaid = paidThisMonth,
                      discount = 0L,
                      scholarshipNote = "Monthly Tuition ($selectedMonth)",
                      paymentMethod = if (monthlyStatus == "Paid") "Cash" else "Pending",
                      dateLabel = "Dec 22, 2026",
                      createdAt = System.currentTimeMillis(),
                      billingMonth = selectedMonth,
                      feeStatus = monthlyStatus,
                    )
                  if (monthlyStatus != "Paid") {
                    GlassButton(
                      text = "Collect ${formatRs(remainingMonth)}",
                      onClick = {
                        preselectedStudent = stu
                        showPaymentDialog = true
                      },
                      leadingIcon = Icons.Rounded.Payments,
                      modifier = Modifier.fillMaxWidth(),
                    )
                  }
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassOutlinedButton(
                      text = if (tx != null) "PDF Slip" else "PDF Voucher",
                      onClick = {
                        pendingReceiptForPdf = slipEntity
                        pdfLauncher.launch("FeeSlip_${stu.rollNumber}_${selectedMonth.replace(" ", "_")}.pdf")
                      },
                      leadingIcon = Icons.Rounded.PictureAsPdf,
                      accentColor = glass.cyanGlow,
                      modifier = Modifier.weight(1f),
                    )
                    GlassOutlinedButton(
                      text = "WhatsApp",
                      onClick = {
                        val msg = WhatsAppShareHelper.buildFeeReceiptMessage(inst, slipEntity, stu.monthlyFee, remainingMonth)
                        WhatsAppShareHelper.shareTextToWhatsApp(context, stu.guardianPhone, msg)
                          .onSuccess { isError = false; feedback = it }
                          .onFailure { isError = true; feedback = it.message }
                      },
                      leadingIcon = Icons.AutoMirrored.Rounded.Send,
                      accentColor = glass.emeraldGlow,
                      modifier = Modifier.weight(1f).testTag("whatsapp_fee_button_${stu.id}"),
                    )
                  }
                }
              }
            }
          }
        }

        "Receipts" -> {
          val list = opsState.feeTransactions.filter {
            query.isBlank() || it.studentName.contains(query, true) || it.receiptNumber.contains(query, true) || it.billingMonth.contains(query, true)
          }
          if (list.isEmpty()) {
            item { EmptyModuleStateCard("No fee receipts recorded yet.") }
          } else {
            items(list, key = { it.id }) { tx ->
              val tone = if (tx.feeStatus == "Paid") glass.emeraldGlow else if (tx.feeStatus == "Partial") glass.goldAccent else glass.dangerGlow
              GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = tone.copy(alpha = 0.45f), contentPadding = PaddingValues(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                          "${tx.studentName} • ${tx.receiptNumber}",
                          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                          color = glass.textPrimary,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                          modifier = Modifier.weight(1f, fill = false),
                        )
                        StatusPill("${tx.billingMonth} • ${tx.feeStatus}", tone)
                      }
                      Text("Paid: ${formatRs(tx.amountPaid)} via ${tx.paymentMethod} • ${tx.dateLabel}", color = glass.emeraldGlow, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      if (tx.discount > 0L) {
                        Text("Discount/Scholarship: ${formatRs(tx.discount)} (${tx.scholarshipNote})", color = glass.goldAccent, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      }
                    }
                    RecordActionButtons(onDelete = { modulesViewModel.deleteFeeTransaction(tx.id, instId) })
                  }
                  val matchedStu = uiState.students.firstOrNull { it.id == tx.studentId || it.fullName.equals(tx.studentName, true) }
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassOutlinedButton(
                      text = "Export PDF",
                      onClick = {
                        pendingReceiptForPdf = tx
                        pdfLauncher.launch("${tx.receiptNumber}.pdf")
                      },
                      leadingIcon = Icons.Rounded.PictureAsPdf,
                      accentColor = glass.cyanGlow,
                      modifier = Modifier.weight(1f),
                    )
                    GlassOutlinedButton(
                      text = "WhatsApp",
                      onClick = {
                        val msg =
                          WhatsAppShareHelper.buildFeeReceiptMessage(
                            inst = inst,
                            tx = tx,
                            monthlyFee = matchedStu?.monthlyFee ?: 0L,
                            remainingBalance = matchedStu?.feeDue ?: 0L,
                          )
                        WhatsAppShareHelper.shareTextToWhatsApp(context, matchedStu?.guardianPhone ?: "", msg)
                          .onSuccess { isError = false; feedback = it }
                          .onFailure { isError = true; feedback = it.message }
                      },
                      leadingIcon = Icons.AutoMirrored.Rounded.Send,
                      accentColor = glass.emeraldGlow,
                      modifier = Modifier.weight(1f),
                    )
                  }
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
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Total Income", color = glass.textSecondary, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(formatRs(totalIncome), color = glass.emeraldGlow, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                  Text("Expenses", color = glass.textSecondary, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  Text(formatRs(totalExpense), color = glass.dangerGlow, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                  Text("Net Balance", color = glass.textSecondary, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End)
                  Text(formatRs(totalIncome - totalExpense), color = glass.goldAccent, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.End)
                }
              }
            }
          }
          val list = opsState.expenseIncome.filter { query.isBlank() || it.title.contains(query, true) || it.category.contains(query, true) }
          items(list, key = { it.id }) { ei ->
            val tone = if (ei.entryType == "Income") glass.emeraldGlow else glass.dangerGlow
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = tone.copy(alpha = 0.35f), contentPadding = PaddingValues(12.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                      ei.title,
                      color = glass.textPrimary,
                      fontWeight = FontWeight.SemiBold,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.weight(1f, fill = false),
                    )
                    StatusPill(ei.entryType, tone)
                  }
                  Text("${ei.category} • ${ei.dateLabel}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(formatRs(ei.amount), color = tone, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 4.dp))
                RecordActionButtons(onDelete = { modulesViewModel.deleteExpenseIncome(ei.id, instId) })
              }
            }
          }
        }
      }
    }
  }

  if (showPaymentDialog) {
    val firstStudent = preselectedStudent ?: uiState.students.firstOrNull()
    var selectedStudentId by remember { mutableStateOf(firstStudent?.id ?: "") }
    var studentName by remember { mutableStateOf(firstStudent?.fullName ?: "") }
    var billingMonth by remember { mutableStateOf(selectedMonth) }
    var amount by remember { mutableStateOf((firstStudent?.monthlyFee ?: 5000L).toString()) }
    var discount by remember { mutableStateOf("0") }
    var note by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("Cash") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(onDismissRequest = { showPaymentDialog = false }, title = "Collect Monthly Fee ($billingMonth)") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        if (uiState.students.isNotEmpty()) {
          GlassTabBar(
            items = uiState.students.take(5),
            selectedItem = uiState.students.firstOrNull { it.id == selectedStudentId } ?: uiState.students.first(),
            labelFor = { it.fullName },
            onSelect = {
              selectedStudentId = it.id
              studentName = it.fullName
              amount = it.monthlyFee.toString()
            },
          )
        }
        GlassTabBar(items = BILLING_MONTHS, selectedItem = billingMonth, labelFor = { it }, onSelect = { billingMonth = it }, activeColor = glass.cyanGlow)
        GlassTextField(value = studentName, onValueChange = { studentName = it }, label = "Student Name", leadingIcon = Icons.Rounded.Receipt)
        GlassTextField(value = amount, onValueChange = { amount = it.filter(Char::isDigit) }, label = "Amount Paid (Rs.)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        GlassTextField(value = discount, onValueChange = { discount = it.filter(Char::isDigit) }, label = "Discount / Scholarship (Rs.)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        GlassTextField(value = note, onValueChange = { note = it }, label = "Scholarship / Note")
        GlassTabBar(items = listOf("Cash", "Bank Transfer", "Cheque"), selectedItem = method, labelFor = { it }, onSelect = { method = it })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showPaymentDialog = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Collect & Save",
            onClick = {
              val targetStu = uiState.students.firstOrNull { it.id == selectedStudentId }
              val paidVal = amount.toLongOrNull() ?: 0L
              val discVal = discount.toLongOrNull() ?: 0L
              val expected = targetStu?.monthlyFee ?: paidVal
              val feeStatus = if (paidVal + discVal >= expected) "Paid" else "Partial"
              modulesViewModel.recordFeePayment(
                instId,
                selectedStudentId,
                studentName,
                paidVal,
                discVal,
                note,
                method,
                "Dec 22, 2026",
                billingMonth,
                feeStatus,
              ) { res ->
                res.onSuccess { tx ->
                  showPaymentDialog = false
                  preselectedStudent = null
                  isError = false
                  feedback = "Receipt ${tx.receiptNumber} ($billingMonth) saved & balance updated."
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
    var cls by remember { mutableStateOf(uiState.classes.firstOrNull()?.name ?: "") }
    var amt by remember { mutableStateOf("5000") }
    var freq by remember { mutableStateOf("Monthly") }
    GlassDialog(onDismissRequest = { showStructureDialog = false }, title = "New Fee Structure") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlassTextField(value = title, onValueChange = { title = it }, label = "Fee Title")
        GlassTextField(value = cls, onValueChange = { cls = it }, label = "Class / Batch")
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
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                ExpenseIncomeEntity("ei_${UUID.randomUUID().toString().take(8)}", instId, entryType, title.trim(), category.trim(), amt.toLongOrNull() ?: 0L, "Dec 22, 2026", "", System.currentTimeMillis())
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
