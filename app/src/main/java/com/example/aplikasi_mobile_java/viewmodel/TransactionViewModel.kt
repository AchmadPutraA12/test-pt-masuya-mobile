package com.example.aplikasi_mobile_java.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasi_mobile_java.data.api.RetrofitClient
import com.example.aplikasi_mobile_java.data.model.Customer
import com.example.aplikasi_mobile_java.data.model.Product
import com.example.aplikasi_mobile_java.data.model.Transaction
import com.example.aplikasi_mobile_java.data.model.TransactionRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class TransactionState {
    object Idle : TransactionState()
    object Loading : TransactionState()
    data class Success(val transactions: List<Transaction>) : TransactionState()
    data class Error(val message: String) : TransactionState()
}

sealed class TransactionActionState {
    object Idle : TransactionActionState()
    object Loading : TransactionActionState()
    object Done : TransactionActionState()
    data class Error(val message: String) : TransactionActionState()
}

class TransactionViewModel : ViewModel() {

    private val api = RetrofitClient.api

    private val _state = MutableStateFlow<TransactionState>(TransactionState.Idle)
    val state: StateFlow<TransactionState> = _state

    private val _actionState = MutableStateFlow<TransactionActionState>(TransactionActionState.Idle)
    val actionState: StateFlow<TransactionActionState> = _actionState

    private val _selectedTransaction = MutableStateFlow<Transaction?>(null)
    val selectedTransaction: StateFlow<Transaction?> = _selectedTransaction

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers

    private val _generatedInvNo = MutableStateFlow("")
    val generatedInvNo: StateFlow<String> = _generatedInvNo

    fun loadTransactions() {
        _state.value = TransactionState.Loading
        viewModelScope.launch {
            try {
                val resp = api.getTransactions()
                if (resp.isSuccessful) {
                    _state.value = TransactionState.Success(resp.body()!!.data)
                } else {
                    _state.value = TransactionState.Error("Gagal memuat transaksi.")
                }
            } catch (e: Exception) {
                _state.value = TransactionState.Error("Error: ${e.message}")
            }
        }
    }

    fun loadTransaction(id: Int) {
        viewModelScope.launch {
            try {
                val resp = api.getTransaction(id)
                if (resp.isSuccessful) {
                    _selectedTransaction.value = resp.body()!!.data
                }
            } catch (_: Exception) {}
        }
    }

    fun loadFormData() {
        viewModelScope.launch {
            try {
                val pResp = api.getProducts()
                val cResp = api.getCustomers()
                val invResp = api.generateInvNumber()
                if (pResp.isSuccessful) _products.value = pResp.body()!!.data
                if (cResp.isSuccessful) _customers.value = cResp.body()!!.data
                if (invResp.isSuccessful) _generatedInvNo.value = invResp.body()!!.noInv
            } catch (_: Exception) {}
        }
    }

    fun createTransaction(request: TransactionRequest) {
        _actionState.value = TransactionActionState.Loading
        viewModelScope.launch {
            try {
                val resp = api.createTransaction(request)
                if (resp.isSuccessful) {
                    _actionState.value = TransactionActionState.Done
                    loadTransactions()
                } else {
                    _actionState.value = TransactionActionState.Error("Gagal menyimpan transaksi.")
                }
            } catch (e: Exception) {
                _actionState.value = TransactionActionState.Error("Error: ${e.message}")
            }
        }
    }

    fun updateTransaction(id: Int, request: TransactionRequest) {
        _actionState.value = TransactionActionState.Loading
        viewModelScope.launch {
            try {
                val resp = api.updateTransaction(id, request)
                if (resp.isSuccessful) {
                    _actionState.value = TransactionActionState.Done
                    loadTransactions()
                } else {
                    _actionState.value = TransactionActionState.Error("Gagal memperbarui transaksi.")
                }
            } catch (e: Exception) {
                _actionState.value = TransactionActionState.Error("Error: ${e.message}")
            }
        }
    }

    fun deleteTransaction(id: Int) {
        _actionState.value = TransactionActionState.Loading
        viewModelScope.launch {
            try {
                val resp = api.deleteTransaction(id)
                if (resp.isSuccessful) {
                    _actionState.value = TransactionActionState.Done
                    loadTransactions()
                } else {
                    _actionState.value = TransactionActionState.Error("Gagal menghapus transaksi.")
                }
            } catch (e: Exception) {
                _actionState.value = TransactionActionState.Error("Error: ${e.message}")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = TransactionActionState.Idle
    }
}
