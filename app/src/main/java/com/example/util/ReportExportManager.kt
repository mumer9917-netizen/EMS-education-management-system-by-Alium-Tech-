package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.OutputStream

object ReportExportManager {

  fun buildPdfBytes(
    title: String,
    subtitle: String,
    lines: List<String>,
    footer: String = "Generated Offline by EMS • Happy Institute, Happy Future. • Prepared by Alium Tech",
  ): ByteArray {
    return runCatching {
      val document = PdfDocument()
      try {
        val pageWidth = 595
        val pageHeight = 842
        val margin = 42f
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var canvas = page.canvas

        fun drawPageFrame(c: Canvas, isFirst: Boolean) {
          val bgPaint = Paint().apply { color = Color.parseColor("#FFFFFF") }
          c.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)

          val borderPaint =
            Paint().apply {
              color = Color.parseColor("#0EA5E9")
              style = Paint.Style.STROKE
              strokeWidth = 3f
            }
          c.drawRect(RectF(20f, 20f, pageWidth - 20f, pageHeight - 20f), borderPaint)

          val goldBorder =
            Paint().apply {
              color = Color.parseColor("#D4AF37")
              style = Paint.Style.STROKE
              strokeWidth = 1.5f
            }
          c.drawRect(RectF(26f, 26f, pageWidth - 26f, pageHeight - 26f), goldBorder)

          if (isFirst) {
            val headerFill = Paint().apply { color = Color.parseColor("#0A1628") }
            c.drawRect(RectF(28f, 28f, pageWidth - 28f, 118f), headerFill)

            val titlePaint =
              Paint().apply {
                color = Color.parseColor("#FFFFFF")
                textSize = 20f
                isFakeBoldText = true
              }
            c.drawText(title, margin, 68f, titlePaint)

            val subPaint =
              Paint().apply {
                color = Color.parseColor("#38BDF8")
                textSize = 12f
              }
            c.drawText(subtitle, margin, 94f, subPaint)
          }

          val footerPaint =
            Paint().apply {
              color = Color.parseColor("#64748B")
              textSize = 9.5f
            }
          c.drawText(footer, margin, pageHeight - 36f, footerPaint)
        }

        drawPageFrame(canvas, isFirst = true)
        var y = 148f
        val bodyPaint =
          Paint().apply {
            color = Color.parseColor("#0F172A")
            textSize = 11.5f
          }
        val headingPaint =
          Paint().apply {
            color = Color.parseColor("#0369A1")
            textSize = 13f
            isFakeBoldText = true
          }

        lines.forEach { rawLine ->
          if (y > pageHeight - 66f) {
            document.finishPage(page)
            pageNumber += 1
            page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            canvas = page.canvas
            drawPageFrame(canvas, isFirst = false)
            y = 58f
          }
          val isHeaderLine = rawLine.startsWith("## ")
          val cleanLine = rawLine.removePrefix("## ")
          canvas.drawText(cleanLine, margin, y, if (isHeaderLine) headingPaint else bodyPaint)
          y += if (isHeaderLine) 22f else 18f
        }

        document.finishPage(page)
        val baos = ByteArrayOutputStream()
        document.writeTo(baos)
        baos.toByteArray()
      } finally {
        runCatching { document.close() }
      }
    }.getOrElse {
      buildPortablePdfBytes(title, subtitle, lines, footer)
    }
  }

  private fun buildPortablePdfBytes(
    title: String,
    subtitle: String,
    lines: List<String>,
    footer: String,
  ): ByteArray {
    fun escPdf(s: String): String =
      s.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
    val allLines = listOf(title, subtitle, "") + lines.map { it.removePrefix("## ") } + listOf("", footer)
    val contentStream =
      buildString {
        append("BT\n/F1 12 Tf\n42 780 Td\n16 TL\n")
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
  ): Result<String> =
    runCatching {
      val bytes = buildPdfBytes(title, subtitle, lines)
      context.contentResolver.openOutputStream(uri)?.use { out: OutputStream ->
        out.write(bytes)
        out.flush()
      } ?: error("Unable to open destination file.")
      "PDF exported (${bytes.size / 1024} KB)"
    }

  fun writePdfToInternalAppDir(
    context: Context,
    fileName: String,
    title: String,
    subtitle: String,
    lines: List<String>,
  ): Result<File> =
    runCatching {
      val dir = File(context.filesDir, "ems_documents").apply { mkdirs() }
      val file = File(dir, fileName)
      file.writeBytes(buildPdfBytes(title, subtitle, lines))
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
