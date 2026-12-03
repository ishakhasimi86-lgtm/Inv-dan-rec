package com.example.ui.receipt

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.InvoiceItem
import com.example.data.model.ReceiptEntity
import com.example.ui.components.BluePaidStamp
import com.example.util.QrCodeGenerator
import java.util.Locale

/**
 * 4 x 7 Inches Document Preview (Aspect Ratio 4:7 = 0.571).
 * Specifically styled for official payment slips and vouchers.
 */
@Composable
fun Receipt4x7DocumentView(
    receipt: ReceiptEntity,
    items: List<InvoiceItem>,
    modifier: Modifier = Modifier
) {
    val navy = Color(0xFF0F2042)
    val cyan = Color(0xFF00D2FF)

    val qrBitmap = remember(receipt.receiptNumber) {
        try {
            QrCodeGenerator.generateQrBitmap(
                "VERIFIED RECEIPT:${receipt.receiptNumber}|INV:${receipt.invoiceReference}|AMOUNT:RM${receipt.totalAmount}",
                size = 180,
                darkColor = 0xFF0F2042.toInt()
            )
        } catch (e: Exception) {
            null
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(8.dp)),
        color = Color.White,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
        ) {
            // Receipt Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(navy)
                    .padding(vertical = 12.dp, horizontal = 14.dp)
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
                                .size(32.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "ISH INV & RECEIPT",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "RESIT RASMI PEMBAYARAN",
                                color = cyan,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                    Surface(
                        color = Color(0x3300D2FF),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "4\" x 7\"",
                            color = cyan,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Document Meta Section
            Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "No. Resit: ${receipt.receiptNumber}",
                        fontWeight = FontWeight.Bold,
                        color = navy,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Tarikh: ${receipt.paymentDate}",
                        fontWeight = FontWeight.Medium,
                        color = Color.DarkGray,
                        fontSize = 10.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Rujukan Invois: ${receipt.invoiceReference}",
                        color = Color.Gray,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "Kaedah: ${receipt.paymentMethod}",
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0284C7),
                        fontSize = 10.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "DITERIMA DARIPADA:",
                            color = navy,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = receipt.clientName.ifBlank { "Pelanggan" },
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color.Black
                        )
                        if (receipt.clientPhone.isNotBlank()) {
                            Text("Tel: ${receipt.clientPhone}", fontSize = 9.5.sp, color = Color.DarkGray)
                        }
                        if (receipt.clientEmail.isNotBlank()) {
                            Text("Email: ${receipt.clientEmail}", fontSize = 9.5.sp, color = Color.DarkGray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 1.dp)

                // Item breakdown list
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Keterangan", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = navy)
                    Text("Jumlah (RM)", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = navy)
                }
                Spacer(modifier = Modifier.height(4.dp))

                items.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${item.quantity.toInt()}x ${item.description}",
                            fontSize = 10.sp,
                            color = Color.DarkGray,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = String.format(Locale.US, "%,.2f", item.total),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Black
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 1.dp)
                Spacer(modifier = Modifier.height(8.dp))

                // Grand Paid Total
                Surface(
                    color = Color(0xFFF0FDF4),
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "JUMLAH DITERIMA:",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF166534),
                            fontSize = 11.sp
                        )
                        Text(
                            text = "RM ${String.format(Locale.US, "%,.2f", receipt.totalAmount)}",
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF166534),
                            fontSize = 16.sp
                        )
                    }
                }

                // Middle Stamp & Verification QR
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Blue Paid Stamp
                    BluePaidStamp(
                        date = receipt.paymentDate,
                        isLarge = false
                    )

                    // Small Verification QR
                    if (qrBitmap != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "QR Pengesahan Resit",
                                modifier = Modifier.size(62.dp),
                                contentScale = ContentScale.Fit
                            )
                            Text(
                                text = "Pengesahan Sah",
                                fontSize = 7.5.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = receipt.notes,
                    fontSize = 8.5.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Dikeluarkan oleh: ${receipt.issuerName}",
                    fontSize = 8.sp,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
