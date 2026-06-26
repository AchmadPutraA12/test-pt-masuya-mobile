package com.example.aplikasi_mobile_java.ui.transaction

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import java.time.LocalDate
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aplikasi_mobile_java.data.model.TransactionDetailRequest
import com.example.aplikasi_mobile_java.data.model.TransactionRequest
import com.example.aplikasi_mobile_java.viewmodel.TransactionActionState
import com.example.aplikasi_mobile_java.viewmodel.TransactionState
import com.example.aplikasi_mobile_java.viewmodel.TransactionViewModel

private val primaryBlue = Color(0xFF3517FF)

data class DetailFormItem(
    var kodeProduk: String = "",
    var qty: String = "1",
    var harga: String = "",
    var disc1: String = "0",
    var disc2: String = "0",
    var disc3: String = "0",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormScreen(
    navController: NavController,
    transactionId: Int? = null,
    vm: TransactionViewModel = viewModel()
) {
    val actionState by vm.actionState.collectAsState()
    val products by vm.products.collectAsState()
    val customers by vm.customers.collectAsState()
    val generatedInvNo by vm.generatedInvNo.collectAsState()
    val state by vm.state.collectAsState()
    val isEdit = transactionId != null

    var kodeCustomer by remember { mutableStateOf("") }
    var tglInv by remember { mutableStateOf(LocalDate.now().toString()) }
    var details by remember { mutableStateOf(listOf(DetailFormItem())) }
    var initialized by remember { mutableStateOf(false) }

    var customerExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.loadFormData() }

    LaunchedEffect(state, initialized) {
        if (!initialized && isEdit && state is TransactionState.Success) {
            val trx = (state as TransactionState.Success).transactions.find { it.id == transactionId }
            trx?.let {
                kodeCustomer = it.kodeCustomer
                tglInv = it.tglInv
                details = it.details.map { d ->
                    DetailFormItem(
                        kodeProduk = d.kodeProduk,
                        qty = d.qty.toString(),
                        harga = d.harga.toInt().toString(),
                        disc1 = d.disc1.toString(),
                        disc2 = d.disc2.toString(),
                        disc3 = d.disc3.toString(),
                    )
                }.ifEmpty { listOf(DetailFormItem()) }
                initialized = true
            }
        }
        if (!initialized && isEdit && state is TransactionState.Idle) {
            vm.loadTransactions()
        }
    }

    LaunchedEffect(actionState) {
        if (actionState is TransactionActionState.Done) {
            vm.resetActionState()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEdit) "Edit Transaksi" else "Tambah Transaksi",
                        color = Color.White, fontWeight = FontWeight.Bold
                    )
                },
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
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                if (!isEdit && generatedInvNo.isNotEmpty()) {
                    Text("No. Invoice: $generatedInvNo", fontSize = 13.sp, color = Color(0xFF6B7280))
                    Spacer(modifier = Modifier.height(4.dp))
                }

                ExposedDropdownMenuBox(
                    expanded = customerExpanded,
                    onExpandedChange = { customerExpanded = it }
                ) {
                    OutlinedTextField(
                        value = customers.find { it.kodeCustomer == kodeCustomer }?.namaCustomer ?: kodeCustomer,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Customer") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = customerExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = customerExpanded, onDismissRequest = { customerExpanded = false }) {
                        customers.forEach { c ->
                            DropdownMenuItem(
                                text = { Text("${c.kodeCustomer} - ${c.namaCustomer}") },
                                onClick = { kodeCustomer = c.kodeCustomer; customerExpanded = false }
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = tglInv,
                    onValueChange = { tglInv = it },
                    label = { Text("Tanggal Invoice (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("2026-06-27") }
                )
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Detail Item", fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    TextButton(
                        onClick = { details = details + DetailFormItem() },
                        colors = ButtonDefaults.textButtonColors(contentColor = primaryBlue)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah Item")
                    }
                }
            }

            itemsIndexed(details) { index, item ->
                DetailFormCard(
                    index = index,
                    item = item,
                    products = products.map { it.kodeProduk to it.namaProduk },
                    onUpdate = { updated ->
                        details = details.toMutableList().also { it[index] = updated }
                    },
                    onRemove = if (details.size > 1) {
                        { details = details.toMutableList().also { it.removeAt(index) } }
                    } else null
                )
            }

            if (actionState is TransactionActionState.Error) {
                item {
                    Text((actionState as TransactionActionState.Error).message, color = Color.Red, fontSize = 13.sp)
                }
            }

            item {
                Button(
                    onClick = {
                        val detailRequests = details.map { d ->
                            TransactionDetailRequest(
                                kodeProduk = d.kodeProduk.trim(),
                                qty = d.qty.toIntOrNull() ?: 1,
                                harga = d.harga.toDoubleOrNull() ?: 0.0,
                                disc1 = d.disc1.toDoubleOrNull() ?: 0.0,
                                disc2 = d.disc2.toDoubleOrNull() ?: 0.0,
                                disc3 = d.disc3.toDoubleOrNull() ?: 0.0,
                            )
                        }
                        val req = TransactionRequest(
                            kodeCustomer = kodeCustomer.trim(),
                            tglInv = tglInv.trim(),
                            details = detailRequests
                        )
                        if (isEdit) vm.updateTransaction(transactionId!!, req) else vm.createTransaction(req)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                    enabled = actionState !is TransactionActionState.Loading
                ) {
                    if (actionState is TransactionActionState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text(if (isEdit) "Simpan Perubahan" else "Buat Transaksi", color = Color.White)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailFormCard(
    index: Int,
    item: DetailFormItem,
    products: List<Pair<String, String>>,
    onUpdate: (DetailFormItem) -> Unit,
    onRemove: (() -> Unit)?
) {
    var productExpanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Item ${index + 1}", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), fontSize = 13.sp)
                if (onRemove != null) {
                    IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Hapus item", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                    }
                }
            }

            ExposedDropdownMenuBox(expanded = productExpanded, onExpandedChange = { productExpanded = it }) {
                OutlinedTextField(
                    value = products.find { it.first == item.kodeProduk }?.let { "${it.first} - ${it.second}" } ?: item.kodeProduk,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Produk") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = productExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = productExpanded, onDismissRequest = { productExpanded = false }) {
                    products.forEach { (kode, nama) ->
                        DropdownMenuItem(
                            text = { Text("$kode - $nama") },
                            onClick = { onUpdate(item.copy(kodeProduk = kode)); productExpanded = false }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = item.qty,
                    onValueChange = { onUpdate(item.copy(qty = it)) },
                    label = { Text("Qty") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = item.harga,
                    onValueChange = { onUpdate(item.copy(harga = it)) },
                    label = { Text("Harga") },
                    modifier = Modifier.weight(2f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = item.disc1,
                    onValueChange = { onUpdate(item.copy(disc1 = it)) },
                    label = { Text("Disc1%") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = item.disc2,
                    onValueChange = { onUpdate(item.copy(disc2 = it)) },
                    label = { Text("Disc2%") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = item.disc3,
                    onValueChange = { onUpdate(item.copy(disc3 = it)) },
                    label = { Text("Disc3%") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        }
    }
}
