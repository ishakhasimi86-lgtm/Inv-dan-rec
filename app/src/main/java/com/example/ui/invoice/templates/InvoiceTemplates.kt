package com.example.ui.invoice.templates

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItem
import com.example.ui.components.BluePaidStamp
import com.example.util.QrCodeGenerator
import java.util.Locale

/**
 * Responsive A4 Document Composable (Ratio 1 : 1.414)
 * Supports 10 distinct professional corporate invoice templates.
 */
@Composable
fun InvoiceA4DocumentView(
    invoice: InvoiceEntity,
    items: List<InvoiceItem>,
    modifier: Modifier = Modifier
) {
    // Generate large QR code bitmap offline
    val qrBitmap = remember(invoice.qrData, invoice.invoiceNumber, invoice.templateId) {
        val qrContent = invoice.qrData.ifBlank { "https://pay.ishinv.com/verify?inv=${invoice.invoiceNumber}" }
        try {
            val color = when (invoice.templateId) {
                1 -> 0xFF0F2042.toInt()
                3 -> 0xFF111827.toInt()
                4 -> 0xFF0F766E.toInt()
                5 -> 0xFF4338CA.toInt()
                7 -> 0xFF0284C7.toInt()
                9 -> 0xFF7C3AED.toInt()
                else -> 0xFF0F2042.toInt()
            }
            QrCodeGenerator.generateQrBitmap(qrContent, size = 280, darkColor = color)
        } catch (e: Exception) {
            null
        }
    }

    // A4 Container Card
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(4.dp)),
        color = Color.White,
        shape = RoundedCornerShape(4.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            when (invoice.templateId) {
                1 -> ClassicCorporateTemplate(invoice, items, qrBitmap)
                2 -> ModernMinimalTemplate(invoice, items, qrBitmap)
                3 -> BoldExecutiveTemplate(invoice, items, qrBitmap)
                4 -> CleanGridTemplate(invoice, items, qrBitmap)
                5 -> SoftPastelTemplate(invoice, items, qrBitmap)
                6 -> DarkHeaderTemplate(invoice, items, qrBitmap)
                7 -> SideAccentTemplate(invoice, items, qrBitmap)
                8 -> InvoiceLedgerTemplate(invoice, items, qrBitmap)
                9 -> StudioCreativeTemplate(invoice, items, qrBitmap)
                10 -> CompactProTemplate(invoice, items, qrBitmap)
                else -> ClassicCorporateTemplate(invoice, items, qrBitmap)
            }

            // Authentic Blue "PAID" Rubber Stamp overlay when marked as paid
            if (invoice.isPaid) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 110.dp)
                ) {
                    BluePaidStamp(
                        date = invoice.paidDate ?: "",
                        isLarge = true
                    )
                }
            }
        }
    }
}

// 1. Classic Corporate Template
@Composable
private fun ClassicCorporateTemplate(
    invoice: InvoiceEntity,
    items: List<InvoiceItem>,
    qrBitmap: Bitmap?
) {
    val navy = Color(0xFF0F2042)
    val cyan = Color(0xFF00D2FF)

    Column(modifier = Modifier.fillMaxWidth()) {
        // Corporate Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(navy)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_fg),
                        contentDescription = "Logo ISH",
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("ISH INV & RECEIPT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Sistem Pengurusan Invois Rasmi", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("INVOIS", color = cyan, fontWeight = FontWeight.Black, fontSize = 20.sp)
                    Text(invoice.invoiceNumber, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(3.dp).background(cyan))

        InvoiceBodyContent(invoice, items, qrBitmap, primaryColor = navy, accentColor = cyan)
    }
}

// 2. Modern Minimal Template
@Composable
private fun ModernMinimalTemplate(
    invoice: InvoiceEntity,
    items: List<InvoiceItem>,
    qrBitmap: Bitmap?
) {
    val slate = Color(0xFF1E293B)
    val grayAccent = Color(0xFF64748B)

    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text("INVOIS", color = slate, fontWeight = FontWeight.Black, fontSize = 26.sp, letterSpacing = 2.sp)
                Text("ISH INV & RECEIPT", color = grayAccent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(invoice.invoiceNumber, color = slate, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("Tarikh: ${invoice.issueDate}", color = grayAccent, fontSize = 11.sp)
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = Color(0xFFE2E8F0))

        InvoiceBodyContent(invoice, items, qrBitmap, primaryColor = slate, accentColor = grayAccent)
    }
}

// 3. Bold Executive Template
@Composable
private fun BoldExecutiveTemplate(
    invoice: InvoiceEntity,
    items: List<InvoiceItem>,
    qrBitmap: Bitmap?
) {
    val dark = Color(0xFF111827)
    val amber = Color(0xFFF59E0B)

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(dark)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("ISH INV & RECEIPT", color = amber, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    Text("EKSEKUTIF INVOIS DOKUMEN", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(invoice.invoiceNumber, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("STATUS: ${if (invoice.isPaid) "LUNAS" else "BELUM SELESAI"}", color = amber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        InvoiceBodyContent(invoice, items, qrBitmap, primaryColor = dark, accentColor = amber)
    }
}

// 4. Clean Grid Template
@Composable
private fun CleanGridTemplate(
    invoice: InvoiceEntity,
    items: List<InvoiceItem>,
    qrBitmap: Bitmap?
) {
    val teal = Color(0xFF0F766E)
    val lightTeal = Color(0xFFCCFBF1)

    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(lightTeal, RoundedCornerShape(8.dp))
                .border(1.dp, teal.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("ISH INV & RECEIPT", color = teal, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Text("Clean Grid Solution", color = teal.copy(alpha = 0.8f), fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(invoice.invoiceNumber, color = teal, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Tarikh Akhir: ${invoice.dueDate}", color = Color.DarkGray, fontSize = 10.sp)
                }
            }
        }
        InvoiceBodyContent(invoice, items, qrBitmap, primaryColor = teal, accentColor = teal)
    }
}

// 5. Soft Pastel Template
@Composable
private fun SoftPastelTemplate(
    invoice: InvoiceEntity,
    items: List<InvoiceItem>,
    qrBitmap: Bitmap?
) {
    val indigo = Color(0xFF4338CA)
    val pastelBg = Color(0xFFEEF2FF)

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(pastelBg)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("ISH INV & RECEIPT", color = indigo, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Invois Perkhidmatan & Produk", color = Color.Gray, fontSize = 10.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("INVOICE", color = indigo, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    Text(invoice.invoiceNumber, color = Color.DarkGray, fontSize = 11.sp)
                }
            }
        }
        InvoiceBodyContent(invoice, items, qrBitmap, primaryColor = indigo, accentColor = Color(0xFF818CF8))
    }
}

// 6. Dark Header Template
@Composable
private fun DarkHeaderTemplate(
    invoice: InvoiceEntity,
    items: List<InvoiceItem>,
    qrBitmap: Bitmap?
) {
    val dark = Color(0xFF18181B)
    val sky = Color(0xFF38BDF8)

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(dark)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("ISH INV & RECEIPT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Dokumen Sah Perniagaan", color = sky, fontSize = 10.sp)
                }
                Text("INVOIS", color = sky, fontWeight = FontWeight.Black, fontSize = 22.sp)
            }
        }
        InvoiceBodyContent(invoice, items, qrBitmap, primaryColor = dark, accentColor = sky)
    }
}

// 7. Side Accent Template
@Composable
private fun SideAccentTemplate(
    invoice: InvoiceEntity,
    items: List<InvoiceItem>,
    qrBitmap: Bitmap?
) {
    val blue = Color(0xFF0284C7)

    Row(modifier = Modifier.fillMaxWidth()) {
        // Vertical side stripe
        Box(
            modifier = Modifier
                .width(10.dp)
                .background(blue)
        )
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("ISH INV & RECEIPT", color = blue, fontWeight = FontWeight.Black, fontSize = 17.sp)
                        Text(invoice.invoiceNumber, color = Color.DarkGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text("INVOIS", color = blue, fontWeight = FontWeight.Black, fontSize = 20.sp)
                }
            }
            HorizontalDivider(thickness = 1.dp, color = Color(0xFFE2E8F0))
            InvoiceBodyContent(invoice, items, qrBitmap, primaryColor = blue, accentColor = blue)
        }
    }
}

// 8. Invoice Ledger Template
@Composable
private fun InvoiceLedgerTemplate(
    invoice: InvoiceEntity,
    items: List<InvoiceItem>,
    qrBitmap: Bitmap?
) {
    val slate = Color(0xFF334155)

    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, slate)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("LEJAR INVOIS RASMI", color = slate, fontWeight = FontWeight.Black, fontSize = 15.sp, letterSpacing = 1.sp)
                    Text("ISH INV & RECEIPT", color = Color.Gray, fontSize = 10.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("NO: ${invoice.invoiceNumber}", color = slate, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("TARIKH: ${invoice.issueDate}", color = Color.DarkGray, fontSize = 10.sp)
                }
            }
        }
        InvoiceBodyContent(invoice, items, qrBitmap, primaryColor = slate, accentColor = slate)
    }
}

// 9. Studio Creative Template
@Composable
private fun StudioCreativeTemplate(
    invoice: InvoiceEntity,
    items: List<InvoiceItem>,
    qrBitmap: Bitmap?
) {
    val purple = Color(0xFF7C3AED)
    val gradient = Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF4F46E5)))

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("ISH INV & RECEIPT", color = Color.White, fontWeight = FontWeight.Black, fontSize = 18.sp)
                    Text("Studio Creative Invoice", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                }
                Text("INVOICE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        }
        InvoiceBodyContent(invoice, items, qrBitmap, primaryColor = purple, accentColor = Color(0xFFA78BFA))
    }
}

// 10. Compact Pro Template
@Composable
private fun CompactProTemplate(
    invoice: InvoiceEntity,
    items: List<InvoiceItem>,
    qrBitmap: Bitmap?
) {
    val navy = Color(0xFF0F172A)
    val emerald = Color(0xFF10B981)

    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(navy, RoundedCornerShape(6.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ISH INV & RECEIPT", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(invoice.invoiceNumber, color = emerald, fontWeight = FontWeight.Black, fontSize = 13.sp)
        }
        InvoiceBodyContent(invoice, items, qrBitmap, primaryColor = navy, accentColor = emerald, isCompact = true)
    }
}

// Common Invoice Body Content used across all 10 templates
@Composable
private fun InvoiceBodyContent(
    invoice: InvoiceEntity,
    items: List<InvoiceItem>,
    qrBitmap: Bitmap?,
    primaryColor: Color,
    accentColor: Color,
    isCompact: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
        // Client & Meta info
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "BIL KEPADA:",
                    color = primaryColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = invoice.clientName.ifBlank { "Pelanggan" },
                    color = Color.Black,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                if (invoice.clientAddress.isNotBlank()) {
                    Text(
                        text = invoice.clientAddress,
                        color = Color.DarkGray,
                        fontSize = 10.sp,
                        maxLines = 2
                    )
                }
                if (invoice.clientPhone.isNotBlank()) {
                    Text("Tel: ${invoice.clientPhone}", color = Color.DarkGray, fontSize = 10.sp)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text("Tarikh Keluar: ${invoice.issueDate}", fontSize = 10.sp, color = Color.DarkGray)
                Text("Tarikh Akhir: ${invoice.dueDate}", fontSize = 10.sp, color = Color.DarkGray)
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = if (invoice.isPaid) Color(0xFFE0F2FE) else Color(0xFFFEF3C7),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (invoice.isPaid) "LUNAS (PAID)" else "BELUM SELESAI",
                        color = if (invoice.isPaid) Color(0xFF0284C7) else Color(0xFFD97706),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Items Table Header
        Surface(
            color = primaryColor,
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("#", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(20.dp))
                Text("Keterangan", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Ktt", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(35.dp), textAlign = TextAlign.Center)
                Text("Harga", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(60.dp), textAlign = TextAlign.End)
                Text("Jumlah", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(65.dp), textAlign = TextAlign.End)
            }
        }

        // Items Rows
        items.forEachIndexed { index, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (index % 2 == 1) Color(0xFFF8FAFC) else Color.White)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${index + 1}", fontSize = 9.5.sp, color = Color.Gray, modifier = Modifier.width(20.dp))
                Text(item.description, fontSize = 10.sp, color = Color.Black, modifier = Modifier.weight(1f), maxLines = 1)
                Text("${item.quantity.toInt()}", fontSize = 9.5.sp, color = Color.DarkGray, modifier = Modifier.width(35.dp), textAlign = TextAlign.Center)
                Text("RM ${String.format(Locale.US, "%.2f", item.unitPrice)}", fontSize = 9.5.sp, color = Color.DarkGray, modifier = Modifier.width(60.dp), textAlign = TextAlign.End)
                Text("RM ${String.format(Locale.US, "%.2f", item.total)}", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.Black, modifier = Modifier.width(65.dp), textAlign = TextAlign.End)
            }
            HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFF1F5F9))
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Total Summary Block
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Row {
                    Text("Jumlah Kecil: ", fontSize = 10.sp, color = Color.Gray)
                    Text("RM ${String.format(Locale.US, "%.2f", invoice.subtotal)}", fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
                if (invoice.taxPercent > 0) {
                    val tax = invoice.subtotal * (invoice.taxPercent / 100.0)
                    Row {
                        Text("Cukai (${invoice.taxPercent}%): ", fontSize = 10.sp, color = Color.Gray)
                        Text("RM ${String.format(Locale.US, "%.2f", tax)}", fontSize = 10.sp)
                    }
                }
                if (invoice.discountAmount > 0) {
                    Row {
                        Text("Diskaun: ", fontSize = 10.sp, color = Color.Gray)
                        Text("-RM ${String.format(Locale.US, "%.2f", invoice.discountAmount)}", fontSize = 10.sp)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = primaryColor,
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("JUMLAH BESAR: ", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("RM ${String.format(Locale.US, "%,.2f", invoice.totalAmount)}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom Section: Payment details & Large Offline QR Code
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("ARAHAN BAYARAN:", color = primaryColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(invoice.paymentInstructions, fontSize = 9.sp, color = Color.DarkGray)

                if (invoice.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("CATATAN:", color = primaryColor, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                    Text(invoice.notes, fontSize = 8.5.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Large Offline QR Code
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.size(105.dp).padding(4.dp)
                ) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Kod QR Bayaran",
                            modifier = Modifier.size(95.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "IMBAS BAYARAN",
                    color = primaryColor,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
