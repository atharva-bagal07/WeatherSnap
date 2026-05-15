package com.example.weathersnap.ui.screens.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathersnap.data.local.entity.ReportEntity
import com.example.weathersnap.data.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SavedReportsUiState(
    val reports: List<ReportEntity> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class SavedReportsViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedReportsUiState())
    val uiState: StateFlow<SavedReportsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            reportRepository.getAllReports().collect { reports ->
                _uiState.update { it.copy(reports = reports, isLoading = false) }
            }
        }
    }

    fun deleteReport(id: Long) {
        viewModelScope.launch {
            reportRepository.deleteReport(id)
        }
    }
}