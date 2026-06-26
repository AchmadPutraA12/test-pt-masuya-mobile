package com.example.aplikasi_mobile_java

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.aplikasi_mobile_java.viewmodel.AuthViewModel
import kotlinx.coroutines.launch

data class NavItem(val label: String, val icon: ImageVector, val route: String? = null)

val navItems = listOf(
    NavItem("Dashboard", Icons.Filled.Home),
    NavItem("Produk", Icons.Filled.ShoppingCart, "products"),
    NavItem("Customer", Icons.Filled.Person, "customers"),
    NavItem("Transaksi", Icons.Filled.List, "transactions"),
    NavItem("Pengaturan", Icons.Filled.Settings),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, authViewModel: AuthViewModel) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var selectedNav by remember { mutableStateOf("Dashboard") }

    val userName by authViewModel.userName.collectAsState()
    val userEmail by authViewModel.userEmail.collectAsState()

    val primaryBlue = Color(0xFF3517FF)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(280.dp),
                drawerContainerColor = Color.White,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF3517FF), Color(0xFF6B48FF))
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                        ) {
                            Text(
                                text = userName.firstOrNull()?.uppercase() ?: "U",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = userName.ifEmpty { "User" }, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(text = userEmail.ifEmpty { "" }, fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                navItems.forEach { item ->
                    val isSelected = selectedNav == item.label
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = item.label,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        selected = isSelected,
                        onClick = {
                            selectedNav = item.label
                            scope.launch { drawerState.close() }
                            if (item.route != null) {
                                navController.navigate(item.route)
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (isSelected) primaryBlue else Color(0xFF6B7280)
                            )
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = primaryBlue.copy(alpha = 0.1f),
                            selectedTextColor = primaryBlue,
                            selectedIconColor = primaryBlue,
                            unselectedTextColor = Color(0xFF374151),
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Divider(modifier = Modifier.padding(horizontal = 16.dp), color = Color(0xFFE5E7EB))

                NavigationDrawerItem(
                    label = {
                        Text(text = "Keluar", color = Color(0xFFEF4444), fontWeight = FontWeight.SemiBold)
                    },
                    selected = false,
                    onClick = {
                        authViewModel.logout()
                        navController.navigate("login") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    icon = {
                        Icon(imageVector = Icons.Filled.ExitToApp, contentDescription = "Logout", tint = Color(0xFFEF4444))
                    },
                    colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color(0xFFFFF1F1)),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(text = selectedNav, fontWeight = FontWeight.Bold, color = Color.White)
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Menu", tint = Color.White)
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
                    .padding(20.dp)
            ) {
                when (selectedNav) {
                    "Dashboard" -> DashboardContent(navController)
                    "Pengaturan" -> PlaceholderContent("Pengaturan", Icons.Filled.Settings)
                    else -> {}
                }
            }
        }
    }
}

@Composable
fun DashboardContent(navController: NavController) {
    Text(text = "Selamat datang kembali!", fontSize = 15.sp, color = Color(0xFF6B7280))
    Spacer(modifier = Modifier.height(20.dp))

    DashboardMenuCard(
        label = "Produk",
        description = "Kelola data produk",
        icon = Icons.Filled.ShoppingCart,
        accent = Color(0xFF3517FF),
        onClick = { navController.navigate("products") }
    )
    Spacer(modifier = Modifier.height(12.dp))
    DashboardMenuCard(
        label = "Customer",
        description = "Kelola data customer",
        icon = Icons.Filled.Person,
        accent = Color(0xFF10B981),
        onClick = { navController.navigate("customers") }
    )
    Spacer(modifier = Modifier.height(12.dp))
    DashboardMenuCard(
        label = "Transaksi",
        description = "Kelola data transaksi",
        icon = Icons.Filled.List,
        accent = Color(0xFFF59E0B),
        onClick = { navController.navigate("transactions") }
    )
}

@Composable
fun DashboardMenuCard(label: String, description: String, icon: ImageVector, accent: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.12f))
            ) {
                Icon(imageVector = icon, contentDescription = label, tint = accent, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF111827))
                Text(text = description, fontSize = 13.sp, color = Color(0xFF6B7280))
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null, tint = Color(0xFFD1D5DB))
        }
    }
}

@Composable
fun PlaceholderContent(title: String, icon: ImageVector) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = title, modifier = Modifier.size(64.dp), tint = Color(0xFFD1D5DB))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Halaman $title", fontSize = 16.sp, color = Color(0xFF9CA3AF))
        }
    }
}
