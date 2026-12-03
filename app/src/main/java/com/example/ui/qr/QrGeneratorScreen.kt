package com.example.ui.qr

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContactPage
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.util.QrCodeGenerator
import java.io.File
import java.io.FileOutputStream

@Composable
fun QrGeneratorScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    var selectedType by remember { mutableStateOf("Teks") } // "Teks", "URL", "Bayaran / DuitNow", "Kenalan", "WiFi"

    // Inputs
    var textInput by remember { mutableStateOf("Terima kasih atas sokongan anda kepada ISH INV & RECEIPT.") }
    var urlInput by remember { mutableStateOf("https://ishinv.com/pay") }
    var bankName by remember { mutableStateOf("Maybank") }
    var accountNumber by remember { mutableStateOf("5140 1234 5678") }
    var accountHolder by remember { mutableStateOf("ISH Enterprise") }
    var contactName by remember { mutableStateOf("Pengurus ISH") }
    var contactPhone by remember { mutableStateOf("+6012-3456789") }
    var wifiSsid by remember { mutableStateOf("ISH_Office_Guest") }
    var wifiPassword by remember { mutableStateOf("Ish@Secure2026") }

    val colorOptions = listOf(
        0xFF0F2042.toInt() to "Navy",
        0xFF0284C7.toInt() to "Biru",
        0xFF0F766E.toInt() to "Teal",
        0xFF7C3AED.toInt() to "Ungu",
        0xFF000000.toInt() to "Hitam"
    )
    var selectedColor by remember { mutableIntStateOf(colorOptions[0].first) }

    // Final encoded payload
    val qrPayload = remember(
        selectedType, textInput, urlInput, bankName, accountNumber, accountHolder,
        contactName, contactPhone, wifiSsid, wifiPassword
    ) {
        when (selectedType) {
            "URL" -> urlInput.ifBlank { "https://ishinv.com" }
            "Bayaran / DuitNow" -> "DUITNOW|BANK:$bankName|ACC:$accountNumber|NAME:$accountHolder"
            "Kenalan" -> "MECARD:N:$contactName;TEL:$contactPhone;;"
            "WiFi" -> "WIFI:T:WPA;S:$wifiSsid;P:$wifiPassword;;"
            else -> textInput.ifBlank { "ISH INV & RECEIPT" }
        }
    }

    val qrBitmap = remember(qrPayload, selectedColor) {
        try {
            QrCodeGenerator.generateQrBitmap(
                text = qrPayload,
                size = 360,
                darkColor = selectedColor
            )
        } catch (e: Exception) {
            null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F2))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Offline Indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Penjana Kod QR Luar Talian",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = Color(0xFF141414)
            )
            Surface(
                color = Color(0xFFFFF1EA),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF5A1F).copy(alpha = 0.3f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudOff,
                        contentDescription = null,
                        tint = Color(0xFFFF5A1F),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "100% Offline",
                        fontSize = 10.sp,
                        color = Color(0xFFFF5A1F),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Big QR Code Live Preview Card
        Card(
            modifier = Modifier
                .size(260.dp)
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Kod QR Dijana",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Text("Menjana Kod QR...", color = Color.Gray, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Color Palette Selector
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Pilihan Warna:", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
            colorOptions.forEach { (colorInt, label) ->
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(colorInt))
                        .border(
                            width = if (selectedColor == colorInt) 2.5.dp else 0.dp,
                            color = if (selectedColor == colorInt) Color(0xFF00D2FF) else Color.Transparent,
                            shape = CircleShape
                        )
                        .clickable { selectedColor = colorInt }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Buttons: Simpan PNG & Kongsi
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    if (qrBitmap != null) {
                        saveQrBitmapToDevice(context, qrBitmap)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("save_qr_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F2042)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Simpan PNG", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            OutlinedButton(
                onClick = {
                    if (qrBitmap != null) {
                        shareQrImage(context, qrBitmap)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("share_qr_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Kongsi QR", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // QR Category Selection
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Jenis Kandungan Kod QR:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFF0F2042)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Teks", "URL", "Bayaran", "Kenalan", "WiFi").forEach { type ->
                        val isSel = (type == "Bayaran" && selectedType == "Bayaran / DuitNow") || (type == selectedType)
                        FilterChip(
                            selected = isSel,
                            onClick = {
                                selectedType = if (type == "Bayaran") "Bayaran / DuitNow" else type
                            },
                            label = { Text(type, fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Input fields per type
                when (selectedType) {
                    "URL" -> {
                        OutlinedTextField(
                            value = urlInput,
                            onValueChange = { urlInput = it },
                            label = { Text("Pautan URL Laman Web") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Link, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    "Bayaran / DuitNow" -> {
                        OutlinedTextField(
                            value = bankName,
                            onValueChange = { bankName = it },
                            label = { Text("Nama Bank (e.g. Maybank, CIMB)") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = accountNumber,
                            onValueChange = { accountNumber = it },
                            label = { Text("Nombor Akaun / ID DuitNow") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = accountHolder,
                            onValueChange = { accountHolder = it },
                            label = { Text("Nama Pemegang Akaun") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    "Kenalan" -> {
                        OutlinedTextField(
                            value = contactName,
                            onValueChange = { contactName = it },
                            label = { Text("Nama Kenalan") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.ContactPage, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = contactPhone,
                            onValueChange = { contactPhone = it },
                            label = { Text("Nombor Telefon") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    "WiFi" -> {
                        OutlinedTextField(
                            value = wifiSsid,
                            onValueChange = { wifiSsid = it },
                            label = { Text("Nama Rangkaian WiFi (SSID)") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Wifi, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = wifiPassword,
                            onValueChange = { wifiPassword = it },
                            label = { Text("Kata Laluan WiFi") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    else -> {
                        OutlinedTextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            label = { Text("Kandungan Teks / Nota") },
                            maxLines = 4,
                            leadingIcon = { Icon(Icons.Default.TextFields, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

private fun saveQrBitmapToDevice(context: Context, bitmap: Bitmap) {
    try {
        val dir = File(context.cacheDir, "qr_exports").apply { mkdirs() }
        val file = File(dir, "QR_ISH_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        Toast.makeText(context, "Kod QR disimpan: ${file.name}", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Ralat menyimpan fail PNG", Toast.LENGTH_SHORT).show()
    }
}

private fun shareQrImage(context: Context, bitmap: Bitmap) {
    try {
        val dir = File(context.cacheDir, "qr_exports").apply { mkdirs() }
        val file = File(dir, "QR_ISH_Share.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "Kod QR rasmi dijana melalui ISH INV & RECEIPT.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Kongsi Kod QR"))
    } catch (e: Exception) {
        Toast.makeText(context, "Ralat berkongsi imej", Toast.LENGTH_SHORT).show()
    }
}
