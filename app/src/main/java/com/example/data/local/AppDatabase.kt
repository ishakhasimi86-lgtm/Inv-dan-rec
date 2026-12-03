package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItem
import com.example.data.model.PasswordItem
import com.example.data.model.ReceiptEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@Database(
    entities = [InvoiceEntity::class, ReceiptEntity::class, PasswordItem::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun invoiceDao(): InvoiceDao
    abstract fun receiptDao(): ReceiptDao
    abstract fun passwordDao(): PasswordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ish_inv_receipt.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                populateInitialData(getDatabase(context))
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun populateInitialData(db: AppDatabase) {
            val sampleItems1 = listOf(
                InvoiceItem(description = "Pembangunan Sistem Web & Aplikasi", quantity = 1.0, unitPrice = 3500.0),
                InvoiceItem(description = "Penyelenggaraan & Sokongan Teknikal (1 Bulan)", quantity = 1.0, unitPrice = 500.0)
            )
            val json1 = itemsToJson(sampleItems1)

            val invoice1 = InvoiceEntity(
                id = "inv-sample-001",
                invoiceNumber = "INV-2026-001",
                clientName = "Megah Holding Sdn Bhd",
                clientEmail = "finance@megah.com.my",
                clientPhone = "+6012-3456789",
                clientAddress = "Tingkat 12, Menara Megah, Jalan Sultan Ismail, 50250 Kuala Lumpur",
                issueDate = "01/12/2026",
                dueDate = "15/12/2026",
                templateId = 1, // Classic Corporate
                itemsJson = json1,
                notes = "Terima kasih atas kepercayaan anda kepada ISH INV & RECEIPT. Sila jelaskan bayaran sebelum tarikh akhir.",
                paymentInstructions = "Maybank Islamic: 5642 9871 2345\nNama Akaun: ISH ENTERPRISE\nEmail Slip: billing@ishinv.com",
                qrData = "https://pay.ishinv.com/verify?inv=INV-2026-001&amount=4000.00",
                taxPercent = 0.0,
                discountAmount = 0.0,
                subtotal = 4000.0,
                totalAmount = 4000.0,
                isPaid = true,
                paidDate = "02/12/2026",
                linkedReceiptId = "rec-sample-001"
            )

            val receipt1 = ReceiptEntity(
                id = "rec-sample-001",
                receiptNumber = "REC-2026-001",
                invoiceReference = "INV-2026-001",
                clientName = "Megah Holding Sdn Bhd",
                clientEmail = "finance@megah.com.my",
                clientPhone = "+6012-3456789",
                paymentDate = "02/12/2026",
                paymentMethod = "Online Banking (FPX)",
                itemsJson = json1,
                totalAmount = 4000.0,
                notes = "Bayaran penuh telah disahkan melalui DuitNow/FPX. Resit digital ini sah tanpa tandatangan manual.",
                issuerName = "ISH INV & RECEIPT"
            )

            val sampleItems2 = listOf(
                InvoiceItem(description = "Konsultasi Strategi Digital & UI/UX Audit", quantity = 2.0, unitPrice = 850.0),
                InvoiceItem(description = "Pemasangan Sijil Keselamatan SSL", quantity = 1.0, unitPrice = 300.0)
            )
            val json2 = itemsToJson(sampleItems2)

            val invoice2 = InvoiceEntity(
                id = "inv-sample-002",
                invoiceNumber = "INV-2026-002",
                clientName = "Pusat Latihan Cemerlang",
                clientEmail = "info@cemerlang.edu.my",
                clientPhone = "+6019-8765432",
                clientAddress = "No 25, Jalan Universiti, Seksyen 11, 46200 Petaling Jaya, Selangor",
                issueDate = "03/12/2026",
                dueDate = "17/12/2026",
                templateId = 2, // Modern Minimal
                itemsJson = json2,
                notes = "Sila imbas Kod QR untuk pengesahan invois dan arahan bayaran pantas.",
                paymentInstructions = "CIMB Bank: 8009 1122 3344\nNama Akaun: ISH ENTERPRISE",
                qrData = "https://pay.ishinv.com/verify?inv=INV-2026-002&amount=2000.00",
                taxPercent = 0.0,
                discountAmount = 0.0,
                subtotal = 2000.0,
                totalAmount = 2000.0,
                isPaid = false,
                paidDate = null,
                linkedReceiptId = null
            )

            db.invoiceDao().insertInvoice(invoice1)
            db.receiptDao().insertReceipt(receipt1)
            db.invoiceDao().insertInvoice(invoice2)
        }

        fun itemsToJson(items: List<InvoiceItem>): String {
            val array = JSONArray()
            items.forEach { item ->
                val obj = JSONObject()
                obj.put("id", item.id)
                obj.put("description", item.description)
                obj.put("quantity", item.quantity)
                obj.put("unitPrice", item.unitPrice)
                array.put(obj)
            }
            return array.toString()
        }

        fun jsonToItems(json: String?): List<InvoiceItem> {
            if (json.isNullOrBlank()) return emptyList()
            val list = mutableListOf<InvoiceItem>()
            try {
                val array = JSONArray(json)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        InvoiceItem(
                            id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                            description = obj.optString("description", ""),
                            quantity = obj.optDouble("quantity", 1.0),
                            unitPrice = obj.optDouble("unitPrice", 0.0)
                        )
                    )
                }
            } catch (e: Exception) {
                // Return fallback empty list
            }
            return list
        }
    }
}
