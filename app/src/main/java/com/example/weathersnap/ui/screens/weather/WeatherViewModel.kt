package com.example.weathersnap.ui.screens.weather

import City
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathersnap.data.repository.WeatherRepository
import com.example.weathersnap.domain.model.WeatherInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── UI States ─────────────────────────────────────────────────────────────────

sealed interface WeatherState {
    object Idle : WeatherState
    object Loading : WeatherState
    object Empty : WeatherState
    data class Success(val weather: WeatherInfo) : WeatherState
    data class Error(val message: String) : WeatherState
}

data class WeatherUiState(
    val searchQuery: String = "",
    val suggestions: List<City> = emptyList(),
    val showSuggestions: Boolean = false,
    val suggestionsLoading: Boolean = false,
    val weatherState: WeatherState = WeatherState.Idle
)

// ── ViewModel ─────────────────────────────────────────────────────────────────

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val repository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    // Shared weather snapshot — accessed by CreateReportViewModel
    private val _selectedWeather = MutableStateFlow<WeatherInfo?>(null)
    val selectedWeather: StateFlow<WeatherInfo?> = _selectedWeather.asStateFlow()

    private var suggestionJob: Job? = null

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, showSuggestions = false) }

        suggestionJob?.cancel()

        if (query.trim().length > 2) {
            suggestionJob = viewModelScope.launch {
                delay(400) // debounce — wait for user to stop typing
                fetchSuggestions(query)
            }
        } else {
            _uiState.update {
                it.copy(suggestions = emptyList(), suggestionsLoading = false)
            }
        }
    }

    private fun fetchSuggestions(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(suggestionsLoading = true) }
            repository.searchCities(query).fold(
                onSuccess = { cities ->
                    _uiState.update {
                        it.copy(
                            suggestions = cities,
                            showSuggestions = cities.isNotEmpty(),
                            suggestionsLoading = false
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            suggestionsLoading = false,
                            showSuggestions = false
                        )
                    }
                }
            )
        }
    }

    fun onCitySelected(city: City) {
        _uiState.update {
            it.copy(
                searchQuery = city.displayName,
                showSuggestions = false,
                suggestions = emptyList(),
                weatherState = WeatherState.Loading
            )
        }
        fetchWeather(city)
    }

    private fun fetchWeather(city: City) {
        viewModelScope.launch {
            repository.getWeather(city).fold(
                onSuccess = { weather ->
                    _selectedWeather.value = weather
                    _uiState.update {
                        it.copy(weatherState = WeatherState.Success(weather))
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            weatherState = WeatherState.Error(
                                error.message ?: "Something went wrong"
                            )
                        )
                    }
                }
            )
        }
    }

    fun dismissSuggestions() {
        _uiState.update { it.copy(showSuggestions = false) }
    }
}