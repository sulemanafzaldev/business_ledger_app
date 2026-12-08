package com.bkuc.businessledger.repo


import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.providers.builtin.Email

class AuthRepository(private val auth: Auth) {

    suspend fun isLoggedIn(): Boolean {
        auth.awaitInitialization()
        return auth.currentSessionOrNull() != null
    }

    suspend fun login(email: String, password: String) {
        auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    /** true = seedha login ho gaya, false = email confirm karni hogi */
    suspend fun register(email: String, password: String): Boolean {
        auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
        return auth.currentSessionOrNull() != null
    }

    suspend fun logout() = auth.signOut()
    suspend fun changePassword(newPassword: String) {
        auth.updateUser { password = newPassword }
    }
    fun currentEmail(): String? = auth.currentUserOrNull()?.email
}
