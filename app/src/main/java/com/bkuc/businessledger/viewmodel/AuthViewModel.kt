package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.repo.AuthRepository
import kotlinx.coroutines.launch

sealed interface AuthState {
    data object Idle : AuthState
    data object Loading : AuthState
    data object LoggedIn : AuthState
    data class Info(val text: String) : AuthState
    data class Error(val text: String) : AuthState
}

class AuthViewModel : ViewModel() {

    private val repo = AuthRepository()

    private val _state = MutableLiveData<AuthState>(AuthState.Idle)
    val state: LiveData<AuthState> = _state

    fun checkSession() {
        viewModelScope.launch {
            if (repo.isLoggedIn()) _state.value = AuthState.LoggedIn
        }
    }

    fun login(email: String, password: String) {
        if (!valid(email, password)) return
        run { repo.login(email.trim(), password); AuthState.LoggedIn }
    }

    fun register(email: String, password: String, confirm: String) {
        if (!valid(email, password)) return
        if (password != confirm) {
            _state.value = AuthState.Error("Passwords do not match"); return
        }
        run {
            if (repo.register(email.trim(), password)) AuthState.LoggedIn
            else AuthState.Info("Account created. Please confirm your email, then log in.")
        }
    }

    private fun valid(email: String, password: String): Boolean {
        val msg = when {
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Enter a valid email"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
        if (msg != null) _state.value = AuthState.Error(msg)
        return msg == null
    }

    private fun run(block: suspend () -> AuthState) {
        _state.value = AuthState.Loading
        viewModelScope.launch {
            _state.value = try {
                block()
            } catch (e: Exception) {
                AuthState.Error(e.message ?: "Something went wrong")
            }
        }
    }
}