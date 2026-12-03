package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.R
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItem
import com.example.data.model.ReceiptEntity
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

object PdfExporter {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("ms", "MY")).apply {
        maximumFractionDigits = 2
    }

    private fun formatMoney(amount: Double): String {
        return "RM " + String.format(Locale.US, "%,.2f", amount)
    }

    /**
     * Generates an actual A4 PDF document (595 x 842 pt) for the invoice.
     * Incorporates branding, client info, itemized table, offline large QR code, and blue PAID stamp.
     */
    fun exportInvoiceToA4Pdf(
        context: Context,
        invoice: InvoiceEntity,
        items: List<InvoiceItem>
    ): File {
        val pdfDoc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // ISO A4 (595x842 pt)
        val page = pdfDoc.startPage(pageInfo)
        val canvas = page.canvas

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val width = 595f
        val height = 842f
        val margin = 36f

        // Background
        canvas.drawColor(Color.WHITE)

        // Template accent colors based on templateId
        val (primaryColor, accentColor, headerBg) = getTemplateColors(invoice.templateId)

        // 1. Header Banner / Top Bar
        paint.color = headerBg
        canvas.drawRect(0f, 0f, width, 85f, paint)

        // Try drawing header logo/icon if available
        try {
            val logoBmp = BitmapFactory.decodeResource(context.resources, R.drawable.ic_launcher_fg)
            if (logoBmp != null) {
                val scaledLogo = Bitmap.createScaledBitmap(logoBmp, 52, 52, true)
                canvas.drawBitmap(scaledLogo, margin, 16f, paint)
            }
        } catch (e: Exception) {
            // fallback
        }

        // App/Company Title
        paint.color = if (headerBg == Color.WHITE) primaryColor else Color.WHITE
        paint.textSize = 20f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("ISH INV & RECEIPT", margin + 60f, 40f, paint)

        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Penyelesaian Invois & Resit Luar Talian Rasmi", margin + 60f, 56f, paint)

        // Document Label: INVOIS
        paint.textSize = 24f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("INVOIS", width - margin, 42f, paint)

        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(invoice.invoiceNumber, width - margin, 58f, paint)
        paint.textAlign = Paint.Align.LEFT

        // Top decorative accent line
        paint.color = accentColor
        canvas.drawRect(0f, 85f, width, 88f, paint)

        // 2. Invoice Meta & Client Info Section
        var currentY = 120f

        // Client Info (Bill To)
        paint.color = primaryColor
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("BIL KEPADA:", margin, currentY, paint)

        paint.color = Color.DKGRAY
        paint.textSize = 13f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText(invoice.clientName.ifBlank { "Pelanggan" }, margin, currentY + 18f, paint)

        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        var clientOffset = currentY + 32f
        if (invoice.clientAddress.isNotBlank()) {
            val addrLines = invoice.clientAddress.split("\n")
            for (line in addrLines.take(3)) {
                canvas.drawText(line, margin, clientOffset, paint)
                clientOffset += 13f
            }
        }
        if (invoice.clientPhone.isNotBlank()) {
            canvas.drawText("Tel: ${invoice.clientPhone}", margin, clientOffset, paint)
            clientOffset += 13f
        }
        if (invoice.clientEmail.isNotBlank()) {
            canvas.drawText("Email: ${invoice.clientEmail}", margin, clientOffset, paint)
            clientOffset += 13f
        }

        // Invoice Meta (Dates & Status) on the right
        val rightX = width - margin - 180f
        paint.color = primaryColor
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("BUTIRAN INVOIS:", rightX, currentY, paint)

        paint.color = Color.DKGRAY
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Tarikh Dikeluarkan : ${invoice.issueDate.ifBlank { "-" }}", rightX, currentY + 18f, paint)
        canvas.drawText("Tarikh Akhir : ${invoice.dueDate.ifBlank { "-" }}", rightX, currentY + 32f, paint)
        canvas.drawText("Status Bayaran : ${if (invoice.isPaid) "LUNAS (PAID)" else "BELUM BAYAR (UNPAID)"}", rightX, currentY + 46f, paint)
        if (invoice.isPaid && !invoice.paidDate.isNullOrBlank()) {
            canvas.drawText("Tarikh Bayaran : ${invoice.paidDate}", rightX, currentY + 60f, paint)
        }

        // 3. Items Table Header
        currentY = (clientOffset.coerceAtLeast(currentY + 75f)) + 20f

        paint.color = primaryColor
        canvas.drawRect(margin, currentY, width - margin, currentY + 24f, paint)

        paint.color = Color.WHITE
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("#", margin + 8f, currentY + 16f, paint)
        canvas.drawText("Keterangan Item / Perkhidmatan", margin + 30f, currentY + 16f, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Kuantiti", width - margin - 140f, currentY + 16f, paint)
        canvas.drawText("Harga Seunit", width - margin - 70f, currentY + 16f, paint)
        canvas.drawText("Jumlah", width - margin - 10f, currentY + 16f, paint)
        paint.textAlign = Paint.Align.LEFT

        currentY += 24f

        // Table Rows
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        var rowColorToggle = false

        for ((index, item) in items.withIndex()) {
            val rowHeight = 22f
            if (rowColorToggle) {
                paint.color = 0xFFF8F9FA.toInt()
                canvas.drawRect(margin, currentY, width - margin, currentY + rowHeight, paint)
            }
            rowColorToggle = !rowColorToggle

            // Border bottom
            paint.color = 0xFFE0E0E0.toInt()
            paint.strokeWidth = 0.5f
            canvas.drawLine(margin, currentY + rowHeight, width - margin, currentY + rowHeight, paint)

            paint.color = Color.DKGRAY
            canvas.drawText("${index + 1}", margin + 8f, currentY + 15f, paint)
            val desc = if (item.description.length > 45) item.description.take(43) + "..." else item.description
            canvas.drawText(desc, margin + 30f, currentY + 15f, paint)

            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(String.format(Locale.US, "%.1f", item.quantity), width - margin - 140f, currentY + 15f, paint)
            canvas.drawText(formatMoney(item.unitPrice), width - margin - 70f, currentY + 15f, paint)
            canvas.drawText(formatMoney(item.total), width - margin - 10f, currentY + 15f, paint)
            paint.textAlign = Paint.Align.LEFT

            currentY += rowHeight
        }

        currentY += 15f

        // 4. Totals Block (Right aligned)
        val totalsX = width - margin - 190f
        paint.textSize = 9.5f
        paint.color = Color.DKGRAY
        canvas.drawText("Jumlah Kecil:", totalsX, currentY, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(formatMoney(invoice.subtotal), width - margin - 10f, currentY, paint)
        paint.textAlign = Paint.Align.LEFT

        if (invoice.taxPercent > 0) {
            currentY += 15f
            canvas.drawText("Cukai (${invoice.taxPercent}%):", totalsX, currentY, paint)
            val taxAmount = invoice.subtotal * (invoice.taxPercent / 100.0)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(formatMoney(taxAmount), width - margin - 10f, currentY, paint)
            paint.textAlign = Paint.Align.LEFT
        }

        if (invoice.discountAmount > 0) {
            currentY += 15f
            canvas.drawText("Diskaun:", totalsX, currentY, paint)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText("-${formatMoney(invoice.discountAmount)}", width - margin - 10f, currentY, paint)
            paint.textAlign = Paint.Align.LEFT
        }

        currentY += 18f
        // Grand Total Box
        paint.color = primaryColor
        canvas.drawRect(totalsX - 10f, currentY - 14f, width - margin, currentY + 16f, paint)

        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 12f
        canvas.drawText("JUMLAH BESAR:", totalsX, currentY + 6f, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText(formatMoney(invoice.totalAmount), width - margin - 10f, currentY + 6f, paint)
        paint.textAlign = Paint.Align.LEFT

        // 5. Payment Instructions & Large Offline QR Code
        val bottomSectionY = currentY + 45f

        // Payment Info on Left
        paint.color = primaryColor
        paint.textSize = 11f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("MAKLUMAT PEMBAYARAN:", margin, bottomSectionY, paint)

        paint.color = Color.DKGRAY
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        var payOffset = bottomSectionY + 16f
        for (line in invoice.paymentInstructions.split("\n")) {
            canvas.drawText(line, margin, payOffset, paint)
            payOffset += 13f
        }

        if (invoice.notes.isNotBlank()) {
            payOffset += 6f
            paint.color = primaryColor
            paint.textSize = 10f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("CATATAN:", margin, payOffset, paint)
            payOffset += 14f
            paint.color = Color.DKGRAY
            paint.textSize = 8.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            for (line in invoice.notes.split("\n")) {
                canvas.drawText(line, margin, payOffset, paint)
                payOffset += 12f
            }
        }

        // 6. Large Offline QR Code
        val qrSize = 105f
        val qrX = width - margin - qrSize - 10f
        val qrY = bottomSectionY - 5f

        // Outer rounded border for QR
        paint.color = 0xFFF1F5F9.toInt()
        val qrCard = RectF(qrX - 8f, qrY - 8f, qrX + qrSize + 8f, qrY + qrSize + 22f)
        canvas.drawRoundRect(qrCard, 8f, 8f, paint)

        try {
            val qrContent = invoice.qrData.ifBlank { "https://pay.ishinv.com/verify?inv=${invoice.invoiceNumber}" }
            val qrBitmap = QrCodeGenerator.generateQrBitmap(qrContent, size = 256, darkColor = primaryColor)
            val destRect = RectF(qrX, qrY, qrX + qrSize, qrY + qrSize)
            canvas.drawBitmap(qrBitmap, null, destRect, paint)

            paint.color = primaryColor
            paint.textSize = 7.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText("IMBAS UNTUK BAYARAN", qrX + qrSize / 2f, qrY + qrSize + 14f, paint)
            paint.textAlign = Paint.Align.LEFT
        } catch (e: Exception) {
            // fallback
        }

        // 7. Blue "PAID" Stamp if marked as paid!
        if (invoice.isPaid) {
            drawBluePaidStamp(canvas, width / 2f, height - 170f, invoice.paidDate ?: "")
        }

        // 8. Footer Note
        paint.color = 0xFF94A3B8.toInt()
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("Invois digital ini dijana melalui aplikasi ISH INV & RECEIPT. Sah tanpa tandatangan fizikal.", width / 2f, height - 20f, paint)
        paint.textAlign = Paint.Align.LEFT

        pdfDoc.finishPage(page)

        // Write to output file
        val outputDir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val outputFile = File(outputDir, "${invoice.invoiceNumber}.pdf")
        FileOutputStream(outputFile).use { out ->
            pdfDoc.writeTo(out)
        }
        pdfDoc.close()

        return outputFile
    }

    /**
     * Generates a 4 x 7 Inches PDF document (288 x 504 pt) for the receipt.
     */
    fun exportReceiptTo4x7Pdf(
        context: Context,
        receipt: ReceiptEntity,
        items: List<InvoiceItem>
    ): File {
        val pdfDoc = PdfDocument()
        val width = 288 // 4 inches * 72 pt/inch
        val height = 504 // 7 inches * 72 pt/inch
        val pageInfo = PdfDocument.PageInfo.Builder(width, height, 1).create()
        val page = pdfDoc.startPage(pageInfo)
        val canvas = page.canvas

        canvas.drawColor(Color.WHITE)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val margin = 18f

        // 1. Header Banner
        paint.color = 0xFF0F2042.toInt() // Deep Navy
        canvas.drawRect(0f, 0f, width.toFloat(), 60f, paint)

        // Title
        paint.color = Color.WHITE
        paint.textSize = 14f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("ISH INV & RECEIPT", width / 2f, 26f, paint)

        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("RESIT RASMI PEMBAYARAN", width / 2f, 42f, paint)

        // Cyan accent line
        paint.color = 0xFF00D2FF.toInt()
        canvas.drawRect(0f, 60f, width.toFloat(), 62f, paint)

        paint.textAlign = Paint.Align.LEFT

        // 2. Receipt Details
        var currentY = 82f
        paint.color = 0xFF0F2042.toInt()
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("No. Resit: ${receipt.receiptNumber}", margin, currentY, paint)

        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Tarikh: ${receipt.paymentDate}", width - margin, currentY, paint)
        paint.textAlign = Paint.Align.LEFT

        currentY += 16f
        paint.color = Color.DKGRAY
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Rujukan Invois: ${receipt.invoiceReference}", margin, currentY, paint)

        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Kaedah: ${receipt.paymentMethod}", width - margin, currentY, paint)
        paint.textAlign = Paint.Align.LEFT

        currentY += 15f
        paint.color = 0xFF0F2042.toInt()
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Diterima Daripada:", margin, currentY, paint)
        paint.color = Color.DKGRAY
        paint.textSize = 9f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText(receipt.clientName.ifBlank { "Pelanggan" }, margin + 95f, currentY, paint)

        // Dashed Divider
        currentY += 12f
        paint.color = 0xFFCBD5E1.toInt()
        paint.strokeWidth = 1f
        canvas.drawLine(margin, currentY, width - margin, currentY, paint)

        // 3. Items list
        currentY += 16f
        paint.color = 0xFF0F2042.toInt()
        paint.textSize = 8.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Keterangan Item", margin, currentY, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Jumlah (RM)", width - margin, currentY, paint)
        paint.textAlign = Paint.Align.LEFT

        currentY += 6f
        paint.color = 0xFFE2E8F0.toInt()
        canvas.drawLine(margin, currentY, width - margin, currentY, paint)

        currentY += 14f
        paint.color = Color.DKGRAY
        paint.textSize = 8f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

        for (item in items.take(7)) {
            val desc = if (item.description.length > 28) item.description.take(26) + ".." else item.description
            canvas.drawText("${item.quantity.toInt()}x $desc", margin, currentY, paint)
            paint.textAlign = Paint.Align.RIGHT
            canvas.drawText(formatMoney(item.total), width - margin, currentY, paint)
            paint.textAlign = Paint.Align.LEFT
            currentY += 14f
        }

        // Total Section
        currentY += 6f
        paint.color = 0xFFCBD5E1.toInt()
        canvas.drawLine(margin, currentY, width - margin, currentY, paint)

        currentY += 16f
        paint.color = 0xFF0F2042.toInt()
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("JUMLAH DITERIMA:", margin, currentY, paint)
        paint.textAlign = Paint.Align.RIGHT
        paint.textSize = 12f
        paint.color = 0xFF0077B6.toInt()
        canvas.drawText(formatMoney(receipt.totalAmount), width - margin, currentY, paint)
        paint.textAlign = Paint.Align.LEFT

        // Stamp and Verified QR
        currentY += 28f
        // Blue Paid Stamp on Receipt
        drawBluePaidStamp(canvas, width / 2f, currentY + 35f, receipt.paymentDate, isCompact = true)

        currentY += 95f
        // Notes
        paint.color = 0xFF64748B.toInt()
        paint.textSize = 7.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(receipt.notes, width / 2f, currentY, paint)

        currentY += 14f
        paint.textSize = 7f
        canvas.drawText("Pengeluar: ${receipt.issuerName} • 100% Sah & Disahkan", width / 2f, currentY, paint)
        paint.textAlign = Paint.Align.LEFT

        pdfDoc.finishPage(page)

        val outputDir = File(context.cacheDir, "receipts").apply { mkdirs() }
        val outputFile = File(outputDir, "${receipt.receiptNumber}.pdf")
        FileOutputStream(outputFile).use { out ->
            pdfDoc.writeTo(out)
        }
        pdfDoc.close()

        return outputFile
    }

    /**
     * Draws an authentic rubber-stamp style Blue "PAID" stamp on the canvas.
     */
    private fun drawBluePaidStamp(
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        date: String,
        isCompact: Boolean = false
    ) {
        val saveCount = canvas.save()
        // Rotate stamp slightly for authentic rubber stamp feel (-14 degrees)
        canvas.rotate(-14f, centerX, centerY)

        val stampBlue = 0xFF0284C7.toInt() // Classic Vivid Blue Stamp Color
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stampBlue
            style = Paint.Style.STROKE
        }

        val boxWidth = if (isCompact) 110f else 150f
        val boxHeight = if (isCompact) 48f else 64f

        val outerRect = RectF(centerX - boxWidth / 2f, centerY - boxHeight / 2f, centerX + boxWidth / 2f, centerY + boxHeight / 2f)
        val innerRect = RectF(outerRect.left + 3f, outerRect.top + 3f, outerRect.right - 3f, outerRect.bottom - 3f)

        // Outer border
        paint.strokeWidth = 3f
        canvas.drawRoundRect(outerRect, 8f, 8f, paint)

        // Inner border
        paint.strokeWidth = 1f
        canvas.drawRoundRect(innerRect, 6f, 6f, paint)

        // Text "PAID"
        paint.style = Paint.Style.FILL
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = if (isCompact) 18f else 26f
        canvas.drawText("PAID", centerX, centerY + (if (isCompact) 1f else 3f), paint)

        // Date under PAID
        if (date.isNotBlank()) {
            paint.textSize = if (isCompact) 7.5f else 9f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("TARIKH: $date", centerX, centerY + (if (isCompact) 14f else 20f), paint)
        }

        canvas.restoreToCount(saveCount)
    }

    private fun getTemplateColors(templateId: Int): Triple<Int, Int, Int> {
        return when (templateId) {
            1 -> Triple(0xFF0F2042.toInt(), 0xFF00D2FF.toInt(), 0xFF0F2042.toInt()) // Classic Corporate
            2 -> Triple(0xFF1E293B.toInt(), 0xFF64748B.toInt(), Color.WHITE) // Modern Minimal
            3 -> Triple(0xFF111827.toInt(), 0xFFF59E0B.toInt(), 0xFF111827.toInt()) // Bold Executive
            4 -> Triple(0xFF0D9488.toInt(), 0xFF14B8A6.toInt(), 0xFF0F766E.toInt()) // Clean Grid
            5 -> Triple(0xFF4338CA.toInt(), 0xFFA5B4FC.toInt(), 0xFF3730A3.toInt()) // Soft Pastel
            6 -> Triple(0xFF18181B.toInt(), 0xFF38BDF8.toInt(), 0xFF18181B.toInt()) // Dark Header
            7 -> Triple(0xFF0284C7.toInt(), 0xFF38BDF8.toInt(), 0xFF0369A1.toInt()) // Side Accent
            8 -> Triple(0xFF334155.toInt(), 0xFF94A3B8.toInt(), 0xFF1E293B.toInt()) // Invoice Ledger
            9 -> Triple(0xFF7C3AED.toInt(), 0xFFC084FC.toInt(), 0xFF6D28D9.toInt()) // Studio Creative
            10 -> Triple(0xFF0F172A.toInt(), 0xFF10B981.toInt(), 0xFF0F172A.toInt()) // Compact Pro
            else -> Triple(0xFF0F2042.toInt(), 0xFF00D2FF.toInt(), 0xFF0F2042.toInt())
        }
    }
}
