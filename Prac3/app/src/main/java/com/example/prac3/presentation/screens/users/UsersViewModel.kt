package com.example.prac3.presentation.screens.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prac3.domain.model.User
import com.example.prac3.domain.usecase.GetTokenUseCase
import com.example.prac3.domain.usecase.GetUsersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UsersState {
    data object Idle : UsersState()
    data object Loading : UsersState()
    data class Success(val users: List<User>) : UsersState()
    data class Error(val message: String) : UsersState()
}

class UsersViewModel(
    private val getUsersUseCase: GetUsersUseCase,
    private val getTokenUseCase: GetTokenUseCase
) : ViewModel() {

    private val _usersState = MutableStateFlow<UsersState>(UsersState.Idle)
    val usersState: StateFlow<UsersState> = _usersState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _usersState.value = UsersState.Loading

            val token = getTokenUseCase()
            if (token == null) {
                _usersState.value = UsersState.Error("Не авторизован")
                return@launch
            }

            val result = getUsersUseCase(token)
            result.onSuccess { users ->
                _usersState.value = UsersState.Success(users)
            }.onFailure { exception ->
                val errorMessage = when (exception) {
                    is java.net.UnknownHostException -> "Нет соединения с интернетом"
                    is java.net.SocketTimeoutException -> "Таймаут соединения"
                    else -> "Ошибка загрузки пользователей"
                }
                _usersState.value = UsersState.Error(errorMessage)
            }
        }
    }
}
