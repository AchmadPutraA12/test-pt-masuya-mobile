package com.example.aplikasi_mobile_java.ui.customer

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
import com.example.aplikasi_mobile_java.data.model.Customer
import com.example.aplikasi_mobile_java.data.model.CustomerRequest
import com.example.aplikasi_mobile_java.viewmodel.CustomerActionState
import com.example.aplikasi_mobile_java.viewmodel.CustomerState
import com.example.aplikasi_mobile_java.viewmodel.CustomerViewModel

private val primaryBlue = Color(0xFF3517FF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerListScreen(navController: NavController, vm: CustomerViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val actionState by vm.actionState.collectAsState()

    LaunchedEffect(Unit) { vm.loadCustomers() }

    LaunchedEffect(actionState) {
        if (actionState is CustomerActionState.Done) vm.resetActionState()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customer", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryBlue),
                actions = {
                    IconButton(onClick = { navController.navigate("customers/create") }) {
                        Icon(Icons.Filled.Add, contentDescription = "Tambah", tint = Color.White)
                    }
                }
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val s = state) {
                is CustomerState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is CustomerState.Error -> Text(s.message, modifier = Modifier.align(Alignment.Center).padding(16.dp), color = Color.Red)
                is CustomerState.Success -> {
                    if (s.customers.isEmpty()) {
                        Text("Belum ada customer.", modifier = Modifier.align(Alignment.Center), color = Color(0xFF9CA3AF))
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(s.customers) { customer ->
                                CustomerCard(
                                    customer = customer,
                                    onEdit = { navController.navigate("customers/edit/${customer.id}") },
                                    onDelete = { vm.deleteCustomer(customer.id) }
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
private fun CustomerCard(customer: Customer, onEdit: () -> Unit, onDelete: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Hapus Customer") },
            text = { Text("Hapus \"${customer.namaCustomer}\"?") },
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
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(customer.kodeCustomer, fontSize = 12.sp, color = Color(0xFF6B7280))
                Text(customer.namaCustomer, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    listOf(customer.kota, customer.provinsi).filter { it.isNotBlank() }.joinToString(", "),
                    fontSize = 13.sp, color = Color(0xFF6B7280)
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = primaryBlue)
            }
            IconButton(onClick = { showDialog = true }) {
                Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = Color(0xFFEF4444))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerFormScreen(
    navController: NavController,
    customerId: Int? = null,
    vm: CustomerViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    val actionState by vm.actionState.collectAsState()
    val isEdit = customerId != null

    var kodeCustomer by remember { mutableStateOf("") }
    var namaCustomer by remember { mutableStateOf("") }
    var alamat by remember { mutableStateOf("") }
    var provinsi by remember { mutableStateOf("") }
    var kota by remember { mutableStateOf("") }
    var kecamatan by remember { mutableStateOf("") }
    var kelurahan by remember { mutableStateOf("") }
    var kodePos by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!initialized && isEdit) vm.loadCustomers()
    }

    LaunchedEffect(state) {
        if (!initialized && isEdit && state is CustomerState.Success) {
            val c = (state as CustomerState.Success).customers.find { it.id == customerId }
            c?.let {
                kodeCustomer = it.kodeCustomer
                namaCustomer = it.namaCustomer
                alamat = it.alamat
                provinsi = it.provinsi
                kota = it.kota
                kecamatan = it.kecamatan
                kelurahan = it.kelurahan
                kodePos = it.kodePos
                initialized = true
            }
        }
    }

    LaunchedEffect(actionState) {
        if (actionState is CustomerActionState.Done) {
            vm.resetActionState()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEdit) "Edit Customer" else "Tambah Customer",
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
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedTextField(value = kodeCustomer, onValueChange = { kodeCustomer = it }, label = { Text("Kode Customer") }, modifier = Modifier.fillMaxWidth(), enabled = !isEdit, singleLine = true)
            }
            item {
                OutlinedTextField(value = namaCustomer, onValueChange = { namaCustomer = it }, label = { Text("Nama Customer") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            item {
                OutlinedTextField(value = alamat, onValueChange = { alamat = it }, label = { Text("Alamat") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
            }
            item {
                OutlinedTextField(value = kelurahan, onValueChange = { kelurahan = it }, label = { Text("Kelurahan") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            item {
                OutlinedTextField(value = kecamatan, onValueChange = { kecamatan = it }, label = { Text("Kecamatan") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            item {
                OutlinedTextField(value = kota, onValueChange = { kota = it }, label = { Text("Kota") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            item {
                OutlinedTextField(value = provinsi, onValueChange = { provinsi = it }, label = { Text("Provinsi") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            item {
                OutlinedTextField(value = kodePos, onValueChange = { kodePos = it }, label = { Text("Kode Pos") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            if (actionState is CustomerActionState.Error) {
                item {
                    Text((actionState as CustomerActionState.Error).message, color = Color.Red, fontSize = 13.sp)
                }
            }
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        val req = CustomerRequest(
                            kodeCustomer = kodeCustomer.trim(),
                            namaCustomer = namaCustomer.trim(),
                            alamat = alamat.trim(),
                            provinsi = provinsi.trim(),
                            kota = kota.trim(),
                            kecamatan = kecamatan.trim(),
                            kelurahan = kelurahan.trim(),
                            kodePos = kodePos.trim()
                        )
                        if (isEdit) vm.updateCustomer(customerId!!, req) else vm.createCustomer(req)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                    enabled = actionState !is CustomerActionState.Loading
                ) {
                    if (actionState is CustomerActionState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text(if (isEdit) "Simpan Perubahan" else "Tambah Customer", color = Color.White)
                    }
                }
            }
        }
    }
}
