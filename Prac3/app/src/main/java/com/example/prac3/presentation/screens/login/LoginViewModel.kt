package com.example.prac3.presentation.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prac3.domain.model.User
import com.example.prac3.domain.usecase.GetTokenUseCase
import com.example.prac3.domain.usecase.LoginUseCase
import com.example.prac3.domain.usecase.SaveTokenUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class LoginState {
    data object Idle : LoginState()
    data object Loading : LoginState()
    data class Success(val user: User) : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val saveTokenUseCase: SaveTokenUseCase,
    private val getTokenUseCase: GetTokenUseCase
) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    init {
        checkAuth()
    }

    private fun checkAuth() {
        viewModelScope.launch {
            val token = getTokenUseCase()
            if (token != null) {
                _loginState.value = LoginState.Success(
                    User(
                        id = -1,
                        username = "",
                        email = "",
                        firstName = "",
                        lastName = "",
                        gender = "",
                        image = ""
                    )
                )
            }
        }
    }

    fun onUsernameChange(newUsername: String) {
        _username.value = newUsername
    }

    fun onPasswordChange(newPassword: String) {
        _password.value = newPassword
    }

    fun login() {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading

            val result = loginUseCase(_username.value, _password.value)
            result.onSuccess { (token, user) ->
                saveTokenUseCase(token)
                _loginState.value = LoginState.Success(user)
            }.onFailure { exception ->
                val errorMessage = when (exception) {
                    is java.net.UnknownHostException -> "Нет соединения с интернетом"
                    is java.net.SocketTimeoutException -> "Таймаут соединения"
                    else -> "Неверные данные для входа"
                }
                _loginState.value = LoginState.Error(errorMessage)
            }
        }
    }

    fun clearError() {
        _loginState.value = LoginState.Idle
    }
}
