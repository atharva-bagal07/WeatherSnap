package com.example.weathersnap

import com.example.weathersnap.data.repository.ReportRepository
import com.example.weathersnap.domain.model.WeatherInfo
import com.example.weathersnap.ui.screens.camera.CapturedImageResult
import com.example.weathersnap.ui.screens.createreport.CreateReportViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*

@OptIn(ExperimentalCoroutinesApi::class)
class CreateReportViewModelTest {

    private lateinit var repository: ReportRepository
    private lateinit var viewModel: CreateReportViewModel
    private val testDispatcher = StandardTestDispatcher()

    private val testWeather = WeatherInfo(
        cityName = "Pune, India", latitude = 18.5, longitude = 73.8,
        temperature = 30.0, condition = "Partly Cloudy", conditionEmoji = "⛅",
        humidity = 51, windSpeed = 13.7, pressure = 945.0,
        temperatureUnit = "°C", windSpeedUnit = "km/h", pressureUnit = "hPa"
    )

    private val testImage = CapturedImageResult(
        originalPath = "/data/original.jpg",
        compressedPath = "/data/compressed.jpg",
        originalSize = 4000L,
        compressedSize = 700L
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock()
        viewModel = CreateReportViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is empty`() {
        val state = viewModel.uiState.value
        assertNull(state.weather)
        assertNull(state.capturedImage)
        assertEquals("", state.notes)
        assertFalse(state.isSaving)
        assertFalse(state.isSaved)
    }

    @Test
    fun `setWeather updates weather in state`() {
        viewModel.setWeather(testWeather)
        assertEquals(testWeather, viewModel.uiState.value.weather)
    }

    @Test
    fun `onImageCaptured updates capturedImage in state`() {
        viewModel.onImageCaptured(testImage)
        assertEquals(testImage, viewModel.uiState.value.capturedImage)
    }

    @Test
    fun `onNotesChanged updates notes`() {
        viewModel.onNotesChanged("test notes")
        assertEquals("test notes", viewModel.uiState.value.notes)
    }

    @Test
    fun `saveReport does nothing when weather is null`() = runTest {
        viewModel.onImageCaptured(testImage)
        viewModel.saveReport()
        testDispatcher.scheduler.advanceUntilIdle()

        verify(repository, never()).saveReport(any())
        assertFalse(viewModel.uiState.value.isSaved)
    }

    @Test
    fun `saveReport does nothing when image is null`() = runTest {
        viewModel.setWeather(testWeather)
        viewModel.saveReport()
        testDispatcher.scheduler.advanceUntilIdle()

        verify(repository, never()).saveReport(any())
        assertFalse(viewModel.uiState.value.isSaved)
    }

    @Test
    fun `saveReport sets isSaved true on success`() = runTest {
        whenever(repository.saveReport(any())).thenReturn(1L)
        viewModel.setWeather(testWeather)
        viewModel.onImageCaptured(testImage)
        viewModel.saveReport()
        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSaved)
        assertFalse(viewModel.uiState.value.isSaving)
    }

    @Test
    fun `saveReport sets error on failure`() = runTest {
        whenever(repository.saveReport(any())).thenThrow(RuntimeException("DB error"))
        viewModel.setWeather(testWeather)
        viewModel.onImageCaptured(testImage)
        viewModel.saveReport()
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSaved)
        assertEquals("DB error", viewModel.uiState.value.error)
    }

    @Test
    fun `saveReport cannot be called twice`() = runTest {
        whenever(repository.saveReport(any())).thenReturn(1L)
        viewModel.setWeather(testWeather)
        viewModel.onImageCaptured(testImage)

        // First save
        viewModel.saveReport()
        testDispatcher.scheduler.advanceUntilIdle()

        // Second call after first completes — isSaved is true so should be blocked
        viewModel.saveReport()
        testDispatcher.scheduler.advanceUntilIdle()

        verify(repository, times(1)).saveReport(any())
    }
}