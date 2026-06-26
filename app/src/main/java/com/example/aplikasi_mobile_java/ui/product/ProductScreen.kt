package com.example.aplikasi_mobile_java.ui.product

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.aplikasi_mobile_java.data.model.Product
import com.example.aplikasi_mobile_java.data.model.ProductRequest
import com.example.aplikasi_mobile_java.viewmodel.ProductActionState
import com.example.aplikasi_mobile_java.viewmodel.ProductState
import com.example.aplikasi_mobile_java.viewmodel.ProductViewModel

private val primaryBlue = Color(0xFF3517FF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(navController: NavController, vm: ProductViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val actionState by vm.actionState.collectAsState()

    LaunchedEffect(Unit) { vm.loadProducts() }

    LaunchedEffect(actionState) {
        if (actionState is ProductActionState.Done) vm.resetActionState()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Produk", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = primaryBlue),
                actions = {
                    IconButton(onClick = { navController.navigate("products/create") }) {
                        Icon(Icons.Filled.Add, contentDescription = "Tambah", tint = Color.White)
                    }
                }
            )
        },
        containerColor = Color(0xFFF8FAFC)
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val s = state) {
                is ProductState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                is ProductState.Error -> Text(
                    s.message,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp),
                    color = Color.Red
                )
                is ProductState.Success -> {
                    if (s.products.isEmpty()) {
                        Text(
                            "Belum ada produk.",
                            modifier = Modifier.align(Alignment.Center),
                            color = Color(0xFF9CA3AF)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(s.products) { product ->
                                ProductCard(
                                    product = product,
                                    onEdit = { navController.navigate("products/edit/${product.id}") },
                                    onDelete = { vm.deleteProduct(product.id) }
                                )
                            }
                        }
                    }
                }
                else -> {}
            }

            if (actionState is ProductActionState.Loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            if (actionState is ProductActionState.Error) {
                val msg = (actionState as ProductActionState.Error).message
                LaunchedEffect(msg) {
                    vm.resetActionState()
                }
            }
        }
    }
}

@Composable
private fun ProductCard(product: Product, onEdit: () -> Unit, onDelete: () -> Unit) {
    var showDialog by remember { mutableStateOf(false) }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Hapus Produk") },
            text = { Text("Hapus \"${product.namaProduk}\"?") },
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
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(product.kodeProduk, fontSize = 12.sp, color = Color(0xFF6B7280))
                Text(product.namaProduk, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Rp ${"%,.0f".format(product.harga)}", fontSize = 13.sp, color = primaryBlue, fontWeight = FontWeight.Medium)
                    Text("Stok: ${product.stok}", fontSize = 13.sp, color = Color(0xFF6B7280))
                }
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
fun ProductFormScreen(
    navController: NavController,
    productId: Int? = null,
    vm: ProductViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    val actionState by vm.actionState.collectAsState()
    val isEdit = productId != null

    var kodeProduk by remember { mutableStateOf("") }
    var namaProduk by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var stok by remember { mutableStateOf("") }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!initialized && isEdit) {
            vm.loadProducts()
        }
    }

    LaunchedEffect(state) {
        if (!initialized && isEdit && state is ProductState.Success) {
            val product = (state as ProductState.Success).products.find { it.id == productId }
            product?.let {
                kodeProduk = it.kodeProduk
                namaProduk = it.namaProduk
                harga = it.harga.toInt().toString()
                stok = it.stok.toString()
                initialized = true
            }
        }
    }

    LaunchedEffect(actionState) {
        if (actionState is ProductActionState.Done) {
            vm.resetActionState()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEdit) "Edit Produk" else "Tambah Produk",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = kodeProduk,
                onValueChange = { kodeProduk = it },
                label = { Text("Kode Produk") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isEdit,
                singleLine = true
            )
            OutlinedTextField(
                value = namaProduk,
                onValueChange = { namaProduk = it },
                label = { Text("Nama Produk") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = harga,
                onValueChange = { harga = it },
                label = { Text("Harga") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            OutlinedTextField(
                value = stok,
                onValueChange = { stok = it },
                label = { Text("Stok") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            if (actionState is ProductActionState.Error) {
                Text(
                    (actionState as ProductActionState.Error).message,
                    color = Color.Red, fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val req = ProductRequest(
                        kodeProduk = kodeProduk.trim(),
                        namaProduk = namaProduk.trim(),
                        harga = harga.toDoubleOrNull() ?: 0.0,
                        stok = stok.toIntOrNull() ?: 0
                    )
                    if (isEdit) vm.updateProduct(productId!!, req) else vm.createProduct(req)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                enabled = actionState !is ProductActionState.Loading
            ) {
                if (actionState is ProductActionState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text(if (isEdit) "Simpan Perubahan" else "Tambah Produk", color = Color.White)
                }
            }
        }
    }
}
