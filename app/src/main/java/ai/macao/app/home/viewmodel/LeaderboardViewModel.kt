package ai.macao.app.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ai.macao.app.data.network.LeaderboardResponse
import ai.macao.app.data.network.LeaderboardTimeframe
import ai.macao.app.data.repository.LeaderboardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface LeaderboardUiState {
    object Loading : LeaderboardUiState
    data class Success(
        val data: LeaderboardResponse,
        val selectedTimeframe: LeaderboardTimeframe,
    ) : LeaderboardUiState
    data class Error(val message: String) : LeaderboardUiState
}

class LeaderboardViewModel(
    private val repository: LeaderboardRepository = LeaderboardRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<LeaderboardUiState>(LeaderboardUiState.Loading)
    val uiState: StateFlow<LeaderboardUiState> = _uiState.asStateFlow()

    private var currentTimeframe: LeaderboardTimeframe = LeaderboardTimeframe.Today
    private var currentLanguageCode: String? = null

    init {
        loadLeaderboard(LeaderboardTimeframe.Today)
    }

    fun loadLeaderboard(timeframe: LeaderboardTimeframe = currentTimeframe, languageCode: String? = currentLanguageCode) {
        currentTimeframe = timeframe
        currentLanguageCode = languageCode
        _uiState.value = LeaderboardUiState.Loading
        viewModelScope.launch {
            repository.getLeaderboard(timeframe, languageCode)
                .onSuccess { response ->
                    _uiState.value = LeaderboardUiState.Success(
                        data = response,
                        selectedTimeframe = timeframe
                    )
                }
                .onFailure { error ->
                    _uiState.value = LeaderboardUiState.Error(
                        error.localizedMessage ?: "Failed to load leaderboard."
                    )
                }
        }
    }

    fun setTimeframe(timeframe: LeaderboardTimeframe) {
        if (timeframe == currentTimeframe && _uiState.value is LeaderboardUiState.Success) return
        loadLeaderboard(timeframe, currentLanguageCode)
    }

    fun refresh() {
        viewModelScope.launch {
            repository.getLeaderboard(currentTimeframe, currentLanguageCode)
                .onSuccess { response ->
                    _uiState.value = LeaderboardUiState.Success(
                        data = response,
                        selectedTimeframe = currentTimeframe
                    )
                }
                .onFailure {
                    // Retain current view on soft refresh failure
                }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LeaderboardViewModel() as T
            }
        }
    }
}

