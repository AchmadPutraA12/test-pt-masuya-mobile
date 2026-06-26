package com.example.aplikasi_mobile_java

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aplikasi_mobile_java.ui.customer.CustomerFormScreen
import com.example.aplikasi_mobile_java.ui.customer.CustomerListScreen
import com.example.aplikasi_mobile_java.ui.product.ProductFormScreen
import com.example.aplikasi_mobile_java.ui.product.ProductListScreen
import com.example.aplikasi_mobile_java.ui.theme.AplikasiMobileJavaTheme
import com.example.aplikasi_mobile_java.ui.transaction.TransactionDetailScreen
import com.example.aplikasi_mobile_java.ui.transaction.TransactionFormScreen
import com.example.aplikasi_mobile_java.ui.transaction.TransactionListScreen
import com.example.aplikasi_mobile_java.viewmodel.AuthViewModel
import com.example.aplikasi_mobile_java.viewmodel.CustomerViewModel
import com.example.aplikasi_mobile_java.viewmodel.ProductViewModel
import com.example.aplikasi_mobile_java.viewmodel.TransactionViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AplikasiMobileJavaTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val productViewModel: ProductViewModel = viewModel()
    val customerViewModel: CustomerViewModel = viewModel()
    val transactionViewModel: TransactionViewModel = viewModel()

    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            LoginScreen(navController, authViewModel)
        }

        composable("register") {
            RegisterScreen(navController)
        }

        composable("dashboard") {
            DashboardScreen(navController, authViewModel)
        }

        composable("products") {
            ProductListScreen(navController, productViewModel)
        }
        composable("products/create") {
            ProductFormScreen(navController, productId = null, vm = productViewModel)
        }
        composable(
            "products/edit/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStack ->
            val id = backStack.arguments?.getInt("id")
            ProductFormScreen(navController, productId = id, vm = productViewModel)
        }

        composable("customers") {
            CustomerListScreen(navController, customerViewModel)
        }
        composable("customers/create") {
            CustomerFormScreen(navController, customerId = null, vm = customerViewModel)
        }
        composable(
            "customers/edit/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStack ->
            val id = backStack.arguments?.getInt("id")
            CustomerFormScreen(navController, customerId = id, vm = customerViewModel)
        }

        composable("transactions") {
            TransactionListScreen(navController, transactionViewModel)
        }
        composable("transactions/create") {
            TransactionFormScreen(navController, transactionId = null, vm = transactionViewModel)
        }
        composable(
            "transactions/detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStack ->
            val id = backStack.arguments?.getInt("id") ?: 0
            TransactionDetailScreen(navController, id, transactionViewModel)
        }
        composable(
            "transactions/edit/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStack ->
            val id = backStack.arguments?.getInt("id")
            TransactionFormScreen(navController, transactionId = id, vm = transactionViewModel)
        }
    }
}
