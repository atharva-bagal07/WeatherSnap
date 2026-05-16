package com.example.weathersnap

import City
import com.example.weathersnap.data.repository.WeatherRepository
import com.example.weathersnap.domain.model.WeatherInfo
import com.example.weathersnap.ui.screens.weather.WeatherState
import com.example.weathersnap.ui.screens.weather.WeatherViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private lateinit var repository: WeatherRepository
    private lateinit var viewModel: WeatherViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock()
        viewModel = WeatherViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Idle`() {
        val state = viewModel.uiState.value
        assertEquals("", state.searchQuery)
        assertTrue(state.weatherState is WeatherState.Idle)
        assertFalse(state.showSuggestions)
    }

    @Test
    fun `onSearchQueryChanged updates query`() {
        viewModel.onSearchQueryChanged("London")
        assertEquals("London", viewModel.uiState.value.searchQuery)
    }

    @Test
    fun `onSearchQueryChanged with short query clears suggestions`() {
        viewModel.onSearchQueryChanged("Lo")
        assertFalse(viewModel.uiState.value.showSuggestions)
        assertTrue(viewModel.uiState.value.suggestions.isEmpty())
    }

    @Test
    fun `onCitySelected sets loading state then success`() = runTest {
        val city = City(1L, "London", 51.5, -0.1, "United Kingdom", "")
        val weather = WeatherInfo(
            cityName = "London, United Kingdom",
            latitude = 51.5,
            longitude = -0.1,
            temperature = 8.0,
            condition = "Overcast",
            conditionEmoji = "☁️",
            humidity = 67,
            windSpeed = 9.0,
            pressure = 1004.0,
            temperatureUnit = "°C",
            windSpeedUnit = "km/h",
            pressureUnit = "hPa"
        )
        whenever(repository.getWeather(city)).thenReturn(Result.success(weather))

        viewModel.onCitySelected(city)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.weatherState is WeatherState.Success)
        assertEquals(weather, (state.weatherState as WeatherState.Success).weather)
    }

    @Test
    fun `onCitySelected sets error state on failure`() = runTest {
        val city = City(1L, "London", 51.5, -0.1, "United Kingdom", "")
        whenever(repository.getWeather(city))
            .thenReturn(Result.failure(RuntimeException("Network error")))

        viewModel.onCitySelected(city)
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.weatherState is WeatherState.Error)
        assertEquals("Network error", (state.weatherState as WeatherState.Error).message)
    }

    @Test
    fun `selectedWeather is updated after successful fetch`() = runTest {
        val city = City(1L, "London", 51.5, -0.1, "United Kingdom", "")
        val weather = WeatherInfo(
            cityName = "London, United Kingdom", latitude = 51.5, longitude = -0.1,
            temperature = 8.0, condition = "Overcast", conditionEmoji = "☁️",
            humidity = 67, windSpeed = 9.0, pressure = 1004.0,
            temperatureUnit = "°C", windSpeedUnit = "km/h", pressureUnit = "hPa"
        )
        whenever(repository.getWeather(city)).thenReturn(Result.success(weather))

        viewModel.onCitySelected(city)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(weather, viewModel.selectedWeather.value)
    }
}