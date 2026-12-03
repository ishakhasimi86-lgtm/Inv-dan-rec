package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.auth.SessionManager
import com.example.data.local.AppDatabase
import com.example.data.model.InvoiceEntity
import com.example.data.model.PasswordItem
import com.example.data.model.ReceiptEntity
import com.example.data.repository.AppRepository
import com.example.ui.auth.LoginScreen
import com.example.ui.components.AppTopHeader
import com.example.ui.invoice.InvoiceDetailEditScreen
import com.example.ui.invoice.InvoiceListScreen
import com.example.ui.password.PasswordGeneratorScreen
import com.example.ui.qr.QrGeneratorScreen
import com.example.ui.receipt.ReceiptDetailScreen
import com.example.ui.receipt.ReceiptListScreen
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionManager = SessionManager.getInstance(applicationContext)
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = AppRepository(database)

        setContent {
            MyApplicationTheme {
                MainAppRoot(
                    sessionManager = sessionManager,
                    repository = repository
                )
            }
        }
    }
}

@Composable
fun MainAppRoot(
    sessionManager: SessionManager,
    repository: AppRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val session by sessionManager.sessionState.collectAsState()
    val invoices by repository.allInvoices.collectAsState(initial = emptyList())
    val receipts by repository.allReceipts.collectAsState(initial = emptyList())
    val passwords by repository.allPasswords.collectAsState(initial = emptyList())

    var currentTab by remember { mutableIntStateOf(0) } // 0: Invois, 1: Resit, 2: Kod QR, 3: Kata Laluan
    var isEditingInvoice by remember { mutableStateOf(false) }
    var selectedInvoiceForEdit by remember { mutableStateOf<InvoiceEntity?>(null) }

    var isViewingReceipt by remember { mutableStateOf(false) }
    var selectedReceiptForView by remember { mutableStateOf<ReceiptEntity?>(null) }

    var showSignOutDialog by remember { mutableStateOf(false) }

    if (!session.isSignedIn) {
        // Enforce Google Sign-In first
        LoginScreen(
            sessionManager = sessionManager,
            onLoginSuccess = {
                // Sesi bermula, terus buka ruang kerja utama
            }
        )
        return
    }

    // Sign Out Confirmation Dialog
    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Log Keluar Google?", fontWeight = FontWeight.Bold) },
            text = { Text("Setelah log keluar, anda perlu mengesahkan akaun Google semula untuk memasuki aplikasi.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        sessionManager.signOut()
                        Toast.makeText(context, "Sesi dilog keluar.", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Log Keluar", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    // Detail / Subscreen Navigation Handling
    if (isEditingInvoice) {
        InvoiceDetailEditScreen(
            initialInvoice = selectedInvoiceForEdit,
            onSaveInvoice = { invoice, isPaidChanged ->
                scope.launch {
                    if (invoice.isPaid && isPaidChanged) {
                        val genReceipt = repository.setInvoicePaymentStatus(invoice, isPaid = true)
                        Toast.makeText(
                            context,
                            "Invois ditanda LUNAS & Resit ${genReceipt?.receiptNumber ?: ""} dijana automatik!",
                            Toast.LENGTH_LONG
                        ).show()
                    } else if (!invoice.isPaid && isPaidChanged) {
                        repository.setInvoicePaymentStatus(invoice, isPaid = false)
                    } else {
                        repository.saveInvoice(invoice)
                    }
                    isEditingInvoice = false
                    selectedInvoiceForEdit = null
                }
            },
            onNavigateBack = {
                isEditingInvoice = false
                selectedInvoiceForEdit = null
            },
            onViewReceipt = { receiptId ->
                val rec = receipts.find { it.id == receiptId || it.receiptNumber == receiptId }
                if (rec != null) {
                    selectedReceiptForView = rec
                    isViewingReceipt = true
                    isEditingInvoice = false
                }
            }
        )
        return
    }

    if (isViewingReceipt && selectedReceiptForView != null) {
        ReceiptDetailScreen(
            receipt = selectedReceiptForView!!,
            onNavigateBack = {
                isViewingReceipt = false
                selectedReceiptForView = null
            }
        )
        return
    }

    // Main Workspace with Bottom Navigation Bar
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        topBar = {
            AppTopHeader(
                userName = session.displayName,
                userEmail = session.email,
                onSignOutClick = { showSignOutDialog = true }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("main_bottom_nav")
            ) {
                val navColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFFFF5A1F),
                    selectedTextColor = Color(0xFFFF5A1F),
                    indicatorColor = Color(0xFFFFF1EA),
                    unselectedIconColor = Color(0xFF6B7280),
                    unselectedTextColor = Color(0xFF6B7280)
                )

                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.Description, contentDescription = "Invois") },
                    label = { Text("Invois", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_tab_invoices")
                )

                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.Receipt, contentDescription = "Resit") },
                    label = { Text("Resit", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_tab_receipts")
                )

                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Default.QrCode, contentDescription = "Kod QR") },
                    label = { Text("Kod QR", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_tab_qr")
                )

                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = { Icon(Icons.Default.Lock, contentDescription = "Kata Laluan") },
                    label = { Text("Kata Laluan", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = navColors,
                    modifier = Modifier.testTag("nav_tab_passwords")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> {
                    InvoiceListScreen(
                        invoices = invoices,
                        onInvoiceClick = { inv ->
                            selectedInvoiceForEdit = inv
                            isEditingInvoice = true
                        },
                        onCreateInvoiceClick = {
                            selectedInvoiceForEdit = null
                            isEditingInvoice = true
                        }
                    )
                }
                1 -> {
                    ReceiptListScreen(
                        receipts = receipts,
                        onReceiptClick = { rec ->
                            selectedReceiptForView = rec
                            isViewingReceipt = true
                        }
                    )
                }
                2 -> {
                    QrGeneratorScreen()
                }
                3 -> {
                    PasswordGeneratorScreen(
                        historyList = passwords,
                        onSavePassword = { item ->
                            scope.launch { repository.savePassword(item) }
                        },
                        onClearHistory = {
                            scope.launch { repository.clearPasswords() }
                        }
                    )
                }
            }
        }
    }
}
