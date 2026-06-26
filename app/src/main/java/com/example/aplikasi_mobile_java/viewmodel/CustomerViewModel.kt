package com.example.aplikasi_mobile_java.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasi_mobile_java.data.api.RetrofitClient
import com.example.aplikasi_mobile_java.data.model.Customer
import com.example.aplikasi_mobile_java.data.model.CustomerRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class CustomerState {
    object Idle : CustomerState()
    object Loading : CustomerState()
    data class Success(val customers: List<Customer>) : CustomerState()
    data class Error(val message: String) : CustomerState()
}

sealed class CustomerActionState {
    object Idle : CustomerActionState()
    object Loading : CustomerActionState()
    object Done : CustomerActionState()
    data class Error(val message: String) : CustomerActionState()
}

class CustomerViewModel : ViewModel() {

    private val api = RetrofitClient.api

    private val _state = MutableStateFlow<CustomerState>(CustomerState.Idle)
    val state: StateFlow<CustomerState> = _state

    private val _actionState = MutableStateFlow<CustomerActionState>(CustomerActionState.Idle)
    val actionState: StateFlow<CustomerActionState> = _actionState

    fun loadCustomers() {
        _state.value = CustomerState.Loading
        viewModelScope.launch {
            try {
                val resp = api.getCustomers()
                if (resp.isSuccessful) {
                    _state.value = CustomerState.Success(resp.body()!!.data)
                } else {
                    _state.value = CustomerState.Error("Gagal memuat customer.")
                }
            } catch (e: Exception) {
                _state.value = CustomerState.Error("Error: ${e.message}")
            }
        }
    }

    fun createCustomer(request: CustomerRequest) {
        _actionState.value = CustomerActionState.Loading
        viewModelScope.launch {
            try {
                val resp = api.createCustomer(request)
                if (resp.isSuccessful) {
                    _actionState.value = CustomerActionState.Done
                    loadCustomers()
                } else {
                    _actionState.value = CustomerActionState.Error("Gagal menyimpan customer.")
                }
            } catch (e: Exception) {
                _actionState.value = CustomerActionState.Error("Error: ${e.message}")
            }
        }
    }

    fun updateCustomer(id: Int, request: CustomerRequest) {
        _actionState.value = CustomerActionState.Loading
        viewModelScope.launch {
            try {
                val resp = api.updateCustomer(id, request)
                if (resp.isSuccessful) {
                    _actionState.value = CustomerActionState.Done
                    loadCustomers()
                } else {
                    _actionState.value = CustomerActionState.Error("Gagal memperbarui customer.")
                }
            } catch (e: Exception) {
                _actionState.value = CustomerActionState.Error("Error: ${e.message}")
            }
        }
    }

    fun deleteCustomer(id: Int) {
        _actionState.value = CustomerActionState.Loading
        viewModelScope.launch {
            try {
                val resp = api.deleteCustomer(id)
                if (resp.isSuccessful) {
                    _actionState.value = CustomerActionState.Done
                    loadCustomers()
                } else {
                    val msg = resp.errorBody()?.string() ?: "Gagal menghapus customer."
                    _actionState.value = CustomerActionState.Error(msg)
                }
            } catch (e: Exception) {
                _actionState.value = CustomerActionState.Error("Error: ${e.message}")
            }
        }
    }

    fun resetActionState() {
        _actionState.value = CustomerActionState.Idle
    }
}
