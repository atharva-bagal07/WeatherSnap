package com.example.weathersnap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // Weather snapshot — frozen at report creation time, never re-fetched
    val cityName: String,
    val latitude: Double,
    val longitude: Double,
    val temperature: Double,
    val condition: String,
    val conditionEmoji: String,
    val humidity: Int,
    val windSpeed: Double,
    val pressure: Double,
    val temperatureUnit: String,
    val windSpeedUnit: String,
    val pressureUnit: String,

    // Image file paths
    val originalImagePath: String,
    val compressedImagePath: String,

    // Image sizes in bytes
    val originalImageSize: Long,
    val compressedImageSize: Long,

    // User notes
    val notes: String,

    // Timestamp
    val savedAt: Long = System.currentTimeMillis()
)