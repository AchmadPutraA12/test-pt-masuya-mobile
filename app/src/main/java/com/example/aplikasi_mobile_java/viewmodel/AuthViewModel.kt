package com.example.aplikasi_mobile_java.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasi_mobile_java.data.api.RetrofitClient
import com.example.aplikasi_mobile_java.data.api.TokenManager
import com.example.aplikasi_mobile_java.data.model.LoginRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    val tokenManager = TokenManager(application)
    private val api = RetrofitClient.api

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName

    private val _userEmail = MutableStateFlow("")
    val userEmail: StateFlow<String> = _userEmail

    init {
        viewModelScope.launch {
            val token = tokenManager.tokenFlow.first()
            val name = tokenManager.userNameFlow.first()
            val email = tokenManager.userEmailFlow.first()
            if (token != null) {
                RetrofitClient.setToken(token)
                _userName.value = name ?: ""
                _userEmail.value = email ?: ""
                _state.value = AuthState.Success
            }
        }
    }

    fun login(email: String, password: String) {
        _state.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val resp = api.login(LoginRequest(email, password))
                if (resp.isSuccessful) {
                    val body = resp.body()!!
                    tokenManager.saveToken(body.token, body.user.name, body.user.email)
                    RetrofitClient.setToken(body.token)
                    _userName.value = body.user.name
                    _userEmail.value = body.user.email
                    _state.value = AuthState.Success
                } else {
                    _state.value = AuthState.Error("Email atau password salah.")
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error("Gagal terhubung ke server: ${e.message}")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                api.logout()
            } catch (_: Exception) {}
            tokenManager.clearToken()
            RetrofitClient.setToken(null)
            _state.value = AuthState.Idle
        }
    }

    fun resetState() {
        _state.value = AuthState.Idle
    }
}
