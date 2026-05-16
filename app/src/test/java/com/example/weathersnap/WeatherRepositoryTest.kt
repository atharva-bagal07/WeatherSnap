package com.example.weathersnap

import com.example.weathersnap.data.remote.api.GeocodingApiService
import com.example.weathersnap.data.remote.api.WeatherApiService
import com.example.weathersnap.data.remote.model.*
import com.example.weathersnap.data.repository.WeatherRepository
import City
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.*

class WeatherRepositoryTest {

    private lateinit var geocodingApi: GeocodingApiService
    private lateinit var weatherApi: WeatherApiService
    private lateinit var repository: WeatherRepository

    @Before
    fun setup() {
        geocodingApi = mock()
        weatherApi = mock()
        repository = WeatherRepository(geocodingApi, weatherApi)
    }

    @Test
    fun `searchCities returns mapped cities on success`() = runTest {
        val dto = CityDto(
            id = 1L,
            name = "London",
            latitude = 51.5,
            longitude = -0.1,
            country = "United Kingdom",
            state = "England"
        )
        whenever(geocodingApi.searchCities(any(), any(), any(), any()))
            .thenReturn(GeocodingResponse(listOf(dto)))

        val result = repository.searchCities("London")

        assertTrue(result.isSuccess)
        val cities = result.getOrNull()!!
        assertEquals(1, cities.size)
        assertEquals("London", cities[0].name)
        assertEquals("London, United Kingdom", cities[0].displayName)
    }

    @Test
    fun `searchCities returns empty list when API returns null results`() = runTest {
        whenever(geocodingApi.searchCities(any(), any(), any(), any()))
            .thenReturn(GeocodingResponse(null))

        val result = repository.searchCities("xyz")

        assertTrue(result.isSuccess)
        assertEquals(0, result.getOrNull()!!.size)
    }

    @Test
    fun `searchCities uses cache on second call with same query`() = runTest {
        val dto = CityDto(1L, "Paris", 48.8, 2.3, "France", "")
        whenever(geocodingApi.searchCities(any(), any(), any(), any()))
            .thenReturn(GeocodingResponse(listOf(dto)))

        repository.searchCities("paris")
        repository.searchCities("paris") // second call — should use cache

        // API should only be called once
        verify(geocodingApi, times(1)).searchCities(any(), any(), any(), any())
    }

    @Test
    fun `searchCities returns failure on network error`() = runTest {
        whenever(geocodingApi.searchCities(any(), any(), any(), any()))
            .thenThrow(RuntimeException("Network error"))

        val result = repository.searchCities("London")

        assertTrue(result.isFailure)
    }

    @Test
    fun `getWeather returns mapped WeatherInfo on success`() = runTest {
        val city = City(1L, "Mumbai", 19.07, 72.87, "India", "")
        whenever(
            weatherApi.getCurrentWeather(any(), any(), any(), any(), any())
        ).thenReturn(
            WeatherResponse(
                current = CurrentWeatherDto(
                    temperature = 32.0,
                    humidity = 70,
                    windSpeed = 15.0,
                    pressure = 1008.0,
                    weatherCode = 1
                ),
                units = CurrentUnitsDto(
                    temperatureUnit = "°C",
                    windSpeedUnit = "km/h",
                    pressureUnit = "hPa"
                )
            )
        )

        val result = repository.getWeather(city)

        assertTrue(result.isSuccess)
        val weather = result.getOrNull()!!
        assertEquals("Mumbai, India", weather.cityName)
        assertEquals(32.0, weather.temperature, 0.001)
        assertEquals(70, weather.humidity)
        assertEquals("Mainly Clear", weather.condition)
    }

    @Test
    fun `getWeather returns failure on network error`() = runTest {
        val city = City(1L, "Mumbai", 19.07, 72.87, "India", "")
        whenever(weatherApi.getCurrentWeather(any(), any(), any(), any(), any()))
            .thenThrow(RuntimeException("Timeout"))

        val result = repository.getWeather(city)

        assertTrue(result.isFailure)
    }
}