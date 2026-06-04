package com.example.pharmaciegarde.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.pharmaciegarde.databinding.ActivityLoginBinding
import com.example.pharmaciegarde.ui.pharmacies.PharmaciesActivity
import com.example.pharmaciegarde.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: LoginViewModel
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        viewModel = ViewModelProvider(this)[LoginViewModel::class.java]

        if (sessionManager.isLoggedIn()) {
            navigateToPharmacies()
            return
        }

        setupViews()
        observeViewModel()
    }

    private fun setupViews() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            binding.btnLogin.isEnabled = false
            binding.progressBar.visibility = View.VISIBLE
            viewModel.login(email, password, sessionManager)
        }
    }

    private fun observeViewModel() {
        viewModel.loginResult.observe(this) { result ->
            binding.btnLogin.isEnabled = true
            binding.progressBar.visibility = View.GONE
            when (result) {
                is LoginResult.Success -> navigateToPharmacies()
                is LoginResult.Error -> {
                    binding.tilEmail.error = null
                    binding.tilPassword.error = null
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun navigateToPharmacies() {
        val intent = Intent(this, PharmaciesActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
