package com.example.dsy1105_004v2026.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dsy1105_004v2026.AppContainer
import com.example.dsy1105_004v2026.data.repository.AuthRepository
import com.example.dsy1105_004v2026.data.repository.LoginResult
import com.example.dsy1105_004v2026.domain.validation.LoginValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val userError: String? = null,
    val passError: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) =
        _uiState.update { it.copy(username = value, userError = null, error = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, passError = null, error = null) }

    fun submit(onSuccess: () -> Unit) {
        val actual = _uiState.value
        if (actual.isLoading) return

        val errores = LoginValidator.validate(actual.username, actual.password)
        if (errores.hasErrors) {
            _uiState.update { it.copy(userError = errores.userError, passError = errores.passError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (authRepository.login(actual.username, actual.password)) {
                is LoginResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess()
                }
                LoginResult.InvalidCredentials ->
                    _uiState.update { it.copy(isLoading = false, error = "Usuario o contraseña incorrectos") }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer) = viewModelFactory {
            initializer { LoginViewModel(container.authRepository) }
        }
    }
}
