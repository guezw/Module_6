package com.example.prac3.presentation.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prac3.domain.usecase.GetTokenUseCase
import com.example.prac3.domain.usecase.GetUserDetailUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UserDetailState {
    data object Idle : UserDetailState()
    data object Loading : UserDetailState()
    data class Success(val user: com.example.prac3.domain.model.User) : UserDetailState()
    data class Error(val message: String) : UserDetailState()
}

class UserDetailViewModel(
    private val getUserDetailUseCase: GetUserDetailUseCase,
    private val getTokenUseCase: GetTokenUseCase,
    private val userId: Int
) : ViewModel() {

    private val _detailState = MutableStateFlow<UserDetailState>(UserDetailState.Idle)
    val detailState: StateFlow<UserDetailState> = _detailState.asStateFlow()

    init {
        loadUserDetail()
    }

    fun loadUserDetail() {
        viewModelScope.launch {
            _detailState.value = UserDetailState.Loading

            val token = getTokenUseCase()
            if (token == null) {
                _detailState.value = UserDetailState.Error("Не авторизован")
                return@launch
            }

            val result = getUserDetailUseCase(token, userId)
            result.onSuccess { user ->
                _detailState.value = UserDetailState.Success(user)
            }.onFailure { exception ->
                val errorMessage = when (exception) {
                    is java.net.UnknownHostException -> "Нет соединения с интернетом"
                    is java.net.SocketTimeoutException -> "Таймаут соединения"
                    else -> "Ошибка загрузки данных"
                }
                _detailState.value = UserDetailState.Error(errorMessage)
            }
        }
    }
}
