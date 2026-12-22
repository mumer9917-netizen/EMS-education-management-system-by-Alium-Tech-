package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.local.entity.CertificateRecordEntity
import com.example.data.local.entity.ExamMarkEntity
import com.example.data.local.entity.FeeTransactionEntity
import com.example.domain.model.Institution
import com.example.domain.model.StudentRecord

object WhatsAppShareHelper {

  /**
   * Normalizes local or international phone numbers into digits suitable for https://wa.me/<digits>.
   * Example: "0300-1234567" -> "923001234567", "+92 300 1234567" -> "923001234567".
   */
  fun normalizeWhatsAppPhone(rawPhone: String): String {
    val trimmed = rawPhone.trim()
    if (trimmed.isBlank()) return ""
    var digits = trimmed.filter(Char::isDigit)
    if (digits.isEmpty()) return ""
    if (digits.startsWith("00") && digits.length > 2) {
      digits = digits.drop(2)
    }
    if (digits.startsWith("920") && digits.length == 13) {
      digits = "92" + digits.drop(3)
    } else if (digits.startsWith("0") && digits.length == 11) {
      digits = "92" + digits.drop(1)
    }
    return if (digits.length >= 7) digits else ""
  }

  fun buildWhatsAppUrl(phone: String, message: String): String {
    val encoded = Uri.encode(message)
    val normalized = normalizeWhatsAppPhone(phone)
    return if (normalized.isNotEmpty()) {
      "https://wa.me/$normalized?text=$encoded"
    } else {
      "https://wa.me/?text=$encoded"
    }
  }

  fun shareTextToWhatsApp(
    context: Context,
    phone: String,
    message: String,
  ): Result<String> {
    if (message.isBlank()) {
      return Result.failure(IllegalArgumentException("Message cannot be empty."))
    }
    val normalized = normalizeWhatsAppPhone(phone)
    val pm = context.packageManager

    // 1. If a valid recipient number is available, prefer direct https://wa.me/<phone>?text=...
    if (normalized.isNotEmpty()) {
      val waUri = Uri.parse(buildWhatsAppUrl(normalized, message))
      val whatsappPackages = listOf("com.whatsapp", "com.whatsapp.w4b")
      for (pkg in whatsappPackages) {
        val directIntent =
          Intent(Intent.ACTION_VIEW, waUri).apply {
            setPackage(pkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
        if (directIntent.resolveActivity(pm) != null) {
          context.startActivity(directIntent)
          return Result.success("Opened WhatsApp chat for +$normalized.")
        }
      }
      val genericWaIntent =
        Intent(Intent.ACTION_VIEW, waUri).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      if (genericWaIntent.resolveActivity(pm) != null) {
        context.startActivity(genericWaIntent)
        return Result.success("Opened WhatsApp link for +$normalized.")
      }
    }

    // 2. Fallback: ACTION_SEND directly to WhatsApp if installed, otherwise share chooser
    for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
      val sendToWa =
        Intent(Intent.ACTION_SEND).apply {
          type = "text/plain"
          putExtra(Intent.EXTRA_TEXT, message)
          setPackage(pkg)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      if (sendToWa.resolveActivity(pm) != null) {
        context.startActivity(sendToWa)
        return Result.success("Opened WhatsApp contact picker.")
      }
    }

    val chooser =
      Intent.createChooser(
        Intent(Intent.ACTION_SEND).apply {
          type = "text/plain"
          putExtra(Intent.EXTRA_TEXT, message)
        },
        "Send via WhatsApp",
      ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return runCatching {
      context.startActivity(chooser)
      "Opened system share sheet."
    }
  }

  private fun institutionSignature(inst: Institution?): String =
    buildString {
      val name = inst?.name?.trim()?.takeIf { it.isNotEmpty() } ?: "Registered Institution"
      append(name)
      if (inst != null && inst.principalName.isNotBlank()) {
        append("\nPrincipal/Director: ${inst.principalName}")
      }
      if (inst != null && inst.phone.isNotBlank()) {
        append("\nContact: ${inst.phone}")
      }
    }

  fun buildStudentProfileMessage(
    inst: Institution?,
    student: StudentRecord,
  ): String =
    buildString {
      append("*${inst?.name?.ifBlank { "Registered Institution" } ?: "Registered Institution"}*\n")
      append("Student Profile & Academic Summary\n")
      append("--------------------------------\n")
      append("Name: *${student.fullName}*\n")
      append("Roll No: ${student.rollNumber}\n")
      append("Class/Batch: ${student.className}\n")
      append("Guardian: ${student.guardianName}\n")
      append("Attendance: ${student.attendanceRate}%\n")
      append("Overall Score: ${student.overallScore}%\n")
      append("Monthly Fee: Rs. %,d\n".format(student.monthlyFee))
      append("Fee Paid: Rs. %,d | Due: Rs. %,d\n".format(student.feePaid, student.feeDue))
      append("Status: ${student.status}\n")
      append("--------------------------------\n")
      append(institutionSignature(inst))
    }

  fun buildFeeReceiptMessage(
    inst: Institution?,
    tx: FeeTransactionEntity,
    monthlyFee: Long = 0L,
    remainingBalance: Long = 0L,
  ): String =
    buildString {
      append("*${inst?.name?.ifBlank { "Registered Institution" } ?: "Registered Institution"}*\n")
      append("Monthly Fee Receipt / Voucher\n")
      append("--------------------------------\n")
      append("Receipt No: *${tx.receiptNumber}*\n")
      append("Billing Month: ${tx.billingMonth}\n")
      append("Student: *${tx.studentName}*\n")
      append("Status: ${tx.feeStatus}\n")
      if (monthlyFee > 0L) {
        append("Monthly Tuition: Rs. %,d\n".format(monthlyFee))
      }
      append("Amount Paid: Rs. %,d\n".format(tx.amountPaid))
      if (tx.discount > 0L) {
        append("Discount/Scholarship: Rs. %,d (%s)\n".format(tx.discount, tx.scholarshipNote.ifBlank { "Applied" }))
      }
      append("Remaining Balance: Rs. %,d\n".format(remainingBalance))
      append("Method: ${tx.paymentMethod} | Date: ${tx.dateLabel}\n")
      append("--------------------------------\n")
      append(institutionSignature(inst))
    }

  fun buildAttendanceMessage(
    inst: Institution?,
    personName: String,
    classOrDept: String,
    dateLabel: String,
    status: String,
    remarks: String = "",
  ): String =
    buildString {
      append("*${inst?.name?.ifBlank { "Registered Institution" } ?: "Registered Institution"}*\n")
      append("Daily Attendance Update\n")
      append("--------------------------------\n")
      append("Name: *$personName*\n")
      append("Class/Dept: $classOrDept\n")
      append("Date: $dateLabel\n")
      append("Status: *$status*\n")
      if (remarks.isNotBlank()) {
        append("Remarks: $remarks\n")
      }
      append("--------------------------------\n")
      append(institutionSignature(inst))
    }

  fun buildResultCardMessage(
    inst: Institution?,
    student: StudentRecord,
    marks: List<ExamMarkEntity>,
    totalObtained: Int,
    totalMax: Int,
    aggregatePct: Int,
    overallGrade: String,
  ): String =
    buildString {
      append("*${inst?.name?.ifBlank { "Registered Institution" } ?: "Registered Institution"}*\n")
      if (inst != null && inst.activeSessionName.isNotBlank()) {
        append("Official Academic Result Card (${inst.activeSessionName})\n")
      } else {
        append("Official Academic Result Card\n")
      }
      append("--------------------------------\n")
      append("Student: *${student.fullName}* (${student.rollNumber})\n")
      append("Class: ${student.className}\n")
      append("Guardian: ${student.guardianName}\n\n")
      if (marks.isEmpty()) {
        append("No subject marks recorded yet.\n")
      } else {
        append("*Subject Breakdown:*\n")
        marks.forEach { m ->
          val pct = (m.obtainedMarks * 100) / m.maxMarks.coerceAtLeast(1)
          append("• ${m.subjectName}: ${m.obtainedMarks}/${m.maxMarks} ($pct% | Grade ${m.grade})\n")
        }
        append("\nGrand Total: *$totalObtained / $totalMax*\n")
      }
      append("Overall Percentage: *$aggregatePct% (Grade $overallGrade)*\n")
      append("Attendance: ${student.attendanceRate}% | Fee Due: ")
      append("Rs. %,d\n".format(student.feeDue))
      append("--------------------------------\n")
      append(institutionSignature(inst))
    }

  fun buildCertificateMessage(
    inst: Institution?,
    cert: CertificateRecordEntity,
  ): String =
    buildString {
      append("*${inst?.name?.ifBlank { "Registered Institution" } ?: "Registered Institution"}*\n")
      append("Certificate of ${cert.certificateType}\n")
      append("--------------------------------\n")
      append("Reference No: *${cert.referenceNo}*\n")
      append("Issue Date: ${cert.issueDate}\n")
      append("Recipient: *${cert.recipientName}*\n\n")
      append("Citation: ${cert.remarks}\n")
      append("--------------------------------\n")
      append(institutionSignature(inst))
    }
}
