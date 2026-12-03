package com.example.ui.invoice

import android.widget.Toast
import androidx.activity.compose.BackHandler
import com.example.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppDatabase
import com.example.data.model.InvoiceEntity
import com.example.data.model.InvoiceItem
import com.example.data.model.InvoiceTemplateType
import com.example.ui.invoice.templates.InvoiceA4DocumentView
import com.example.util.PdfExporter
import com.example.util.SharingUtil
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceDetailEditScreen(
    initialInvoice: InvoiceEntity?,
    onSaveInvoice: (InvoiceEntity, Boolean) -> Unit, // invoice, isPaidChanged
    onNavigateBack: () -> Unit,
    onViewReceipt: (String) -> Unit
) {
    val context = LocalContext.current
    BackHandler { onNavigateBack() }

    val isNew = initialInvoice == null
    val defaultNumber = remember { "INV-${SimpleDateFormat("yyyyMMdd-HHmm", Locale.getDefault()).format(Date())}" }
    val todayDate = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()) }

    var invoiceNumber by remember { mutableStateOf(initialInvoice?.invoiceNumber ?: defaultNumber) }
    var clientName by remember { mutableStateOf(initialInvoice?.clientName ?: "") }
    var clientEmail by remember { mutableStateOf(initialInvoice?.clientEmail ?: "") }
    var clientPhone by remember { mutableStateOf(initialInvoice?.clientPhone ?: "") }
    var clientAddress by remember { mutableStateOf(initialInvoice?.clientAddress ?: "") }
    var issueDate by remember { mutableStateOf(initialInvoice?.issueDate ?: todayDate) }
    var dueDate by remember { mutableStateOf(initialInvoice?.dueDate ?: todayDate) }
    var selectedTemplateId by remember { mutableIntStateOf(initialInvoice?.templateId ?: 1) }
    var paymentInstructions by remember {
        mutableStateOf(
            initialInvoice?.paymentInstructions ?: "Maybank Islamic: 5642 9871 2345\nNama: ISH Enterprise"
        )
    }
    var notes by remember {
        mutableStateOf(
            initialInvoice?.notes ?: "Terima kasih atas urus niaga anda. Invois ini dijana melalui ISH INV & RECEIPT."
        )
    }
    var qrData by remember {
        mutableStateOf(
            initialInvoice?.qrData ?: "https://pay.ishinv.com/verify?inv=$invoiceNumber"
        )
    }
    var isPaid by remember { mutableStateOf(initialInvoice?.isPaid ?: false) }
    var taxPercent by remember { mutableDoubleStateOf(initialInvoice?.taxPercent ?: 0.0) }
    var discountAmount by remember { mutableDoubleStateOf(initialInvoice?.discountAmount ?: 0.0) }

    var items by remember {
        mutableStateOf(
            if (initialInvoice != null && initialInvoice.itemsJson.isNotBlank()) {
                AppDatabase.jsonToItems(initialInvoice.itemsJson)
            } else {
                listOf(InvoiceItem(description = "Perkhidmatan / Produk Utama", quantity = 1.0, unitPrice = 100.0))
            }
        )
    }

    // Calculations
    val subtotal = items.sumOf { it.total }
    val taxAmount = subtotal * (taxPercent / 100.0)
    val totalAmount = (subtotal + taxAmount - discountAmount).coerceAtLeast(0.0)

    // Current invoice snapshot
    val currentInvoice = InvoiceEntity(
        id = initialInvoice?.id ?: UUID.randomUUID().toString(),
        invoiceNumber = invoiceNumber,
        clientName = clientName,
        clientEmail = clientEmail,
        clientPhone = clientPhone,
        clientAddress = clientAddress,
        issueDate = issueDate,
        dueDate = dueDate,
        templateId = selectedTemplateId,
        itemsJson = AppDatabase.itemsToJson(items),
        notes = notes,
        paymentInstructions = paymentInstructions,
        qrData = qrData,
        taxPercent = taxPercent,
        discountAmount = discountAmount,
        subtotal = subtotal,
        totalAmount = totalAmount,
        isPaid = isPaid,
        paidDate = if (isPaid) (initialInvoice?.paidDate ?: todayDate) else null,
        linkedReceiptId = initialInvoice?.linkedReceiptId
    )

    var selectedTab by remember { mutableStateOf(0) } // 0: Pratonton A4, 1: Edit Butiran, 2: 10 Template

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isNew) "Cipta Invois A4" else invoiceNumber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (clientName.isBlank()) {
                                Toast.makeText(context, "Sila masukkan nama pelanggan", Toast.LENGTH_SHORT).show()
                                return@IconButton
                            }
                            val isPaidChanged = (initialInvoice?.isPaid != isPaid)
                            onSaveInvoice(currentInvoice, isPaidChanged)
                            Toast.makeText(context, "Invois berjaya disimpan", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.testTag("save_invoice_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Simpan", tint = Color(0xFF00D2FF))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF141414),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color(0xFFFF5A1F)
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F2))
        ) {
            // Tab Selector in mihai.my theme
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = Color(0xFFFF5A1F),
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(Color(0xFFFF5A1F))
                        )
                    }
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            "Pratonton A4",
                            fontWeight = if (selectedTab == 0) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (selectedTab == 0) Color(0xFFFF5A1F) else Color(0xFF6B7280)
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            "Edit Butiran",
                            fontWeight = if (selectedTab == 1) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (selectedTab == 1) Color(0xFFFF5A1F) else Color(0xFF6B7280)
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        Text(
                            "10 Template",
                            fontWeight = if (selectedTab == 2) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (selectedTab == 2) Color(0xFFFF5A1F) else Color(0xFF6B7280)
                        )
                    }
                )
            }

            // Quick Status & Action Strip
            Surface(
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Payment Status Toggle
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isPaid) "Status: LUNAS" else "Status: UNPAID",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isPaid) Color(0xFF0284C7) else Color(0xFFD97706)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = isPaid,
                            onCheckedChange = { checked ->
                                isPaid = checked
                                if (checked) {
                                    Toast.makeText(
                                        context,
                                        "Cop PAID biru diaktifkan! Resit automatik akan dijana.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF0284C7)
                            ),
                            modifier = Modifier.testTag("invoice_paid_toggle")
                        )
                    }

                    // Share Buttons with Official WhatsApp and Gmail Logos
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // WhatsApp Button with authentic logo
                        Button(
                            onClick = {
                                SharingUtil.shareInvoiceViaWhatsApp(context, currentInvoice, items)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                            shape = RoundedCornerShape(10.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.height(38.dp).testTag("whatsapp_share_button")
                        ) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_whatsapp),
                                contentDescription = "Logo WhatsApp",
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        // Gmail Button with authentic logo
                        Button(
                            onClick = {
                                SharingUtil.shareInvoiceViaEmail(context, currentInvoice, items)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE4E4DF)),
                            shape = RoundedCornerShape(10.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.height(38.dp).testTag("email_share_button")
                        ) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_gmail),
                                contentDescription = "Logo Gmail",
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Gmail", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF141414))
                        }
                    }
                }
            }

            // Tab Content
            when (selectedTab) {
                0 -> {
                    // A4 Preview
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pratonton Dokumen A4 (Responsif Skrin)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            val currentTpl = InvoiceTemplateType.fromId(selectedTemplateId)
                            Surface(
                                color = Color(0xFFE0F2FE),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = currentTpl.title,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0284C7),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        InvoiceA4DocumentView(
                            invoice = currentInvoice,
                            items = items
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Print / PDF Button
                        OutlinedButton(
                            onClick = {
                                try {
                                    val file = PdfExporter.exportInvoiceToA4Pdf(context, currentInvoice, items)
                                    Toast.makeText(context, "PDF A4 disimpan di: ${file.name}", Toast.LENGTH_LONG).show()
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Ralat menjana PDF", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = Color(0xFF0F2042))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Jana Fail PDF A4 Sebenar", fontWeight = FontWeight.Bold, color = Color(0xFF0F2042))
                        }

                        if (isPaid && initialInvoice?.linkedReceiptId != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onViewReceipt(initialInvoice.linkedReceiptId) },
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Receipt, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Buka Resit Automatik 4x7\"", fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(30.dp))
                    }
                }
                1 -> {
                    // Edit Form
                    InvoiceEditForm(
                        invoiceNumber = invoiceNumber,
                        onInvoiceNumberChange = { invoiceNumber = it },
                        clientName = clientName,
                        onClientNameChange = { clientName = it },
                        clientEmail = clientEmail,
                        onClientEmailChange = { clientEmail = it },
                        clientPhone = clientPhone,
                        onClientPhoneChange = { clientPhone = it },
                        clientAddress = clientAddress,
                        onClientAddressChange = { clientAddress = it },
                        issueDate = issueDate,
                        onIssueDateChange = { issueDate = it },
                        dueDate = dueDate,
                        onDueDateChange = { dueDate = it },
                        paymentInstructions = paymentInstructions,
                        onPaymentInstructionsChange = { paymentInstructions = it },
                        notes = notes,
                        onNotesChange = { notes = it },
                        qrData = qrData,
                        onQrDataChange = { qrData = it },
                        items = items,
                        onItemsChange = { items = it },
                        taxPercent = taxPercent,
                        onTaxPercentChange = { taxPercent = it },
                        discountAmount = discountAmount,
                        onDiscountAmountChange = { discountAmount = it }
                    )
                }
                2 -> {
                    // Template Picker (10 Templates)
                    InvoiceTemplatePicker(
                        selectedTemplateId = selectedTemplateId,
                        onSelectTemplate = { selectedTemplateId = it }
                    )
                }
            }
        }
    }
}

@Composable
private fun InvoiceEditForm(
    invoiceNumber: String,
    onInvoiceNumberChange: (String) -> Unit,
    clientName: String,
    onClientNameChange: (String) -> Unit,
    clientEmail: String,
    onClientEmailChange: (String) -> Unit,
    clientPhone: String,
    onClientPhoneChange: (String) -> Unit,
    clientAddress: String,
    onClientAddressChange: (String) -> Unit,
    issueDate: String,
    onIssueDateChange: (String) -> Unit,
    dueDate: String,
    onDueDateChange: (String) -> Unit,
    paymentInstructions: String,
    onPaymentInstructionsChange: (String) -> Unit,
    notes: String,
    onNotesChange: (String) -> Unit,
    qrData: String,
    onQrDataChange: (String) -> Unit,
    items: List<InvoiceItem>,
    onItemsChange: (List<InvoiceItem>) -> Unit,
    taxPercent: Double,
    onTaxPercentChange: (Double) -> Unit,
    discountAmount: Double,
    onDiscountAmountChange: (Double) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Invoice Identity
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Maklumat Asas Invois", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F2042))
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = invoiceNumber,
                    onValueChange = onInvoiceNumberChange,
                    label = { Text("Nombor Invois") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = issueDate,
                        onValueChange = onIssueDateChange,
                        label = { Text("Tarikh Keluar") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dueDate,
                        onValueChange = onDueDateChange,
                        label = { Text("Tarikh Akhir") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Client Info
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Butiran Pelanggan", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F2042))
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = clientName,
                    onValueChange = onClientNameChange,
                    label = { Text("Nama Pelanggan / Syarikat *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("client_name_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = clientPhone,
                        onValueChange = onClientPhoneChange,
                        label = { Text("No. Telefon / WhatsApp") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = clientEmail,
                        onValueChange = onClientEmailChange,
                        label = { Text("Alamat E-mel") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = clientAddress,
                    onValueChange = onClientAddressChange,
                    label = { Text("Alamat Pelanggan") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Items Editor
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Item & Perkhidmatan", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F2042))
                    OutlinedButton(
                        onClick = {
                            onItemsChange(items + InvoiceItem(description = "", quantity = 1.0, unitPrice = 0.0))
                        },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah", fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                items.forEachIndexed { index, item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Item #${index + 1}", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Gray)
                            if (items.size > 1) {
                                IconButton(
                                    onClick = {
                                        onItemsChange(items.filterIndexed { i, _ -> i != index })
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Padam", tint = Color.Red, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        OutlinedTextField(
                            value = item.description,
                            onValueChange = { desc ->
                                onItemsChange(items.mapIndexed { i, itm -> if (i == index) itm.copy(description = desc) else itm })
                            },
                            label = { Text("Keterangan") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = if (item.quantity == 0.0) "" else item.quantity.toString(),
                                onValueChange = { qtyStr ->
                                    val qty = qtyStr.toDoubleOrNull() ?: 1.0
                                    onItemsChange(items.mapIndexed { i, itm -> if (i == index) itm.copy(quantity = qty) else itm })
                                },
                                label = { Text("Kuantiti") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = if (item.unitPrice == 0.0) "" else item.unitPrice.toString(),
                                onValueChange = { priceStr ->
                                    val price = priceStr.toDoubleOrNull() ?: 0.0
                                    onItemsChange(items.mapIndexed { i, itm -> if (i == index) itm.copy(unitPrice = price) else itm })
                                },
                                label = { Text("Harga (RM)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Payment & QR Setup
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Arahan Bayaran & Kod QR", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F2042))
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = paymentInstructions,
                    onValueChange = onPaymentInstructionsChange,
                    label = { Text("Arahan Bank / DuitNow") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = qrData,
                    onValueChange = onQrDataChange,
                    label = { Text("Kandungan Kod QR (Pautan Bayaran / Rujukan)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = onNotesChange,
                    label = { Text("Catatan / Syarat Invois") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun InvoiceTemplatePicker(
    selectedTemplateId: Int,
    onSelectTemplate: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Pilih Daripada 10 Template Invois A4",
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Color(0xFF0F2042)
        )
        Text(
            text = "Pilihan template boleh ditukar bila-bila masa dan memberi sentuhan reka bentuk berbeza.",
            fontSize = 11.5.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(14.dp))

        InvoiceTemplateType.entries.forEach { template ->
            val isSelected = template.id == selectedTemplateId
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable { onSelectTemplate(template.id) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) Color(0xFFE0F2FE) else Color.White
                ),
                border = androidx.compose.foundation.BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) Color(0xFF0284C7) else Color(0xFFE2E8F0)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = if (isSelected) Color(0xFF0284C7) else Color(0xFF0F2042).copy(alpha = 0.08f),
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${template.id}",
                                    color = if (isSelected) Color.White else Color(0xFF0F2042),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = template.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (isSelected) Color(0xFF0369A1) else Color(0xFF0F2042)
                            )
                            Text(
                                text = template.subtitle,
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }

                    if (isSelected) {
                        Surface(
                            color = Color(0xFF0284C7),
                            shape = CircleShape,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Dipilih",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}
