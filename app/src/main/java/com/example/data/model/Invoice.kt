package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

data class InvoiceItem(
    val id: String = UUID.randomUUID().toString(),
    val description: String = "",
    val quantity: Double = 1.0,
    val unitPrice: Double = 0.0
) {
    val total: Double get() = quantity * unitPrice
}

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val invoiceNumber: String = "",
    val clientName: String = "",
    val clientEmail: String = "",
    val clientPhone: String = "",
    val clientAddress: String = "",
    val issueDate: String = "",
    val dueDate: String = "",
    val templateId: Int = 1, // 1 to 10
    val itemsJson: String = "", // JSON string of List<InvoiceItem>
    val notes: String = "Terima kasih atas urus niaga anda.",
    val paymentInstructions: String = "Bank: Maybank\nNo Akaun: 5140 1234 5678\nNama: ISH Enterprise",
    val qrData: String = "https://pay.ishinv.com/verify?inv=",
    val taxPercent: Double = 0.0,
    val discountAmount: Double = 0.0,
    val subtotal: Double = 0.0,
    val totalAmount: Double = 0.0,
    val isPaid: Boolean = false,
    val paidDate: String? = null,
    val linkedReceiptId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class InvoiceTemplateType(val id: Int, val title: String, val subtitle: String) {
    CLASSIC_CORPORATE(1, "Classic Corporate", "Stail formal korporat dengan garisan kemas"),
    MODERN_MINIMAL(2, "Modern Minimal", "Reka bentuk minimalis ultra-kemas & moden"),
    BOLD_EXECUTIVE(3, "Bold Executive", "Pengepala gelap berimpak tinggi & kontras"),
    CLEAN_GRID(4, "Clean Grid", "Struktur berkotak teratur dengan sempadan halus"),
    SOFT_PASTEL(5, "Soft Pastel", "Warna lembut elegan untuk perniagaan perkhidmatan"),
    DARK_HEADER(6, "Dark Header", "Pengepala arang mewah dengan teks kontras tinggi"),
    SIDE_ACCENT(7, "Side Accent", "Jalur aksen berjenama di sebelah kiri dokumen"),
    INVOICE_LEDGER(8, "Invoice Ledger", "Gaya perakaunan klasik dengan garisan lejar"),
    STUDIO_CREATIVE(9, "Studio Creative", "Sentuhan kreatif moden bergradien lembut"),
    COMPACT_PRO(10, "Compact Pro", "Susun atur padat & efisien untuk maklumat banyak");

    companion object {
        fun fromId(id: Int): InvoiceTemplateType {
            return entries.find { it.id == id } ?: CLASSIC_CORPORATE
        }
    }
}
