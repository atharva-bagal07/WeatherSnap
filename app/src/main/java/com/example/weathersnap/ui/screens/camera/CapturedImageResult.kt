package com.example.weathersnap.ui.screens.camera

data class CapturedImageResult(
    val originalPath: String,
    val compressedPath: String,
    val originalSize: Long,
    val compressedSize: Long
)