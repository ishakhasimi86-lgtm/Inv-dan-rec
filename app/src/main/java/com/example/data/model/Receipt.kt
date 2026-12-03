package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "receipts")
data class ReceiptEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val receiptNumber: String = "",
    val invoiceReference: String = "",
    val clientName: String = "",
    val clientEmail: String = "",
    val clientPhone: String = "",
    val paymentDate: String = "",
    val paymentMethod: String = "Bank Transfer", // "Bank Transfer", "Online Banking", "Tunai / Cash", "DuitNow QR", "Kad Kredit/Debit"
    val itemsJson: String = "",
    val totalAmount: Double = 0.0,
    val notes: String = "Bayaran telah diterima dengan penuh penghargaan. Resit ini adalah perakuan sah.",
    val issuerName: String = "ISH INV & RECEIPT",
    val createdAt: Long = System.currentTimeMillis()
)
