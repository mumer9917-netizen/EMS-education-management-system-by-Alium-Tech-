package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.data.local.entity.CertificateRecordEntity
import com.example.data.local.entity.ExamMarkEntity
import com.example.domain.model.Institution
import com.example.domain.model.StudentRecord
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream

data class PdfInstitutionBrand(
  val name: String = "Registered Institution",
  val typeLabel: String = "",
  val address: String = "",
  val phone: String = "",
  val email: String = "",
  val principalName: String = "",
  val sessionName: String = "",
  val logoPath: String = "",
)

fun Institution?.toPdfBrand(): PdfInstitutionBrand {
  if (this == null) return PdfInstitutionBrand()
  return PdfInstitutionBrand(
    name = name.trim().ifBlank { "Registered Institution" },
    typeLabel = type.displayName,
    address = address.trim(),
    phone = phone.trim(),
    email = email.trim(),
    principalName = principalName.trim(),
    sessionName = activeSessionName.trim(),
    logoPath = logoPath.trim(),
  )
}

object ReportExportManager {

  private const val PAGE_WIDTH = 595
  private const val PAGE_HEIGHT = 842
  private const val MARGIN = 40f

  private fun loadLogoBitmap(path: String): Bitmap? {
    if (path.isBlank()) return null
    return runCatching {
      val file = File(path)
      if (!file.exists() || !file.isFile) return null
      BitmapFactory.decodeFile(file.absolutePath)
    }.getOrNull()
  }

  private fun initialsFor(name: String): String =
    name
      .split(" ")
      .filter { it.isNotBlank() }
      .take(2)
      .joinToString("") { it.first().uppercaseChar().toString() }
      .ifBlank { "IN" }

  private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
    if (text.isBlank()) return emptyList()
    val words = text.trim().split(Regex("\\s+"))
    val lines = mutableListOf<String>()
    var current = StringBuilder()
    for (word in words) {
      val candidate = if (current.isEmpty()) word else "$current $word"
      if (paint.measureText(candidate) <= maxWidth) {
        current = StringBuilder(candidate)
      } else {
        if (current.isNotEmpty()) {
          lines += current.toString()
          current = StringBuilder(word)
        } else {
          // Single very long token fallback
          var slice = word
          while (slice.isNotEmpty()) {
            var count = slice.length
            while (count > 1 && paint.measureText(slice.substring(0, count)) > maxWidth) {
              count--
            }
            lines += slice.substring(0, count)
            slice = slice.substring(count)
          }
          current = StringBuilder()
        }
      }
    }
    if (current.isNotEmpty()) lines += current.toString()
    return lines
  }

  private fun fitSingleLine(text: String, paint: Paint, maxWidth: Float): String {
    if (paint.measureText(text) <= maxWidth) return text
    var end = text.length
    while (end > 3 && paint.measureText(text.substring(0, end) + "...") > maxWidth) {
      end--
    }
    return text.substring(0, end.coerceAtLeast(1)) + "..."
  }

  private fun drawCenteredText(c: Canvas, text: String, centerX: Float, y: Float, paint: Paint) {
    val oldAlign = paint.textAlign
    paint.textAlign = Paint.Align.CENTER
    c.drawText(text, centerX, y, paint)
    paint.textAlign = oldAlign
  }

  private fun drawInstitutionLogoOrCrest(
    c: Canvas,
    brand: PdfInstitutionBrand,
    rect: RectF,
    accentHex: String = "#D4AF37",
    navyHex: String = "#0F294A",
  ) {
    val boxBg = Paint().apply { color = Color.parseColor("#FFFFFF") }
    c.drawRoundRect(rect, 8f, 8f, boxBg)
    val boxBorder =
      Paint().apply {
        color = Color.parseColor(accentHex)
        style = Paint.Style.STROKE
        strokeWidth = 1.8f
      }
    c.drawRoundRect(rect, 8f, 8f, boxBorder)

    val bitmap = loadLogoBitmap(brand.logoPath)
    if (bitmap != null) {
      val inset = 3f
      val dst = RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset)
      val src = Rect(0, 0, bitmap.width, bitmap.height)
      c.drawBitmap(bitmap, src, dst, Paint(Paint.FILTER_BITMAP_FLAG))
    } else {
      val crestPaint = Paint().apply { color = Color.parseColor(navyHex) }
      val inner = RectF(rect.left + 4f, rect.top + 4f, rect.right - 4f, rect.bottom - 4f)
      c.drawRoundRect(inner, 6f, 6f, crestPaint)
      val initPaint =
        Paint().apply {
          color = Color.parseColor("#FFFFFF")
          textSize = (rect.height() * 0.38f)
          isFakeBoldText = true
          isAntiAlias = true
        }
      val cy = rect.centerY() - (initPaint.descent() + initPaint.ascent()) / 2f
      drawCenteredText(c, initialsFor(brand.name), rect.centerX(), cy, initPaint)
    }
  }

  private fun drawDocumentLetterhead(
    c: Canvas,
    brand: PdfInstitutionBrand,
    documentTitle: String,
    documentSubtitle: String,
    pageNumber: Int,
    isFirst: Boolean,
  ): Float {
    // Crisp white paper background
    c.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), Paint().apply { color = Color.WHITE })

    // Subtle Word-style double page border
    c.drawRect(
      RectF(22f, 22f, PAGE_WIDTH - 22f, PAGE_HEIGHT - 22f),
      Paint().apply {
        color = Color.parseColor("#0F294A")
        style = Paint.Style.STROKE
        strokeWidth = 1.6f
      },
    )
    c.drawRect(
      RectF(26f, 26f, PAGE_WIDTH - 26f, PAGE_HEIGHT - 26f),
      Paint().apply {
        color = Color.parseColor("#D4AF37")
        style = Paint.Style.STROKE
        strokeWidth = 0.8f
      },
    )

    val contentTop: Float
    if (isFirst) {
      // Top Navy Letterhead Band
      val headerTop = 28f
      val headerBottom = 118f
      c.drawRect(RectF(28f, headerTop, PAGE_WIDTH - 28f, headerBottom), Paint().apply { color = Color.parseColor("#0F294A") })
      c.drawRect(RectF(28f, headerBottom - 3f, PAGE_WIDTH - 28f, headerBottom), Paint().apply { color = Color.parseColor("#D4AF37") })

      drawInstitutionLogoOrCrest(c, brand, RectF(MARGIN, 42f, MARGIN + 58f, 100f))

      val textStartX = MARGIN + 70f
      val maxTextWidth = PAGE_WIDTH - MARGIN - textStartX
      val namePaint =
        Paint().apply {
          color = Color.WHITE
          textSize = 17.5f
          isFakeBoldText = true
          isAntiAlias = true
        }
      c.drawText(fitSingleLine(brand.name, namePaint, maxTextWidth), textStartX, 58f, namePaint)

      val metaPaint =
        Paint().apply {
          color = Color.parseColor("#E2E8F0")
          textSize = 9.5f
          isAntiAlias = true
        }
      val typeAndSession =
        listOfNotNull(
          brand.typeLabel.takeIf { it.isNotBlank() },
          brand.sessionName.takeIf { it.isNotBlank() }?.let { "Session: $it" },
        ).joinToString("  •  ")
      if (typeAndSession.isNotBlank()) {
        c.drawText(fitSingleLine(typeAndSession, metaPaint, maxTextWidth), textStartX, 74f, metaPaint)
      }
      if (brand.address.isNotBlank()) {
        c.drawText(fitSingleLine(brand.address, metaPaint, maxTextWidth), textStartX, 88f, metaPaint)
      }
      val contactParts =
        listOfNotNull(
          brand.phone.takeIf { it.isNotBlank() }?.let { "Ph: $it" },
          brand.email.takeIf { it.isNotBlank() },
          brand.principalName.takeIf { it.isNotBlank() }?.let { "Principal: $it" },
        ).joinToString("  |  ")
      if (contactParts.isNotBlank()) {
        c.drawText(
          fitSingleLine(contactParts, metaPaint, maxTextWidth),
          textStartX,
          if (brand.address.isNotBlank()) 102f else 90f,
          Paint(metaPaint).apply { color = Color.parseColor("#FDE68A") },
        )
      }

      // Document Title Banner below letterhead
      c.drawRect(RectF(MARGIN, 128f, PAGE_WIDTH - MARGIN, 166f), Paint().apply { color = Color.parseColor("#F1F5F9") })
      c.drawRect(RectF(MARGIN, 128f, MARGIN + 4f, 166f), Paint().apply { color = Color.parseColor("#0F294A") })
      val docTitlePaint =
        Paint().apply {
          color = Color.parseColor("#0F294A")
          textSize = 13.5f
          isFakeBoldText = true
          isAntiAlias = true
        }
      c.drawText(fitSingleLine(documentTitle, docTitlePaint, PAGE_WIDTH - 2 * MARGIN - 16f), MARGIN + 12f, 146f, docTitlePaint)
      val docSubPaint =
        Paint().apply {
          color = Color.parseColor("#475569")
          textSize = 9.5f
          isAntiAlias = true
        }
      c.drawText(fitSingleLine(documentSubtitle, docSubPaint, PAGE_WIDTH - 2 * MARGIN - 16f), MARGIN + 12f, 160f, docSubPaint)

      contentTop = 184f
    } else {
      val contPaint =
        Paint().apply {
          color = Color.parseColor("#475569")
          textSize = 9.5f
          isFakeBoldText = true
          isAntiAlias = true
        }
      c.drawText("${brand.name} — $documentTitle", MARGIN, 44f, contPaint)
      c.drawLine(MARGIN, 50f, PAGE_WIDTH - MARGIN, 50f, Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 1f })
      contentTop = 66f
    }

    // Crisp Institution-only Footer
    c.drawLine(MARGIN, PAGE_HEIGHT - 48f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 48f, Paint().apply { color = Color.parseColor("#CBD5E1"); strokeWidth = 0.8f })
    val footerPaint =
      Paint().apply {
        color = Color.parseColor("#64748B")
        textSize = 8.5f
        isAntiAlias = true
      }
    val footerLeft =
      listOfNotNull(
        brand.name,
        brand.phone.takeIf { it.isNotBlank() },
        brand.principalName.takeIf { it.isNotBlank() }?.let { "Principal: $it" },
      ).joinToString("  •  ")
    c.drawText(fitSingleLine(footerLeft, footerPaint, PAGE_WIDTH - 2 * MARGIN - 60f), MARGIN, PAGE_HEIGHT - 34f, footerPaint)
    val pageText = "Page $pageNumber"
    c.drawText(pageText, PAGE_WIDTH - MARGIN - footerPaint.measureText(pageText), PAGE_HEIGHT - 34f, footerPaint)

    return contentTop
  }

  fun buildPdfBytes(
    title: String,
    subtitle: String,
    lines: List<String>,
    brand: PdfInstitutionBrand = PdfInstitutionBrand(),
  ): ByteArray {
    return runCatching {
      val document = PdfDocument()
      try {
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas
        var y = drawDocumentLetterhead(canvas, brand, title, subtitle, pageNumber, isFirst = true)

        val bodyPaint =
          Paint().apply {
            color = Color.parseColor("#1E293B")
            textSize = 10.5f
            isAntiAlias = true
          }
        val headingPaint =
          Paint().apply {
            color = Color.parseColor("#0F294A")
            textSize = 12f
            isFakeBoldText = true
            isAntiAlias = true
          }
        val maxLineWidth = PAGE_WIDTH - 2 * MARGIN

        lines.forEach { rawLine ->
          val isHeaderLine = rawLine.startsWith("## ")
          val cleanLine = rawLine.removePrefix("## ")
          if (cleanLine.isBlank()) {
            y += 10f
            return@forEach
          }
          val paint = if (isHeaderLine) headingPaint else bodyPaint
          val wrapped = wrapText(cleanLine, paint, maxLineWidth)
          wrapped.forEachIndexed { idx, part ->
            if (y > PAGE_HEIGHT - 64f) {
              document.finishPage(page)
              pageNumber += 1
              page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
              canvas = page.canvas
              y = drawDocumentLetterhead(canvas, brand, title, subtitle, pageNumber, isFirst = false)
            }
            if (isHeaderLine && idx == 0) {
              canvas.drawRect(
                RectF(MARGIN - 4f, y - 13f, PAGE_WIDTH - MARGIN + 4f, y + 5f),
                Paint().apply { color = Color.parseColor("#EFF6FF") },
              )
            }
            canvas.drawText(part, MARGIN, y, paint)
            y += if (isHeaderLine) 20f else 16f
          }
        }

        document.finishPage(page)
        val baos = ByteArrayOutputStream()
        document.writeTo(baos)
        baos.toByteArray()
      } finally {
        runCatching { document.close() }
      }
    }.getOrElse {
      buildPortablePdfBytes(brand, title, subtitle, lines)
    }
  }

  fun buildResultCardPdfBytes(
    brand: PdfInstitutionBrand,
    student: StudentRecord,
    marks: List<ExamMarkEntity>,
    totalObtained: Int,
    totalMax: Int,
    aggregatePct: Int,
    overallGrade: String,
  ): ByteArray {
    val docTitle = "OFFICIAL ACADEMIC RESULT CARD & TRANSCRIPT"
    val docSubtitle =
      buildString {
        append(student.fullName)
        append(" (${student.rollNumber}) • Class: ${student.className}")
        if (brand.sessionName.isNotBlank()) append(" • Session: ${brand.sessionName}")
      }

    return runCatching {
      val document = PdfDocument()
      try {
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas
        var y = drawDocumentLetterhead(canvas, brand, docTitle, docSubtitle, pageNumber, isFirst = true)

        // Student Info Bordered Table Card
        val infoTop = y
        val infoBottom = infoTop + 88f
        canvas.drawRect(RectF(MARGIN, infoTop, PAGE_WIDTH - MARGIN, infoBottom), Paint().apply { color = Color.parseColor("#F8FAFC") })
        val gridPaint =
          Paint().apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1f
          }
        canvas.drawRect(RectF(MARGIN, infoTop, PAGE_WIDTH - MARGIN, infoBottom), gridPaint)

        val stuPhoto = loadLogoBitmap(student.photoPath)
        val infoRightEdge = if (stuPhoto != null) PAGE_WIDTH - MARGIN - 74f else PAGE_WIDTH - MARGIN
        if (stuPhoto != null) {
          val photoRect = RectF(PAGE_WIDTH - MARGIN - 66f, infoTop + 8f, PAGE_WIDTH - MARGIN - 8f, infoTop + 80f)
          canvas.drawBitmap(stuPhoto, Rect(0, 0, stuPhoto.width, stuPhoto.height), photoRect, Paint(Paint.FILTER_BITMAP_FLAG))
          canvas.drawRect(photoRect, gridPaint)
        }

        val lblPaint = Paint().apply { color = Color.parseColor("#475569"); textSize = 9.2f; isFakeBoldText = true; isAntiAlias = true }
        val valPaint = Paint().apply { color = Color.parseColor("#0F172A"); textSize = 9.8f; isAntiAlias = true }
        val col1X = MARGIN + 10f
        val col2X = MARGIN + ((infoRightEdge - MARGIN) * 0.52f)
        val colWidth = (infoRightEdge - col2X) - 10f

        canvas.drawText("Student Name:", col1X, infoTop + 18f, lblPaint)
        canvas.drawText(fitSingleLine(student.fullName, valPaint, col2X - col1X - 80f), col1X + 74f, infoTop + 18f, Paint(valPaint).apply { isFakeBoldText = true })
        canvas.drawText("Roll Number:", col2X, infoTop + 18f, lblPaint)
        canvas.drawText(fitSingleLine(student.rollNumber, valPaint, colWidth - 65f), col2X + 68f, infoTop + 18f, valPaint)

        canvas.drawText("Class / Batch:", col1X, infoTop + 36f, lblPaint)
        canvas.drawText(fitSingleLine(student.className, valPaint, col2X - col1X - 80f), col1X + 74f, infoTop + 36f, valPaint)
        canvas.drawText("Guardian:", col2X, infoTop + 36f, lblPaint)
        canvas.drawText(fitSingleLine(student.guardianName.ifBlank { "—" }, valPaint, colWidth - 52f), col2X + 54f, infoTop + 36f, valPaint)

        canvas.drawText("Guardian Ph:", col1X, infoTop + 54f, lblPaint)
        canvas.drawText(fitSingleLine(student.guardianPhone.ifBlank { "—" }, valPaint, col2X - col1X - 80f), col1X + 74f, infoTop + 54f, valPaint)
        canvas.drawText("Attendance:", col2X, infoTop + 54f, lblPaint)
        canvas.drawText("${student.attendanceRate}%", col2X + 62f, infoTop + 54f, valPaint)

        canvas.drawText("Fee Status:", col1X, infoTop + 72f, lblPaint)
        val feeLabel = if (student.feeDue == 0L) "Cleared (No Dues)" else "Pending Rs. %,d".format(student.feeDue)
        canvas.drawText(fitSingleLine(feeLabel, valPaint, col2X - col1X - 75f), col1X + 74f, infoTop + 72f, valPaint)
        canvas.drawText("Session:", col2X, infoTop + 72f, lblPaint)
        canvas.drawText(fitSingleLine(brand.sessionName.ifBlank { "Current" }, valPaint, colWidth - 48f), col2X + 48f, infoTop + 72f, valPaint)

        y = infoBottom + 18f

        // Table columns across 515f width (MARGIN=40 to 555)
        val tableWidth = PAGE_WIDTH - 2 * MARGIN
        val colOffsets =
          floatArrayOf(
            MARGIN,
            MARGIN + 150f, // Subject (150)
            MARGIN + 245f, // Exam (95)
            MARGIN + 295f, // Max (50)
            MARGIN + 350f, // Obtained (55)
            MARGIN + 395f, // % (45)
            MARGIN + 440f, // Grade (45)
            MARGIN + tableWidth, // Remarks (75)
          )

        fun drawTableHeader(topY: Float): Float {
          val h = 24f
          canvas.drawRect(RectF(MARGIN, topY, PAGE_WIDTH - MARGIN, topY + h), Paint().apply { color = Color.parseColor("#0F294A") })
          val thPaint = Paint().apply { color = Color.WHITE; textSize = 9.2f; isFakeBoldText = true; isAntiAlias = true }
          val headers = listOf("Subject", "Exam", "Max", "Obtained", "%", "Grade", "Remarks")
          headers.forEachIndexed { idx, title ->
            canvas.drawText(title, colOffsets[idx] + 5f, topY + 16f, thPaint)
          }
          return topY + h
        }

        y = drawTableHeader(y)

        val cellPaint = Paint().apply { color = Color.parseColor("#0F172A"); textSize = 9.3f; isAntiAlias = true }
        val rowHeight = 22f
        if (marks.isEmpty()) {
          canvas.drawRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 28f), gridPaint)
          canvas.drawText("No subject marks recorded yet.", MARGIN + 10f, y + 18f, cellPaint)
          y += 28f
        } else {
          marks.forEachIndexed { index, m ->
            if (y + rowHeight > PAGE_HEIGHT - 145f) {
              document.finishPage(page)
              pageNumber += 1
              page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
              canvas = page.canvas
              y = drawDocumentLetterhead(canvas, brand, docTitle, docSubtitle, pageNumber, isFirst = false)
              y = drawTableHeader(y)
            }
            if (index % 2 == 1) {
              canvas.drawRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowHeight), Paint().apply { color = Color.parseColor("#F8FAFC") })
            }
            canvas.drawRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowHeight), gridPaint)
            for (i in 1 until colOffsets.size - 1) {
              canvas.drawLine(colOffsets[i], y, colOffsets[i], y + rowHeight, gridPaint)
            }
            val pct = (m.obtainedMarks * 100) / m.maxMarks.coerceAtLeast(1)
            val cells =
              listOf(
                m.subjectName,
                m.examTitle,
                m.maxMarks.toString(),
                m.obtainedMarks.toString(),
                "$pct%",
                m.grade,
                m.remarks.ifBlank { "—" },
              )
            cells.forEachIndexed { idx, txt ->
              val maxW = (colOffsets[idx + 1] - colOffsets[idx]) - 8f
              val p =
                if (idx == 5) {
                  Paint(cellPaint).apply {
                    isFakeBoldText = true
                    color = if (m.grade == "F") Color.parseColor("#DC2626") else Color.parseColor("#047857")
                  }
                } else {
                  cellPaint
                }
              canvas.drawText(fitSingleLine(txt, p, maxW), colOffsets[idx] + 5f, y + 14.5f, p)
            }
            y += rowHeight
          }
        }

        // Grand Total Summary Box
        y += 12f
        if (y + 115f > PAGE_HEIGHT - 60f) {
          document.finishPage(page)
          pageNumber += 1
          page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
          canvas = page.canvas
          y = drawDocumentLetterhead(canvas, brand, docTitle, docSubtitle, pageNumber, isFirst = false)
        }

        val summaryTop = y
        val summaryBottom = summaryTop + 44f
        canvas.drawRect(RectF(MARGIN, summaryTop, PAGE_WIDTH - MARGIN, summaryBottom), Paint().apply { color = Color.parseColor("#EFF6FF") })
        canvas.drawRect(
          RectF(MARGIN, summaryTop, PAGE_WIDTH - MARGIN, summaryBottom),
          Paint().apply {
            color = Color.parseColor("#0F294A")
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
          },
        )
        val sumBold = Paint().apply { color = Color.parseColor("#0F294A"); textSize = 10.5f; isFakeBoldText = true; isAntiAlias = true }
        val passStatus = if (aggregatePct >= 50) "PASSED" else "NEEDS IMPROVEMENT"
        canvas.drawText("Grand Total: $totalObtained / $totalMax", MARGIN + 12f, summaryTop + 18f, sumBold)
        canvas.drawText("Aggregate: $aggregatePct%", MARGIN + 195f, summaryTop + 18f, sumBold)
        canvas.drawText("Final Grade: $overallGrade", MARGIN + 310f, summaryTop + 18f, sumBold)
        canvas.drawText(
          "Result: $passStatus",
          MARGIN + 410f,
          summaryTop + 18f,
          Paint(sumBold).apply { color = if (aggregatePct >= 50) Color.parseColor("#047857") else Color.parseColor("#DC2626") },
        )
        canvas.drawText(
          "Attendance: ${student.attendanceRate}%   |   Fee Balance: ${if (student.feeDue == 0L) "Cleared" else "Rs. %,d".format(student.feeDue)}",
          MARGIN + 12f,
          summaryTop + 34f,
          Paint().apply { color = Color.parseColor("#334155"); textSize = 9.2f; isAntiAlias = true },
        )

        // Three Signature Lines
        val sigY = (summaryBottom + 64f).coerceAtMost(PAGE_HEIGHT - 68f)
        val sigPaint = Paint().apply { color = Color.parseColor("#334155"); textSize = 9f; isFakeBoldText = true; isAntiAlias = true }
        val linePaint = Paint().apply { color = Color.parseColor("#64748B"); strokeWidth = 1f }
        val sigWidth = 135f
        val x1 = MARGIN
        val x2 = (PAGE_WIDTH - sigWidth) / 2f
        val x3 = PAGE_WIDTH - MARGIN - sigWidth

        canvas.drawLine(x1, sigY, x1 + sigWidth, sigY, linePaint)
        drawCenteredText(canvas, "Class Teacher", x1 + sigWidth / 2f, sigY + 13f, sigPaint)

        canvas.drawLine(x2, sigY, x2 + sigWidth, sigY, linePaint)
        drawCenteredText(canvas, "Controller of Exams", x2 + sigWidth / 2f, sigY + 13f, sigPaint)

        canvas.drawLine(x3, sigY, x3 + sigWidth, sigY, linePaint)
        val principalLabel =
          if (brand.principalName.isNotBlank()) "Principal (${brand.principalName})" else "Principal / Director"
        drawCenteredText(canvas, fitSingleLine(principalLabel, sigPaint, sigWidth + 18f), x3 + sigWidth / 2f, sigY + 13f, sigPaint)

        document.finishPage(page)
        val baos = ByteArrayOutputStream()
        document.writeTo(baos)
        baos.toByteArray()
      } finally {
        runCatching { document.close() }
      }
    }.getOrElse {
      val fallbackLines =
        mutableListOf(
          "## Student Details",
          "Name: ${student.fullName} (${student.rollNumber})",
          "Class: ${student.className} | Guardian: ${student.guardianName}",
          "Attendance: ${student.attendanceRate}% | Fee Due: ${"Rs. %,d".format(student.feeDue)}",
          "",
          "## Marks Breakdown",
        ) +
          marks.map { "${it.subjectName} (${it.examTitle}): ${it.obtainedMarks}/${it.maxMarks} | Grade ${it.grade}" } +
          listOf("", "## Grand Total: $totalObtained/$totalMax | $aggregatePct% (Grade $overallGrade)")
      buildPortablePdfBytes(brand, docTitle, docSubtitle, fallbackLines)
    }
  }

  fun buildCertificatePdfBytes(
    brand: PdfInstitutionBrand,
    cert: CertificateRecordEntity,
  ): ByteArray {
    return runCatching {
      val document = PdfDocument()
      try {
        val page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
        val c = page.canvas

        // Parchment white page + Ornamental double navy/gold certificate borders
        c.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), Paint().apply { color = Color.parseColor("#FFFEFA") })
        c.drawRect(
          RectF(24f, 24f, PAGE_WIDTH - 24f, PAGE_HEIGHT - 24f),
          Paint().apply { color = Color.parseColor("#0F294A"); style = Paint.Style.STROKE; strokeWidth = 4f },
        )
        c.drawRect(
          RectF(33f, 33f, PAGE_WIDTH - 33f, PAGE_HEIGHT - 33f),
          Paint().apply { color = Color.parseColor("#D4AF37"); style = Paint.Style.STROKE; strokeWidth = 1.8f },
        )
        c.drawRect(
          RectF(39f, 39f, PAGE_WIDTH - 39f, PAGE_HEIGHT - 39f),
          Paint().apply { color = Color.parseColor("#0F294A"); style = Paint.Style.STROKE; strokeWidth = 0.8f },
        )

        val centerX = PAGE_WIDTH / 2f

        // Centered Top Crest / Logo
        drawInstitutionLogoOrCrest(c, brand, RectF(centerX - 36f, 56f, centerX + 36f, 128f))

        val instTitlePaint =
          Paint().apply {
            color = Color.parseColor("#0F294A")
            textSize = 21f
            isFakeBoldText = true
            isAntiAlias = true
          }
        drawCenteredText(c, fitSingleLine(brand.name.uppercase(), instTitlePaint, PAGE_WIDTH - 110f), centerX, 160f, instTitlePaint)

        val subPaint =
          Paint().apply {
            color = Color.parseColor("#475569")
            textSize = 10.5f
            isAntiAlias = true
          }
        val instMeta =
          listOfNotNull(
            brand.typeLabel.takeIf { it.isNotBlank() },
            brand.sessionName.takeIf { it.isNotBlank() }?.let { "Academic Session $it" },
          ).joinToString("  •  ")
        var y = 178f
        if (instMeta.isNotBlank()) {
          drawCenteredText(c, fitSingleLine(instMeta, subPaint, PAGE_WIDTH - 110f), centerX, y, subPaint)
          y += 15f
        }
        if (brand.address.isNotBlank()) {
          drawCenteredText(c, fitSingleLine(brand.address, subPaint, PAGE_WIDTH - 110f), centerX, y, subPaint)
          y += 15f
        }
        val contact =
          listOfNotNull(
            brand.phone.takeIf { it.isNotBlank() }?.let { "Ph: $it" },
            brand.email.takeIf { it.isNotBlank() },
          ).joinToString("  |  ")
        if (contact.isNotBlank()) {
          drawCenteredText(c, fitSingleLine(contact, subPaint, PAGE_WIDTH - 110f), centerX, y, subPaint)
          y += 14f
        }

        // Gold ornamental divider
        c.drawLine(85f, y + 6f, PAGE_WIDTH - 85f, y + 6f, Paint().apply { color = Color.parseColor("#D4AF37"); strokeWidth = 1.8f })
        y += 38f

        // Certificate Type Ribbon Banner
        val bannerRect = RectF(100f, y, PAGE_WIDTH - 100f, y + 36f)
        c.drawRoundRect(bannerRect, 6f, 6f, Paint().apply { color = Color.parseColor("#0F294A") })
        c.drawRoundRect(bannerRect, 6f, 6f, Paint().apply { color = Color.parseColor("#D4AF37"); style = Paint.Style.STROKE; strokeWidth = 1.5f })
        val ribbonTextPaint = Paint().apply { color = Color.parseColor("#FDE68A"); textSize = 15f; isFakeBoldText = true; isAntiAlias = true }
        drawCenteredText(c, "CERTIFICATE OF ${cert.certificateType.uppercase()}", centerX, y + 23f, ribbonTextPaint)
        y += 60f

        // Reference & Issue Date row
        val refPaint = Paint().apply { color = Color.parseColor("#334155"); textSize = 10f; isFakeBoldText = true; isAntiAlias = true }
        c.drawText("Reference No: ${cert.referenceNo}", 64f, y, refPaint)
        val dateTxt = "Issue Date: ${cert.issueDate}"
        c.drawText(dateTxt, PAGE_WIDTH - 64f - refPaint.measureText(dateTxt), y, refPaint)
        y += 42f

        // Formal Certification Text
        val leadPaint = Paint().apply { color = Color.parseColor("#334155"); textSize = 13f; isAntiAlias = true }
        drawCenteredText(c, "This is to proudly certify that", centerX, y, leadPaint)
        y += 38f

        val recipientPaint = Paint().apply { color = Color.parseColor("#0F294A"); textSize = 24f; isFakeBoldText = true; isAntiAlias = true }
        drawCenteredText(c, fitSingleLine(cert.recipientName, recipientPaint, PAGE_WIDTH - 120f), centerX, y, recipientPaint)
        c.drawLine(120f, y + 8f, PAGE_WIDTH - 120f, y + 8f, Paint().apply { color = Color.parseColor("#D4AF37"); strokeWidth = 1.6f })
        y += 34f

        val memberLine = "is a bonafide member of ${brand.name} and is awarded this"
        wrapText(memberLine, leadPaint, PAGE_WIDTH - 128f).forEach { ln ->
          drawCenteredText(c, ln, centerX, y, leadPaint)
          y += 18f
        }
        drawCenteredText(c, "${cert.certificateType} Certificate.", centerX, y, Paint(leadPaint).apply { isFakeBoldText = true })
        y += 28f

        // Bordered Citation Box
        val citPaint = Paint().apply { color = Color.parseColor("#1E293B"); textSize = 11.5f; isAntiAlias = true }
        val citLines = wrapText(cert.remarks, citPaint, PAGE_WIDTH - 164f)
        val boxHeight = (citLines.size.coerceAtLeast(1) * 18f + 34f).coerceAtLeast(74f)
        val citBox = RectF(64f, y, PAGE_WIDTH - 64f, y + boxHeight)
        c.drawRoundRect(citBox, 8f, 8f, Paint().apply { color = Color.parseColor("#F8FAFC") })
        c.drawRoundRect(citBox, 8f, 8f, Paint().apply { color = Color.parseColor("#CBD5E1"); style = Paint.Style.STROKE; strokeWidth = 1.2f })
        var cy = y + 26f
        citLines.forEach { ln ->
          drawCenteredText(c, ln, centerX, cy, citPaint)
          cy += 18f
        }

        // Official Seal & Principal Signature Block
        val footerAreaY = 716f
        // Circular Seal Left
        val sealCx = 128f
        val sealCy = footerAreaY - 10f
        c.drawCircle(sealCx, sealCy, 36f, Paint().apply { color = Color.parseColor("#0F294A"); style = Paint.Style.STROKE; strokeWidth = 1.8f })
        c.drawCircle(sealCx, sealCy, 30f, Paint().apply { color = Color.parseColor("#D4AF37"); style = Paint.Style.STROKE; strokeWidth = 1f })
        val sealPaint = Paint().apply { color = Color.parseColor("#0F294A"); textSize = 8f; isFakeBoldText = true; isAntiAlias = true }
        drawCenteredText(c, initialsFor(brand.name), sealCx, sealCy - 3f, Paint(sealPaint).apply { textSize = 13f })
        drawCenteredText(c, "OFFICIAL SEAL", sealCx, sealCy + 11f, sealPaint)

        // Principal Signature Right
        val sigLineX1 = PAGE_WIDTH - 245f
        val sigLineX2 = PAGE_WIDTH - 64f
        val sigMid = (sigLineX1 + sigLineX2) / 2f
        c.drawLine(sigLineX1, footerAreaY + 4f, sigLineX2, footerAreaY + 4f, Paint().apply { color = Color.parseColor("#0F294A"); strokeWidth = 1.2f })
        val sigName = brand.principalName.ifBlank { "Authorized Signatory" }
        drawCenteredText(c, fitSingleLine(sigName, refPaint, 180f), sigMid, footerAreaY + 19f, refPaint)
        drawCenteredText(c, "Principal / Director", sigMid, footerAreaY + 32f, Paint().apply { color = Color.parseColor("#475569"); textSize = 9f; isAntiAlias = true })
        drawCenteredText(c, fitSingleLine(brand.name, subPaint, 180f), sigMid, footerAreaY + 45f, Paint().apply { color = Color.parseColor("#64748B"); textSize = 8.5f; isAntiAlias = true })

        document.finishPage(page)
        val baos = ByteArrayOutputStream()
        document.writeTo(baos)
        baos.toByteArray()
      } finally {
        runCatching { document.close() }
      }
    }.getOrElse {
      buildPortablePdfBytes(
        brand,
        "CERTIFICATE OF ${cert.certificateType.uppercase()}",
        "Ref: ${cert.referenceNo} • Issue Date: ${cert.issueDate}",
        listOf(
          "This is to certify that ${cert.recipientName} is a bonafide member of ${brand.name}.",
          cert.remarks,
          "Principal / Director: ${brand.principalName.ifBlank { "Authorized Signatory" }}",
        ),
      )
    }
  }

  private fun buildPortablePdfBytes(
    brand: PdfInstitutionBrand,
    title: String,
    subtitle: String,
    lines: List<String>,
  ): ByteArray {
    fun escPdf(s: String): String =
      s.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
    val headerLines =
      listOfNotNull(
        brand.name,
        listOfNotNull(
          brand.address.takeIf { it.isNotBlank() },
          brand.phone.takeIf { it.isNotBlank() },
          brand.principalName.takeIf { it.isNotBlank() }?.let { "Principal: $it" },
        ).joinToString(" | ").takeIf { it.isNotBlank() },
        title,
        subtitle,
        "",
      )
    val footerLine =
      listOfNotNull(
        brand.name,
        brand.phone.takeIf { it.isNotBlank() },
      ).joinToString(" • ")
    val allLines = headerLines + lines.map { it.removePrefix("## ") } + listOf("", footerLine)
    val contentStream =
      buildString {
        append("BT\n/F1 11 Tf\n42 780 Td\n15 TL\n")
        allLines.forEach { line ->
          append("(${escPdf(line)}) Tj T*\n")
        }
        append("ET\n")
      }
    val pdf =
      buildString {
        append("%PDF-1.4\n")
        append("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n")
        append("2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n")
        append("3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >> endobj\n")
        append("4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n")
        append("5 0 obj << /Length ${contentStream.length} >>\nstream\n")
        append(contentStream)
        append("endstream\nendobj\n")
        append("trailer << /Root 1 0 R >>\n%%EOF\n")
      }
    return pdf.toByteArray(Charsets.US_ASCII)
  }

  fun buildSpreadsheetXml(
    sheetName: String,
    headers: List<String>,
    rows: List<List<String>>,
  ): String {
    fun esc(v: String): String =
      v.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    val sb = StringBuilder()
    sb.append("""<?xml version="1.0"?>""").append('\n')
    sb.append("""<?mso-application progid="Excel.Sheet"?>""").append('\n')
    sb.append(
      """<Workbook xmlns="urn:schemas-microsoft-com:office:spreadsheet" """ +
        """xmlns:ss="urn:schemas-microsoft-com:office:spreadsheet">"""
    ).append('\n')
    sb.append("""  <Worksheet ss:Name="${esc(sheetName.take(30))}">""").append('\n')
    sb.append("    <Table>\n")
    sb.append("      <Row>\n")
    headers.forEach { h ->
      sb.append("""        <Cell><Data ss:Type="String">${esc(h)}</Data></Cell>""").append('\n')
    }
    sb.append("      </Row>\n")
    rows.forEach { row ->
      sb.append("      <Row>\n")
      row.forEach { cell ->
        val num = cell.toDoubleOrNull()
        if (num != null && !cell.startsWith("0") && cell.length < 12) {
          sb.append("""        <Cell><Data ss:Type="Number">$cell</Data></Cell>""").append('\n')
        } else {
          sb.append("""        <Cell><Data ss:Type="String">${esc(cell)}</Data></Cell>""").append('\n')
        }
      }
      sb.append("      </Row>\n")
    }
    sb.append("    </Table>\n")
    sb.append("  </Worksheet>\n")
    sb.append("</Workbook>")
    return sb.toString()
  }

  fun writePdfToUri(
    context: Context,
    uri: Uri,
    title: String,
    subtitle: String,
    lines: List<String>,
    brand: PdfInstitutionBrand = PdfInstitutionBrand(),
  ): Result<String> =
    runCatching {
      val bytes = buildPdfBytes(title, subtitle, lines, brand)
      context.contentResolver.openOutputStream(uri)?.use { out: OutputStream ->
        out.write(bytes)
        out.flush()
      } ?: error("Unable to open destination file.")
      "PDF exported (${(bytes.size / 1024).coerceAtLeast(1)} KB)"
    }

  fun writeResultCardPdfToUri(
    context: Context,
    uri: Uri,
    brand: PdfInstitutionBrand,
    student: StudentRecord,
    marks: List<ExamMarkEntity>,
    totalObtained: Int,
    totalMax: Int,
    aggregatePct: Int,
    overallGrade: String,
  ): Result<String> =
    runCatching {
      val bytes =
        buildResultCardPdfBytes(
          brand = brand,
          student = student,
          marks = marks,
          totalObtained = totalObtained,
          totalMax = totalMax,
          aggregatePct = aggregatePct,
          overallGrade = overallGrade,
        )
      context.contentResolver.openOutputStream(uri)?.use { out ->
        out.write(bytes)
        out.flush()
      } ?: error("Unable to write Result Card PDF.")
      "Result Card PDF exported (${(bytes.size / 1024).coerceAtLeast(1)} KB)"
    }

  fun writeCertificatePdfToUri(
    context: Context,
    uri: Uri,
    brand: PdfInstitutionBrand,
    cert: CertificateRecordEntity,
  ): Result<String> =
    runCatching {
      val bytes = buildCertificatePdfBytes(brand, cert)
      context.contentResolver.openOutputStream(uri)?.use { out ->
        out.write(bytes)
        out.flush()
      } ?: error("Unable to write Certificate PDF.")
      "Certificate PDF exported (${(bytes.size / 1024).coerceAtLeast(1)} KB)"
    }

  fun writePdfToInternalAppDir(
    context: Context,
    fileName: String,
    title: String,
    subtitle: String,
    lines: List<String>,
    brand: PdfInstitutionBrand = PdfInstitutionBrand(),
  ): Result<File> =
    runCatching {
      val dir = File(context.filesDir, "ems_documents").apply { mkdirs() }
      val file = File(dir, fileName)
      file.writeBytes(buildPdfBytes(title, subtitle, lines, brand))
      file
    }

  fun writeCertificatePdfToInternalAppDir(
    context: Context,
    fileName: String,
    brand: PdfInstitutionBrand,
    cert: CertificateRecordEntity,
  ): Result<File> =
    runCatching {
      val dir = File(context.filesDir, "ems_documents").apply { mkdirs() }
      val file = File(dir, fileName)
      file.writeBytes(buildCertificatePdfBytes(brand, cert))
      file
    }

  fun writeExcelToUri(
    context: Context,
    uri: Uri,
    sheetName: String,
    headers: List<String>,
    rows: List<List<String>>,
  ): Result<String> =
    runCatching {
      val xml = buildSpreadsheetXml(sheetName, headers, rows)
      context.contentResolver.openOutputStream(uri)?.use { out ->
        out.write(xml.toByteArray(Charsets.UTF_8))
        out.flush()
      } ?: error("Unable to write Excel file.")
      "Excel spreadsheet exported (${rows.size} rows)."
    }
}
