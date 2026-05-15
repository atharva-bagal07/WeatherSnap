package com.example.weathersnap.data.remote.model

import com.google.gson.annotations.SerializedName

// ── Geocoding API ─────────────────────────────────────────────────────────────

data class GeocodingResponse(
    @SerializedName("results") val results: List<CityDto>?
)

data class CityDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("country") val country: String?,
    @SerializedName("admin1") val state: String?
)

// ── Weather API ───────────────────────────────────────────────────────────────

data class WeatherResponse(
    @SerializedName("current") val current: CurrentWeatherDto,
    @SerializedName("current_units") val units: CurrentUnitsDto
)

data class CurrentWeatherDto(
    @SerializedName("temperature_2m") val temperature: Double,
    @SerializedName("relative_humidity_2m") val humidity: Int,
    @SerializedName("wind_speed_10m") val windSpeed: Double,
    @SerializedName("surface_pressure") val pressure: Double,
    @SerializedName("weather_code") val weatherCode: Int
)

data class CurrentUnitsDto(
    @SerializedName("temperature_2m") val temperatureUnit: String,
    @SerializedName("wind_speed_10m") val windSpeedUnit: String,
    @SerializedName("surface_pressure") val pressureUnit: String
)