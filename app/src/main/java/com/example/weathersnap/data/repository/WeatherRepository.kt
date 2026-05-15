package com.example.weathersnap.data.repository

import City
import com.example.weathersnap.data.remote.api.GeocodingApiService
import com.example.weathersnap.data.remote.api.WeatherApiService
import com.example.weathersnap.domain.model.WeatherInfo
import com.example.weathersnap.domain.model.weatherCodeToCondition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val geocodingApi: GeocodingApiService,
    private val weatherApi: WeatherApiService
) {
    // In-memory cache: query → results
    // Same query won't hit the network twice
    private val cityCache = mutableMapOf<String, List<City>>()

    suspend fun searchCities(query: String): Result<List<City>> =
        withContext(Dispatchers.IO) {
            val key = query.trim().lowercase()

            cityCache[key]?.let { return@withContext Result.success(it) }

            runCatching {
                val response = geocodingApi.searchCities(query)
                val cities = response.results?.map { dto ->
                    City(
                        id = dto.id,
                        name = dto.name,
                        latitude = dto.latitude,
                        longitude = dto.longitude,
                        country = dto.country ?: "",
                        state = dto.state ?: ""
                    )
                } ?: emptyList()

                cityCache[key] = cities
                cities
            }
        }

    suspend fun getWeather(city: City): Result<WeatherInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = weatherApi.getCurrentWeather(
                    latitude = city.latitude,
                    longitude = city.longitude
                )
                val current = response.current
                val units = response.units
                val (condition, emoji) = weatherCodeToCondition(current.weatherCode)

                WeatherInfo(
                    cityName = city.displayName,
                    latitude = city.latitude,
                    longitude = city.longitude,
                    temperature = current.temperature,
                    condition = condition,
                    conditionEmoji = emoji,
                    humidity = current.humidity,
                    windSpeed = current.windSpeed,
                    pressure = current.pressure,
                    temperatureUnit = "°C",
                    windSpeedUnit = units.windSpeedUnit,
                    pressureUnit = units.pressureUnit
                )
            }
        }
}