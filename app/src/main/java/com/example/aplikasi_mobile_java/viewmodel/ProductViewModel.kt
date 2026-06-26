package com.example.aplikasi_mobile_java.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasi_mobile_java.data.api.RetrofitClient
import com.example.aplikasi_mobile_java.data.model.Product
import com.example.aplikasi_mobile_java.data.model.ProductRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ProductState {
    object Idle : ProductState()
    object Loading : ProductState()
    data class Success(val products: List<Product>) : ProductState()
    data class Error(val message: String) : ProductState()
}

sealed class ProductActionState {
    object Idle : ProductActionState()
    object Loading : ProductActionState()
    object Done : ProductActionState()
    data class Error(val message: String) : ProductActionState()
}

class ProductViewModel : ViewModel() {

    private val api = RetrofitClient.api

    private val _state = MutableStateFlow<ProductState>(ProductState.Idle)
    val state: StateFlow<ProductState> = _state

    private val _actionState = MutableStateFlow<ProductActionState>(ProductActionState.Idle)
    val actionState: StateFlow<ProductActionState> = _actionState

    fun loadProducts() {
        _state.value = ProductState.Loading
        viewModelScope.launch {
            try {
                val resp = api.getProducts()
                if (resp.isSuccessful) {
                    _state.value = ProductState.Success(resp.body()!!.data)
                } else {
                    _state.value = ProductState.Error("Gagal memuat produk.")
                }
            } catch (e: Exception) {
                _state.value = ProductState.Error("Error: ${e.message}")
            }
        }
    }

    fun createProduct(request: ProductRequest) {
        _actionState.value = ProductActionState.Loading
        viewModelScope.launch {
            try {
                val resp = api.createProduct(request)
                if (resp.isSuccessful) {
                    _actionState.value = ProductActionState.Done
                    loadProducts()
                } else {
                    _actionState.value = ProductActionState.Error("Gagal menyimpan produk.")
                }
            } catch (e: Exception) {
                _actionState.value = ProductActionState.Error("Error: ${e.message}")
            }
        }
    }

    fun updateProduct(id: Int, request: ProductRequest) {
        _actionState.value = ProductActionState.Loading
        viewModelScope.launch {
            try {
                val resp = api.updateProduct(id, request)
                if (resp.isSuccessful) {
                    _actionState.value = ProductActionState.Done
                    loadProducts()
                } else {
                    _actionState.value = ProductActionState.Error("Gagal memperbarui produk.")
                }
            } catch (e: Exception) {
                _actionState.value = ProductActionState.Error("Error: ${e.message}")
            }
        }
    }

    fun deleteProduct(id: Int) {
        _actionState.value = ProductActionState.Loading
        viewModelScope.launch {
            try {
                val resp = api.deleteProduct(id)
                if (resp.isSuccessful) {
                    _actionState.value = ProductActionState.Done
                    loadProducts()
                } else {
                    val msg = resp.errorBody()?.string() ?: "Gagal menghapus produk."
                    _actionState.value = ProductActionState.Error(msg)
                }
            } catch (e: Exception) {
                _actionState.value = ProductActionState.Error("Error: ${e.message}")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = ProductActionState.Idle
    }
}
