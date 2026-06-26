package com.example.aplikasi_mobile_java.ui.transaction

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aplikasi_mobile_java.data.model.Transaction
import com.example.aplikasi_mobile_java.viewmodel.TransactionActionState
import com.example.aplikasi_mobile_java.viewmodel.TransactionState
import com.example.aplikasi_mobile_java.viewmodel.TransactionViewModel

private val primaryBlue = Color(0xFF3517FF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionListScreen(navController: NavController, vm: TransactionViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val actionState by vm.actionState.collectAsState()

    LaunchedEffect(Unit) { vm.loadTransactions() }

    LaunchedEffect(actionState) {
        if (actionState is TransactionActionState.Done) vm.resetActionState()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transaksi", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryBlue),
                actions = {
                    IconButton(onClick = { navController.navigate("transactions/create") }) {
                        Icon(Icons.Filled.Add, contentDescription = "Tambah", tint = Color.White)
                    }
                }
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val s = state) {
                is TransactionState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is TransactionState.Error -> Text(s.message, modifier = Modifier.align(Alignment.Center).padding(16.dp), color = Color.Red)
                is TransactionState.Success -> {
                    if (s.transactions.isEmpty()) {
                        Text("Belum ada transaksi.", modifier = Modifier.align(Alignment.Center), color = Color(0xFF9CA3AF))
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(s.transactions) { trx ->
                                TransactionCard(
                                    transaction = trx,
                                    onView = { navController.navigate("transactions/detail/${trx.id}") },
                                    onEdit = { navController.navigate("transactions/edit/${trx.id}") },
                                    onDelete = { vm.deleteTransaction(trx.id) }
                                )
                            }
                        }
                    }
                }
                else -> {}
            }
        }
    }
}

@Composable
private fun TransactionCard(transaction: Transaction, onView: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Hapus Transaksi") },
            text = { Text("Hapus invoice \"${transaction.noInv}\"?") },
            confirmButton = {
                TextButton(onClick = { showDialog = false; onDelete() }) {
                    Text("Hapus", color = Color(0xFFEF4444))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text("Batal") }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(transaction.noInv, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = primaryBlue)
                    Text(transaction.namaCustomer, fontSize = 14.sp, color = Color(0xFF374151))
                    Text(transaction.tglInv, fontSize = 12.sp, color = Color(0xFF6B7280))
                }
                Text("Rp ${"%,.0f".format(transaction.total)}", fontWeight = FontWeight.Bold, color = Color(0xFF10B981), fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onView) { Text("Detail", color = primaryBlue) }
                TextButton(onClick = onEdit) { Text("Edit", color = primaryBlue) }
                TextButton(onClick = { showDialog = true }) { Text("Hapus", color = Color(0xFFEF4444)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreen(navController: NavController, transactionId: Int, vm: TransactionViewModel = viewModel()) {
    val transaction by vm.selectedTransaction.collectAsState()

    LaunchedEffect(transactionId) { vm.loadTransaction(transactionId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Transaksi", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryBlue)
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { padding ->
        val trx = transaction
        if (trx == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Invoice", fontSize = 12.sp, color = Color(0xFF6B7280))
                            Text(trx.noInv, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = primaryBlue)
                            Spacer(modifier = Modifier.height(4.dp))
                            DetailRow("Customer", trx.namaCustomer)
                            DetailRow("Alamat", trx.alamatCustomer)
                            DetailRow("Tanggal", trx.tglInv)
                            DetailRow("Total", "Rp ${"%,.0f".format(trx.total)}")
                        }
                    }
                }
                item {
                    Text("Detail Item", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF374151))
                }
                items(trx.details) { detail ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(1.dp)) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(detail.namaProduk, fontWeight = FontWeight.SemiBold)
                            Text("[${detail.kodeProduk}]", fontSize = 12.sp, color = Color(0xFF6B7280))
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("${detail.qty} x Rp ${"%,.0f".format(detail.hargaNet)}", fontSize = 13.sp, color = Color(0xFF6B7280))
                                Text("Rp ${"%,.0f".format(detail.jumlah)}", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF10B981))
                            }
                            if (detail.disc1 > 0 || detail.disc2 > 0 || detail.disc3 > 0) {
                                Text(
                                    "Diskon: ${detail.disc1}% / ${detail.disc2}% / ${detail.disc3}%",
                                    fontSize = 12.sp, color = Color(0xFF6B7280)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = Color(0xFF6B7280))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF111827))
    }
}
