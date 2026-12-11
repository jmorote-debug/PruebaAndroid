
package com.example.pfa.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.pfa.data.model.User
import com.example.pfa.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated

    fun register(
        email: String,
        password: String,
        username: String
    ) {
        _isLoading.value = true
        _errorMessage.value = null

        authRepository.register(email, password) { success, error ->
            if (success) {
                val uid = authRepository.getCurrentUserId()

                if (uid != null) {
                    val user = User(
                        uid = uid,
                        username = username,
                        email = email,
                        createdAt = System.currentTimeMillis()
                    )

                    authRepository.saveUser(user) { saved, saveError ->
                        _isLoading.value = false

                        if (saved) {
                            _isAuthenticated.value = true
                        } else {
                            _errorMessage.value = saveError
                        }
                    }
                } else {
                    _isLoading.value = false
                    _errorMessage.value = "No se pudo obtener el usuario"
                }
            } else {
                _isLoading.value = false
                _errorMessage.value = error
            }
        }
    }

    fun login(email: String, password: String) {
        _isLoading.value = true
        _errorMessage.value = null

        authRepository.login(email, password) { success, error ->
            _isLoading.value = false

            if (success) {
                _isAuthenticated.value = true
            } else {
                _errorMessage.value = "Email o contraseña incorrectos"
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _isAuthenticated.value = false
    }
}
