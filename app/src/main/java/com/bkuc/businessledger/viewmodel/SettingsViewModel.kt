package com.bkuc.businessledger.viewmodel


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.repo.AuthRepository
import kotlinx.coroutines.launch

class SettingsViewModel : ViewModel() {

    private val auth = AuthRepository()

    val email: String = auth.currentEmail() ?: ""

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    fun changePassword(newPassword: String) {
        if (newPassword.length < 6) {
            _message.value = "Password must be at least 6 characters"
            return
        }
        viewModelScope.launch {
            _message.value = try {
                auth.changePassword(newPassword)
                "Password updated"
            } catch (e: Exception) {
                e.message ?: "Could not update password"
            }
        }
    }

    suspend fun logout() = auth.logout()

    fun messageShown() { _message.value = null }
}