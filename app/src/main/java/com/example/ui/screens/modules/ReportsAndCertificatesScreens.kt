package com.example.ui.screens.modules

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.CertificateRecordEntity
import com.example.data.local.entity.LocalDocumentEntity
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
import java.util.UUID

@Composable
fun ReportsAnalyticsModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val context = LocalContext.current
  val inst = uiState.activeInstitution
  val metrics = uiState.metrics

  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  val totalIncome = opsState.expenseIncome.filter { it.entryType == "Income" }.sumOf { it.amount } + metrics.totalFeeCollected
  val totalExpense = opsState.expenseIncome.filter { it.entryType == "Expense" }.sumOf { it.amount }
  val attPresent = opsState.attendance.count { it.status == "Present" }
  val attTotal = opsState.attendance.size.coerceAtLeast(1)
  val enrolledAdm = opsState.admissions.count { it.status == "Enrolled" }

  val pdfReportLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
      if (uri != null) {
        val brand = inst.toPdfBrand()
        val lines =
          listOf(
            "## Institution Executive Summary",
            "Institution: ${brand.name} (${inst?.type?.displayName ?: "Institution"})",
            "Active Session: ${inst?.activeSessionName?.ifBlank { "Current" } ?: "Current"}",
            if (brand.principalName.isNotBlank()) "Principal / Director: ${brand.principalName}" else "Principal / Director: Authorized Signatory",
            "",
            "## Academic & Attendance Analytics",
            "Total Enrolled Students: ${metrics.totalStudents}",
            "Total Faculty & Staff: ${metrics.totalTeachers + uiState.staffEntities.size}",
            "Average Attendance Rate: ${metrics.averageAttendance}% ($attPresent/$attTotal daily logs present)",
            "Average Academic Score: ${metrics.successRate}%",
            "",
            "## Financial & Admissions Summary",
            "Fee Collected: ${formatRs(metrics.totalFeeCollected)} | Pending Due: ${formatRs(metrics.totalFeeDue)}",
            "Total Ledger Income: ${formatRs(totalIncome)} | Expenses: ${formatRs(totalExpense)}",
            "Admissions Enrolled: $enrolledAdm of ${opsState.admissions.size} applications",
          )
        ReportExportManager.writePdfToUri(
          context = context,
          uri = uri,
          title = "ACADEMIC, ATTENDANCE & FINANCIAL REPORT",
          subtitle = "Official Institution Performance Summary",
          lines = lines,
          brand = brand,
        ).onSuccess {
          isError = false
          feedback = it
        }.onFailure {
          isError = true
          feedback = it.message
        }
      }
    }

  val excelExportLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.ms-excel")) { uri ->
      if (uri != null) {
        val headers = listOf("Roll #", "Student Name", "Class", "Attendance %", "Score %", "Fee Paid", "Fee Due", "Status")
        val rows =
          uiState.students.map { s ->
            listOf(s.rollNumber, s.fullName, s.className, s.attendanceRate.toString(), s.overallScore.toString(), s.feePaid.toString(), s.feeDue.toString(), s.status)
          }
        ReportExportManager.writeExcelToUri(
          context,
          uri,
          inst?.name?.ifBlank { "Students_Ledger" } ?: "Students_Ledger",
          headers,
          rows,
        ).onSuccess {
          isError = false
          feedback = it
        }.onFailure {
          isError = true
          feedback = it.message
        }
      }
    }

  ModuleGlassScaffold(
    module = EmsModule.REPORTS_ANALYTICS,
    subtitle = "Offline Academic, Attendance, Financial & Admission Reports",
    onBackClick = onBackClick,
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      item {
        GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.cyanGlow.copy(alpha = 0.5f), contentPadding = PaddingValues(16.dp)) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Export Offline Reports (No Internet Required)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              GlassButton(
                text = "Export PDF",
                onClick = { pdfReportLauncher.launch("${(inst?.name ?: "Institution").replace(" ", "_")}_Report.pdf") },
                leadingIcon = Icons.Rounded.PictureAsPdf,
                modifier = Modifier.weight(1f),
              )
              GlassOutlinedButton(
                text = "Export Excel",
                onClick = { excelExportLauncher.launch("${(inst?.name ?: "Institution").replace(" ", "_")}_Students.xls") },
                leadingIcon = Icons.Rounded.TableChart,
                accentColor = glass.emeraldGlow,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      item {
        val barValues =
          listOf(
            "Att%" to metrics.averageAttendance.toFloat(),
            "Score%" to metrics.successRate.toFloat(),
            "Fee%" to if (metrics.totalFeeCollected + metrics.totalFeeDue > 0) ((metrics.totalFeeCollected * 100f) / (metrics.totalFeeCollected + metrics.totalFeeDue)) else 0f,
            "Adm%" to if (opsState.admissions.isNotEmpty()) ((enrolledAdm * 100f) / opsState.admissions.size) else 0f,
          )
        val barColors = listOf(glass.emeraldGlow, glass.cyanGlow, glass.goldAccent, glass.violetGlow)
        val trackColor = glass.glassBorderTop.copy(alpha = 0.14f)
        GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.goldAccent.copy(alpha = 0.45f), contentPadding = PaddingValues(16.dp)) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Institution KPI Performance Bar Chart", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
            Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
              val barWidth = size.width / (barValues.size * 2f)
              barValues.forEachIndexed { idx, (_, value) ->
                val x = (idx * 2 + 0.5f) * barWidth
                drawRoundRect(
                  color = trackColor,
                  topLeft = Offset(x, 0f),
                  size = Size(barWidth, size.height),
                  cornerRadius = CornerRadius(12f, 12f),
                )
                val ratio = if (value <= 0f) 0f else (value / 100f).coerceIn(0.05f, 1f)
                if (ratio > 0f) {
                  val barHeight = size.height * ratio
                  drawRoundRect(
                    color = barColors[idx],
                    topLeft = Offset(x, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(12f, 12f),
                  )
                }
              }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
              barValues.forEachIndexed { idx, (label, valPct) ->
                Text(
                  text = "$label ${valPct.toInt()}%",
                  color = barColors[idx],
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  textAlign = TextAlign.Center,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      item {
        AnalyticsSummaryCard(
          title = "Academic Performance Report",
          lines = listOf(
            "Students Tracked: ${metrics.totalStudents} • Classes: ${metrics.totalClasses}",
            "Exam Entries Graded: ${opsState.examMarks.size} • Average Score: ${metrics.successRate}%",
          ),
          accent = glass.cyanGlow,
        )
      }

      item {
        AnalyticsSummaryCard(
          title = "Financial & Fee Collection Report",
          lines = listOf(
            "Collected Fees: ${formatRs(metrics.totalFeeCollected)} • Pending Dues: ${formatRs(metrics.totalFeeDue)}",
            "Income: ${formatRs(totalIncome)} • Expenses: ${formatRs(totalExpense)} • Net: ${formatRs(totalIncome - totalExpense)}",
          ),
          accent = glass.emeraldGlow,
        )
      }

      item {
        AnalyticsSummaryCard(
          title = "Admissions & Operations Report",
          lines = listOf(
            "Applications: ${opsState.admissions.size} • Enrolled: $enrolledAdm",
            "Library Catalog: ${opsState.libraryBooks.size} books • Transport Routes: ${opsState.transportRoutes.size}",
          ),
          accent = glass.violetGlow,
        )
      }
    }
  }
}

@Composable
private fun AnalyticsSummaryCard(title: String, lines: List<String>, accent: Color) {
  val glass = EmsThemeTokens.glass
  GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = accent.copy(alpha = 0.4f), contentPadding = PaddingValues(14.dp)) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = accent)
      lines.forEach { line ->
        Text(line, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
      }
    }
  }
}

@Composable
fun CertificatesModuleScreen(
  uiState: EmsWorkspaceUiState,
  opsState: EmsOperationsUiState,
  modulesViewModel: EmsModulesViewModel,
  onBackClick: () -> Unit,
) {
  val glass = EmsThemeTokens.glass
  val context = LocalContext.current
  val inst = uiState.activeInstitution
  val instId = inst?.id ?: ""

  var tab by remember { mutableStateOf("Certificates") }
  var query by remember { mutableStateOf("") }
  var typeFilter by remember { mutableStateOf("All") }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isError by remember { mutableStateOf(false) }

  var showCreateCert by remember { mutableStateOf(false) }
  var previewCert by remember { mutableStateOf<CertificateRecordEntity?>(null) }
  var pendingPdfCert by remember { mutableStateOf<CertificateRecordEntity?>(null) }

  fun findRecipientPhone(name: String): String =
    uiState.students.firstOrNull { it.fullName.equals(name, true) }?.guardianPhone
      ?: uiState.teacherEntities.firstOrNull { it.fullName.equals(name, true) }?.phone
      ?: uiState.staffEntities.firstOrNull { it.fullName.equals(name, true) }?.phone
      ?: ""

  val certPdfLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
      val cert = pendingPdfCert
      if (uri != null && cert != null) {
        ReportExportManager.writeCertificatePdfToUri(
          context = context,
          uri = uri,
          brand = inst.toPdfBrand(),
          cert = cert,
        ).onSuccess {
          isError = false
          feedback = it
        }.onFailure {
          isError = true
          feedback = it.message
        }
      }
    }

  val docVaultLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        val doc =
          LocalDocumentEntity(
            id = "doc_${UUID.randomUUID().toString().take(8)}",
            institutionId = instId,
            ownerId = instId,
            ownerType = "Institution",
            title = uri.lastPathSegment?.substringAfterLast('/') ?: "Local_Archive_Document.pdf",
            mimeType = "application/pdf",
            fileUriOrPath = uri.toString(),
            dateLabel = "Dec 21, 2026",
            createdAt = System.currentTimeMillis(),
          )
        modulesViewModel.saveLocalDocument(doc) { res ->
          res.onSuccess {
            isError = false
            feedback = "Saved file reference in Local Document Vault."
          }
        }
      }
    }

  ModuleGlassScaffold(
    module = EmsModule.CERTIFICATES,
    subtitle = "${opsState.certificates.size} Certificates • ${opsState.documents.size} Vault Files",
    onBackClick = onBackClick,
    onAddClick = {
      if (tab == "Certificates") showCreateCert = true
      else docVaultLauncher.launch(arrayOf("*/*"))
    },
    feedbackMessage = feedback,
    isErrorFeedback = isError,
    onDismissFeedback = { feedback = null },
  ) {
    GlassTabBar(
      items = listOf("Certificates", "Local Vault"),
      selectedItem = tab,
      labelFor = { it },
      onSelect = { tab = it },
      activeColor = glass.goldAccent,
    )

    ModuleSearchFilterBar(
      query = query,
      onQueryChange = { query = it },
      placeholder = "Search recipient, reference # or file...",
      filters = if (tab == "Certificates") listOf("All", "Character", "Transfer", "Bonafide", "Custom") else emptyList(),
      selectedFilter = typeFilter,
      onFilterSelect = { typeFilter = it },
    )

    LazyColumn(
      modifier = Modifier.weight(1f).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(bottom = 16.dp),
    ) {
      if (tab == "Certificates") {
        val list = opsState.certificates.filter {
          (typeFilter == "All" || it.certificateType.equals(typeFilter, true)) &&
            (query.isBlank() || it.recipientName.contains(query, true) || it.referenceNo.contains(query, true))
        }
        if (list.isEmpty()) {
          item { EmptyModuleStateCard("No certificates generated yet.", onActionClick = { showCreateCert = true }, actionLabel = "Generate Certificate") }
        } else {
          items(list, key = { it.id }) { cert ->
            GlassCard(
              modifier = Modifier.fillMaxWidth(),
              glowColor = glass.goldAccent.copy(alpha = 0.5f),
              contentPadding = PaddingValues(14.dp),
              onClick = { previewCert = cert },
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                  Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      Text(
                        cert.recipientName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = glass.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                      )
                      StatusPill(cert.certificateType, glass.goldAccent)
                    }
                    Text("${cert.referenceNo} • Issued: ${cert.issueDate}", color = glass.cyanGlow, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (cert.remarks.isNotBlank()) Text(cert.remarks, color = glass.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                  }
                  RecordActionButtons(onDelete = { modulesViewModel.deleteCertificate(cert.id, instId) })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  GlassOutlinedButton(
                    text = "Preview",
                    onClick = { previewCert = cert },
                    leadingIcon = Icons.Rounded.WorkspacePremium,
                    accentColor = glass.goldAccent,
                    modifier = Modifier.weight(1f),
                  )
                  GlassOutlinedButton(
                    text = "Export PDF",
                    onClick = {
                      pendingPdfCert = cert
                      certPdfLauncher.launch("${cert.referenceNo}.pdf")
                    },
                    leadingIcon = Icons.Rounded.PictureAsPdf,
                    accentColor = glass.cyanGlow,
                    modifier = Modifier.weight(1f),
                  )
                }
                GlassOutlinedButton(
                  text = "Send Certificate on WhatsApp",
                  onClick = {
                    val msg = WhatsAppShareHelper.buildCertificateMessage(inst, cert)
                    WhatsAppShareHelper.shareTextToWhatsApp(context, findRecipientPhone(cert.recipientName), msg)
                      .onSuccess { isError = false; feedback = it }
                      .onFailure { isError = true; feedback = it.message }
                  },
                  leadingIcon = Icons.AutoMirrored.Rounded.Send,
                  accentColor = glass.emeraldGlow,
                  modifier = Modifier.fillMaxWidth().testTag("whatsapp_cert_button_${cert.id}"),
                )
              }
            }
          }
        }
      } else {
        item {
          GlassOutlinedButton(
            text = "Add Local File to Institution Vault",
            onClick = { docVaultLauncher.launch(arrayOf("*/*")) },
            leadingIcon = Icons.Rounded.AttachFile,
            accentColor = glass.cyanGlow,
            modifier = Modifier.fillMaxWidth(),
          )
        }
        val docs = opsState.documents.filter { query.isBlank() || it.title.contains(query, true) || it.ownerType.contains(query, true) }
        if (docs.isEmpty()) {
          item { EmptyModuleStateCard("Local document vault is empty.") }
        } else {
          items(docs, key = { it.id }) { doc ->
            GlassCard(modifier = Modifier.fillMaxWidth(), glowColor = glass.cyanGlow.copy(alpha = 0.4f), contentPadding = PaddingValues(14.dp)) {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(doc.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = glass.textPrimary)
                  Text("${doc.ownerType} • ${doc.dateLabel}", color = glass.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
                RecordActionButtons(onDelete = { modulesViewModel.deleteLocalDocument(doc.id, instId) })
              }
            }
          }
        }
      }
    }
  }

  if (showCreateCert) {
    var certType by remember { mutableStateOf("Character") }
    var recipient by remember { mutableStateOf(uiState.students.firstOrNull()?.fullName ?: "") }
    var refNo by remember { mutableStateOf("CERT-${(1000..9999).random()}") }
    var remarks by remember { mutableStateOf("Demonstrated exemplary academic discipline and conduct.") }
    var err by remember { mutableStateOf<String?>(null) }

    GlassDialog(onDismissRequest = { showCreateCert = false }, title = "Issue Offline Certificate") {
      Column(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (err != null) Text(err!!, color = glass.dangerGlow, style = MaterialTheme.typography.bodySmall)
        GlassTabBar(items = listOf("Character", "Transfer", "Bonafide", "Custom"), selectedItem = certType, labelFor = { it }, onSelect = { certType = it })
        GlassTextField(value = recipient, onValueChange = { recipient = it }, label = "Recipient Full Name", leadingIcon = Icons.Rounded.Person)
        GlassTextField(value = refNo, onValueChange = { refNo = it }, label = "Reference Number", leadingIcon = Icons.Rounded.Description)
        GlassTextField(value = remarks, onValueChange = { remarks = it }, label = "Citation / Remarks")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Cancel", onClick = { showCreateCert = false }, modifier = Modifier.weight(1f))
          GlassButton(
            text = "Generate",
            onClick = {
              val cert =
                CertificateRecordEntity(
                  id = "crt_${UUID.randomUUID().toString().take(8)}",
                  institutionId = instId,
                  certificateType = certType,
                  recipientName = recipient.trim(),
                  referenceNo = refNo.trim(),
                  issueDate = "Dec 21, 2026",
                  remarks = remarks.trim(),
                  filePath = "",
                  createdAt = System.currentTimeMillis(),
                )
              modulesViewModel.saveCertificate(cert) { res ->
                res.onSuccess {
                  showCreateCert = false
                  isError = false
                  ReportExportManager.writeCertificatePdfToInternalAppDir(
                    context = context,
                    fileName = "${cert.referenceNo}.pdf",
                    brand = inst.toPdfBrand(),
                    cert = cert,
                  )
                  feedback = "Generated ${cert.certificateType} certificate & saved local PDF."
                }.onFailure { err = it.message }
              }
            },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }

  previewCert?.let { cert ->
    GlassDialog(onDismissRequest = { previewCert = null }, title = "${cert.certificateType} Certificate") {
      Column(
        modifier = Modifier.fillMaxWidth().heightIn(max = 500.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .border(2.dp, glass.goldAccent, RoundedCornerShape(16.dp))
              .padding(16.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
              inst?.name?.ifBlank { "Registered Institution" } ?: "Registered Institution",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = glass.goldAccent,
              textAlign = TextAlign.Center,
            )
            if (inst != null && inst.address.isNotBlank()) {
              Text(inst.address, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary, textAlign = TextAlign.Center)
            }
            Text("CERTIFICATE OF ${cert.certificateType.uppercase()}", style = MaterialTheme.typography.labelLarge, color = glass.cyanGlow, textAlign = TextAlign.Center)
            Text(
              cert.recipientName,
              style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = glass.textPrimary,
              textAlign = TextAlign.Center,
            )
            Text(cert.remarks, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary, textAlign = TextAlign.Center)
            Text("Ref: ${cert.referenceNo} • ${cert.issueDate}", style = MaterialTheme.typography.labelSmall, color = glass.goldAccent, textAlign = TextAlign.Center)
            if (inst != null && inst.principalName.isNotBlank()) {
              Text("Principal: ${inst.principalName}", style = MaterialTheme.typography.labelSmall, color = glass.textPrimary, textAlign = TextAlign.Center)
            }
          }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          GlassOutlinedButton(text = "Close", onClick = { previewCert = null }, modifier = Modifier.weight(1f))
          GlassOutlinedButton(
            text = "WhatsApp",
            onClick = {
              val msg = WhatsAppShareHelper.buildCertificateMessage(inst, cert)
              WhatsAppShareHelper.shareTextToWhatsApp(context, findRecipientPhone(cert.recipientName), msg)
                .onSuccess { isError = false; feedback = it }
                .onFailure { isError = true; feedback = it.message }
            },
            leadingIcon = Icons.AutoMirrored.Rounded.Send,
            accentColor = glass.emeraldGlow,
            modifier = Modifier.weight(1f),
          )
        }
        GlassButton(
          text = "Export Branded Certificate PDF",
          onClick = {
            pendingPdfCert = cert
            previewCert = null
            certPdfLauncher.launch("${cert.referenceNo}.pdf")
          },
          leadingIcon = Icons.Rounded.PictureAsPdf,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}
