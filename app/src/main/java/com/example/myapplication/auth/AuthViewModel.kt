package com.example.myapplication.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await

sealed class AuthStatus {
    data object Idle : AuthStatus()
    data object Loading : AuthStatus()
    data object Success : AuthStatus()
    data class Error(val message: String) : AuthStatus()
}

/** Thin wrapper around Firebase email/password auth for the Login and Sign Up screens. */
class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _status = MutableStateFlow<AuthStatus>(AuthStatus.Idle)
    val status: StateFlow<AuthStatus> = _status

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _status.value = AuthStatus.Error("Please enter email and password")
            return
        }
        _status.value = AuthStatus.Loading
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(email.trim(), password).await()
                _status.value = AuthStatus.Success
            } catch (e: Exception) {
                _status.value = AuthStatus.Error(e.message ?: "Login failed")
            }
        }
    }

    fun signUp(email: String, password: String, confirmPassword: String) {
        if (email.isBlank() || password.isBlank()) {
            _status.value = AuthStatus.Error("Please enter email and password")
            return
        }
        if (password != confirmPassword) {
            _status.value = AuthStatus.Error("Passwords do not match")
            return
        }
        if (password.length < 6) {
            _status.value = AuthStatus.Error("Password must be at least 6 characters")
            return
        }
        _status.value = AuthStatus.Loading
        viewModelScope.launch {
            try {
                auth.createUserWithEmailAndPassword(email.trim(), password).await()
                _status.value = AuthStatus.Success
            } catch (e: Exception) {
                _status.value = AuthStatus.Error(e.message ?: "Sign up failed")
            }
        }
    }

    fun resetStatus() {
        _status.value = AuthStatus.Idle
    }
}
