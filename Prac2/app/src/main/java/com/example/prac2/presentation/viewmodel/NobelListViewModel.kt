package com.example.prac2.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.prac2.domain.usecase.GetNobelPrizesUseCase
import com.example.prac2.domain.usecase.ToggleFavoritePrizeUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface NobelListState {
    data object Loading : NobelListState
    data class Success(val prizes: List<NobelPrizeUiModel>) : NobelListState
    data class Error(val message: String) : NobelListState
}

sealed interface FavoriteEvent {
    data class Success(val message: String) : FavoriteEvent
    data class Error(val message: String) : FavoriteEvent
}

data class NobelPrizeUiModel(
    val id: String,
    val year: String,
    val categoryDisplayName: String,
    val laureates: List<LaureateUiModel>,
    val isFavorite: Boolean
)

data class LaureateUiModel(
    val id: String,
    val fullName: String,
    val motivation: String?
)

class NobelListViewModel(
    private val getNobelPrizesUseCase: GetNobelPrizesUseCase,
    private val toggleFavoritePrizeUseCase: ToggleFavoritePrizeUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<NobelListState>(NobelListState.Loading)
    val state: StateFlow<NobelListState> = _state.asStateFlow()

    private val _favoriteEvent = MutableSharedFlow<FavoriteEvent>()
    val favoriteEvent = _favoriteEvent.asSharedFlow()

    init {
        loadNobelPrizes()
    }

    fun loadNobelPrizes() {
        viewModelScope.launch {
            _state.value = NobelListState.Loading

            getNobelPrizesUseCase()
                .onSuccess { prizes ->
                    val uiModels = prizes.map { prize ->
                        NobelPrizeUiModel(
                            id = prize.id,
                            year = prize.year,
                            categoryDisplayName = prize.category.displayName,
                            laureates = prize.laureates.map { laureate ->
                                LaureateUiModel(
                                    id = laureate.id,
                                    fullName = laureate.name,
                                    motivation = laureate.motivation
                                )
                            },
                            isFavorite = prize.isFavorite
                        )
                    }
                    _state.value = NobelListState.Success(uiModels)
                }
                .onFailure { exception ->
                    Log.e("NobelListViewModel", "Error loading prizes", exception)
                    _state.value = NobelListState.Error(
                        exception.message ?: "Unknown error occurred"
                    )
                }
        }
    }

    fun toggleFavorite(prizeId: String, isFavorite: Boolean) {
        viewModelScope.launch {
            val action = if (isFavorite) "удалении из избранного" else "добавлении в избранное"
            Log.d("NobelListViewModel", "Toggle favorite: prizeId=$prizeId, isFavorite=$isFavorite")

            toggleFavoritePrizeUseCase(prizeId, isFavorite)
                .onSuccess {
                    val message = if (isFavorite) "Удалено из избранного" else "Добавлено в избранное"
                    Log.d("NobelListViewModel", "Success: $message")
                    _favoriteEvent.emit(FavoriteEvent.Success(message))

                    // Обновляем состояние локально без перезагрузки
                    val currentState = _state.value
                    if (currentState is NobelListState.Success) {
                        val updatedPrizes = currentState.prizes.map { prize ->
                            if (prize.id == prizeId) {
                                prize.copy(isFavorite = !isFavorite)
                            } else {
                                prize
                            }
                        }
                        _state.value = NobelListState.Success(updatedPrizes)
                    }
                }
                .onFailure { exception ->
                    val errorMsg = "Ошибка при $action: ${exception.message}"
                    Log.e("NobelListViewModel", errorMsg, exception)
                    _favoriteEvent.emit(FavoriteEvent.Error(errorMsg))
                }
        }
    }
}

class NobelListViewModelFactory(
    private val getNobelPrizesUseCase: GetNobelPrizesUseCase,
    private val toggleFavoritePrizeUseCase: ToggleFavoritePrizeUseCase
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return NobelListViewModel(getNobelPrizesUseCase, toggleFavoritePrizeUseCase) as T
    }
}
