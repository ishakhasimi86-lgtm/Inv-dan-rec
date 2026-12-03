package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItem
import com.example.data.model.PasswordItem
import com.example.data.model.ReceiptEntity
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AppRepository(private val database: AppDatabase) {

    private val invoiceDao = database.invoiceDao()
    private val receiptDao = database.receiptDao()
    private val passwordDao = database.passwordDao()

    val allInvoices: Flow<List<InvoiceEntity>> = invoiceDao.getAllInvoices()
    val allReceipts: Flow<List<ReceiptEntity>> = receiptDao.getAllReceipts()
    val allPasswords: Flow<List<PasswordItem>> = passwordDao.getAllPasswords()

    suspend fun getInvoiceById(id: String): InvoiceEntity? = invoiceDao.getInvoiceById(id)
    suspend fun getReceiptById(id: String): ReceiptEntity? = receiptDao.getReceiptById(id)

    suspend fun saveInvoice(invoice: InvoiceEntity) {
        invoiceDao.insertInvoice(invoice)
    }

    suspend fun deleteInvoice(invoice: InvoiceEntity) {
        invoiceDao.deleteInvoice(invoice)
    }

    suspend fun saveReceipt(receipt: ReceiptEntity) {
        receiptDao.insertReceipt(receipt)
    }

    suspend fun deleteReceipt(receipt: ReceiptEntity) {
        receiptDao.deleteReceipt(receipt)
    }

    suspend fun savePassword(passwordItem: PasswordItem) {
        passwordDao.insertPassword(passwordItem)
    }

    suspend fun clearPasswords() {
        passwordDao.clearAll()
    }

    /**
     * Toggles the payment status of an invoice.
     * When marked as Paid:
     * 1. Updates `isPaid = true` and records `paidDate`.
     * 2. Automatically generates a linked ReceiptEntity without manual re-typing.
     * When reverted to Unpaid:
     * 1. Updates `isPaid = false`.
     */
    suspend fun setInvoicePaymentStatus(invoice: InvoiceEntity, isPaid: Boolean, paymentMethod: String = "Online Banking"): ReceiptEntity? {
        val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        var generatedReceipt: ReceiptEntity? = null

        if (isPaid) {
            val receiptId = invoice.linkedReceiptId ?: "rec-${UUID.randomUUID().toString().take(8)}"
            val receiptNum = "REC-" + invoice.invoiceNumber.replace("INV-", "")

            val newReceipt = ReceiptEntity(
                id = receiptId,
                receiptNumber = receiptNum,
                invoiceReference = invoice.invoiceNumber,
                clientName = invoice.clientName,
                clientEmail = invoice.clientEmail,
                clientPhone = invoice.clientPhone,
                paymentDate = currentDate,
                paymentMethod = paymentMethod,
                itemsJson = invoice.itemsJson,
                totalAmount = invoice.totalAmount,
                notes = "Bayaran penuh bagi invois ${invoice.invoiceNumber} telah diterima. Terima kasih atas sokongan anda.",
                issuerName = "ISH INV & RECEIPT",
                createdAt = System.currentTimeMillis()
            )

            receiptDao.insertReceipt(newReceipt)
            generatedReceipt = newReceipt

            val updatedInvoice = invoice.copy(
                isPaid = true,
                paidDate = currentDate,
                linkedReceiptId = receiptId,
                updatedAt = System.currentTimeMillis()
            )
            invoiceDao.insertInvoice(updatedInvoice)
        } else {
            val updatedInvoice = invoice.copy(
                isPaid = false,
                paidDate = null,
                updatedAt = System.currentTimeMillis()
            )
            invoiceDao.insertInvoice(updatedInvoice)
        }

        return generatedReceipt
    }
}
