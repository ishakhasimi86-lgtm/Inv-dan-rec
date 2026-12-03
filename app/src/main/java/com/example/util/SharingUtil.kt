package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItem
import com.example.data.model.ReceiptEntity
import java.io.File
import java.net.URLEncoder

object SharingUtil {

    /**
     * Sends formatted Invoice to WhatsApp with optional PDF attachment.
     */
    fun shareInvoiceViaWhatsApp(
        context: Context,
        invoice: InvoiceEntity,
        items: List<InvoiceItem>
    ) {
        val pdfFile = try {
            PdfExporter.exportInvoiceToA4Pdf(context, invoice, items)
        } catch (e: Exception) {
            null
        }

        val message = buildInvoiceMessage(invoice, items)
        val cleanPhone = invoice.clientPhone.replace("[^0-9+]".toRegex(), "")

        try {
            if (pdfFile != null && pdfFile.exists()) {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    pdfFile
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, message)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    // Target WhatsApp if installed
                    setPackage("com.whatsapp")
                }
                context.startActivity(intent)
            } else {
                openWhatsAppUrl(context, cleanPhone, message)
            }
        } catch (e: Exception) {
            // WhatsApp package direct not found, fallback to chooser or direct URL
            try {
                if (cleanPhone.isNotBlank()) {
                    openWhatsAppUrl(context, cleanPhone, message)
                } else if (pdfFile != null) {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        pdfFile
                    )
                    val chooserIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_TEXT, message)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(chooserIntent, "Hantar Invois"))
                }
            } catch (err: Exception) {
                Toast.makeText(context, "Sila pasang WhatsApp untuk penghantaran terus.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Sends formatted Invoice to Email with PDF attachment.
     */
    fun shareInvoiceViaEmail(
        context: Context,
        invoice: InvoiceEntity,
        items: List<InvoiceItem>
    ) {
        val pdfFile = try {
            PdfExporter.exportInvoiceToA4Pdf(context, invoice, items)
        } catch (e: Exception) {
            null
        }

        val subject = "Invois ${invoice.invoiceNumber} - ISH INV & RECEIPT"
        val body = buildInvoiceMessage(invoice, items)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            if (invoice.clientEmail.isNotBlank()) {
                putExtra(Intent.EXTRA_EMAIL, arrayOf(invoice.clientEmail))
            }
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            if (pdfFile != null && pdfFile.exists()) {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    pdfFile
                )
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

        try {
            context.startActivity(Intent.createChooser(intent, "Hantar Invois melalui Email"))
        } catch (e: Exception) {
            Toast.makeText(context, "Aplikasi e-mel tidak ditemui.", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Sends formatted Receipt to WhatsApp with 4x7 PDF attachment.
     */
    fun shareReceiptViaWhatsApp(
        context: Context,
        receipt: ReceiptEntity,
        items: List<InvoiceItem>
    ) {
        val pdfFile = try {
            PdfExporter.exportReceiptTo4x7Pdf(context, receipt, items)
        } catch (e: Exception) {
            null
        }

        val message = buildReceiptMessage(receipt)
        val cleanPhone = receipt.clientPhone.replace("[^0-9+]".toRegex(), "")

        try {
            if (pdfFile != null && pdfFile.exists()) {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    pdfFile
                )
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, message)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    setPackage("com.whatsapp")
                }
                context.startActivity(intent)
            } else {
                openWhatsAppUrl(context, cleanPhone, message)
            }
        } catch (e: Exception) {
            try {
                if (cleanPhone.isNotBlank()) {
                    openWhatsAppUrl(context, cleanPhone, message)
                } else if (pdfFile != null) {
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        pdfFile
                    )
                    val chooserIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_TEXT, message)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(chooserIntent, "Hantar Resit"))
                }
            } catch (err: Exception) {
                Toast.makeText(context, "Sila pasang WhatsApp untuk penghantaran terus.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Sends formatted Receipt to Email with 4x7 PDF attachment.
     */
    fun shareReceiptViaEmail(
        context: Context,
        receipt: ReceiptEntity,
        items: List<InvoiceItem>
    ) {
        val pdfFile = try {
            PdfExporter.exportReceiptTo4x7Pdf(context, receipt, items)
        } catch (e: Exception) {
            null
        }

        val subject = "Resit Pembayaran ${receipt.receiptNumber} - ISH INV & RECEIPT"
        val body = buildReceiptMessage(receipt)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            if (receipt.clientEmail.isNotBlank()) {
                putExtra(Intent.EXTRA_EMAIL, arrayOf(receipt.clientEmail))
            }
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            if (pdfFile != null && pdfFile.exists()) {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    pdfFile
                )
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

        try {
            context.startActivity(Intent.createChooser(intent, "Hantar Resit melalui Email"))
        } catch (e: Exception) {
            Toast.makeText(context, "Aplikasi e-mel tidak ditemui.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openWhatsAppUrl(context: Context, phone: String, message: String) {
        val encodedMsg = URLEncoder.encode(message, "UTF-8")
        val url = if (phone.isNotBlank()) {
            "https://api.whatsapp.com/send?phone=$phone&text=$encodedMsg"
        } else {
            "https://api.whatsapp.com/send?text=$encodedMsg"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    }

    private fun buildInvoiceMessage(invoice: InvoiceEntity, items: List<InvoiceItem>): String {
        return buildString {
            appendLine("📄 *INVOIS RASMI: ${invoice.invoiceNumber}*")
            appendLine("Perniagaan: *ISH INV & RECEIPT*")
            appendLine("Kepada: ${invoice.clientName}")
            appendLine("Tarikh Dikeluarkan: ${invoice.issueDate}")
            appendLine("Tarikh Akhir: ${invoice.dueDate}")
            appendLine("Status: ${if (invoice.isPaid) "✅ *LUNAS (PAID)*" else "⏳ *BELUM BAYAR (UNPAID)*"}")
            appendLine()
            appendLine("📋 *Ringkasan Item:*")
            items.forEachIndexed { i, item ->
                appendLine("${i + 1}. ${item.description} (${item.quantity.toInt()}x) - RM ${String.format("%.2f", item.total)}")
            }
            appendLine()
            appendLine("💰 *JUMLAH KESELURUHAN: RM ${String.format("%.2f", invoice.totalAmount)}*")
            appendLine()
            appendLine("💳 *Arahan Bayaran:*")
            appendLine(invoice.paymentInstructions)
            if (invoice.qrData.isNotBlank()) {
                appendLine("🔗 Pautan Pengesahan/Bayaran: ${invoice.qrData}")
            }
            appendLine()
            appendLine("Terima kasih atas urus niaga anda.")
        }
    }

    private fun buildReceiptMessage(receipt: ReceiptEntity): String {
        return buildString {
            appendLine("🧾 *RESIT PEMBAYARAN RASMI: ${receipt.receiptNumber}*")
            appendLine("Pengeluar: *${receipt.issuerName}*")
            appendLine("Rujukan Invois: ${receipt.invoiceReference}")
            appendLine("Pelanggan: ${receipt.clientName}")
            appendLine("Tarikh Bayaran: ${receipt.paymentDate}")
            appendLine("Kaedah Bayaran: ${receipt.paymentMethod}")
            appendLine("Status: ✅ *LUNAS / FULLY PAID*")
            appendLine()
            appendLine("💰 *JUMLAH DITERIMA: RM ${String.format("%.2f", receipt.totalAmount)}*")
            appendLine()
            appendLine("${receipt.notes}")
            appendLine()
            appendLine("Terima kasih. Resit digital ini sah.")
        }
    }
}
