package com.example.workoutapp.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.workoutapp.data.remote.api.AuthApi
import com.example.workoutapp.data.remote.api.LoginRequest
import com.example.workoutapp.data.remote.api.RegisterRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.workoutapp.data.local.prefs.TokenManager

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authApi: AuthApi,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    
    private val _isLoggedIn = MutableStateFlow(tokenManager.getToken() != null)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = authApi.login(LoginRequest(email, password))
                tokenManager.saveToken(response.token)
                _isLoggedIn.value = true
            } catch (e: Exception) {
                _error.value = "Login failed: Invalid credentials"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun register(email: String, password: String, name: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = authApi.register(RegisterRequest(email, password, name))
                tokenManager.saveToken(response.token)
                _isLoggedIn.value = true
            } catch (e: Exception) {
                _error.value = "Registration failed"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
