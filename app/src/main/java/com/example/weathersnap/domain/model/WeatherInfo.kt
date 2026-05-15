package com.example.weathersnap.domain.model

data class WeatherInfo(
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val temperature: Double,
    val condition: String,
    val conditionEmoji: String,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Double,
    val temperatureUnit: String = "°C",
    val windSpeedUnit: String = "km/h",
    val pressureUnit: String = "hPa"
)