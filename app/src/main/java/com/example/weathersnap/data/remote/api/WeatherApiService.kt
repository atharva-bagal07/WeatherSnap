package com.example.weathersnap.data.remote.api

import com.example.weathersnap.data.remote.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = CURRENT_PARAMS,
        @Query("wind_speed_unit") windSpeedUnit: String = "kmh",
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse

    companion object {
        const val CURRENT_PARAMS =
            "temperature_2m," +
                    "relative_humidity_2m," +
                    "wind_speed_10m," +
                    "surface_pressure," +
                    "weather_code"
    }
}