package com.bkuc.businessledger.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import com.bkuc.businessledger.R
import com.bkuc.businessledger.viewmodel.AuthViewModel
import com.bkuc.businessledger.databinding.ActivityAuthBinding
import com.bkuc.businessledger.ui.MainActivity
import com.bkuc.businessledger.viewmodel.AuthState


class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private val viewModel: AuthViewModel by viewModels()
    private var registerMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        render()
        viewModel.checkSession()   // pehle se login ho to seedha app khul jaye

        binding.tvToggle.setOnClickListener {
            registerMode = !registerMode
            binding.tvMessage.isVisible = false
            render()
        }

        binding.btnSubmit.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val pass = binding.etPassword.text.toString()
            if (registerMode) viewModel.register(email, pass, binding.etConfirm.text.toString())
            else viewModel.login(email, pass)
        }

        viewModel.state.observe(this) { state ->
            val loading = state is AuthState.Loading
            binding.btnSubmit.isEnabled = !loading
            binding.btnSubmit.text = when {
                loading -> "Please wait…"
                registerMode -> "Create account"
                else -> "Log in"
            }
            when (state) {
                AuthState.LoggedIn -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
                is AuthState.Error -> showMessage(state.text, R.color.loss_red)
                is AuthState.Info -> showMessage(state.text, R.color.profit_green)
                else -> {}
            }
        }
    }

    private fun render() = with(binding) {
        tvTitle.text = if (registerMode) "Create account" else "Welcome back"
        tvSubtitle.text = if (registerMode) "Register to start using Business Ledger"
        else "Log in to Business Ledger"
        confirmGroup.isVisible = registerMode
        btnSubmit.text = if (registerMode) "Create account" else "Log in"
        tvToggle.text = if (registerMode) "Already have an account? Log in"
        else "Don't have an account? Register"
    }

    private fun showMessage(text: String, color: Int) {
        binding.tvMessage.text = text
        binding.tvMessage.setTextColor(ContextCompat.getColor(this, color))
        binding.tvMessage.isVisible = true
    }
}