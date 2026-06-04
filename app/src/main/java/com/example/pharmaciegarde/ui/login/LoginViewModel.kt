package com.example.pharmaciegarde.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.pharmaciegarde.utils.SessionManager

class LoginViewModel : ViewModel() {

    private val _loginResult = MutableLiveData<LoginResult>()
    val loginResult: LiveData<LoginResult> = _loginResult

    companion object {
        private const val VALID_EMAIL = "admin@gmail.com"
        private const val VALID_PASSWORD = "1234"
    }

    fun login(email: String, password: String, sessionManager: SessionManager) {
        if (email.isBlank()) {
            _loginResult.value = LoginResult.Error("Veuillez saisir votre email")
            return
        }
        if (password.isBlank()) {
            _loginResult.value = LoginResult.Error("Veuillez saisir votre mot de passe")
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _loginResult.value = LoginResult.Error("Format d'email invalide")
            return
        }
        if (email == VALID_EMAIL && password == VALID_PASSWORD) {
            sessionManager.saveSession(email)
            _loginResult.value = LoginResult.Success
        } else {
            _loginResult.value = LoginResult.Error("Email ou mot de passe incorrect")
        }
    }
}

sealed class LoginResult {
    data object Success : LoginResult()
    data class Error(val message: String) : LoginResult()
}
