package com.example.weathersnap.ui.screens.createreport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathersnap.data.local.entity.ReportEntity
import com.example.weathersnap.data.repository.ReportRepository
import com.example.weathersnap.domain.model.WeatherInfo
import com.example.weathersnap.ui.screens.camera.CapturedImageResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreateReportUiState(
    val weather: WeatherInfo? = null,
    val capturedImage: CapturedImageResult? = null,
    val notes: String = "",
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CreateReportViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateReportUiState())
    val uiState: StateFlow<CreateReportUiState> = _uiState.asStateFlow()

    fun setWeather(weather: WeatherInfo) {
        _uiState.update { it.copy(weather = weather) }
    }

    fun onImageCaptured(result: CapturedImageResult) {
        _uiState.update { it.copy(capturedImage = result) }
    }

    fun onNotesChanged(notes: String) {
        _uiState.update { it.copy(notes = notes) }
    }

    fun saveReport() {
        val state = _uiState.value
        val weather = state.weather ?: return
        val image = state.capturedImage ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            try {
                reportRepository.saveReport(
                    ReportEntity(
                        cityName = weather.cityName,
                        latitude = weather.latitude,
                        longitude = weather.longitude,
                        temperature = weather.temperature,
                        condition = weather.condition,
                        conditionEmoji = weather.conditionEmoji,
                        humidity = weather.humidity,
                        windSpeed = weather.windSpeed,
                        pressure = weather.pressure,
                        temperatureUnit = weather.temperatureUnit,
                        windSpeedUnit = weather.windSpeedUnit,
                        pressureUnit = weather.pressureUnit,
                        originalImagePath = image.originalPath,
                        compressedImagePath = image.compressedPath,
                        originalImageSize = image.originalSize,
                        compressedImageSize = image.compressedSize,
                        notes = state.notes
                    )
                )
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, error = e.message) }
            }
        }
    }
}