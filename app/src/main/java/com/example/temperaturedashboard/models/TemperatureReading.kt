package com.example.temperaturedashboard.models

import java.util.Date

// Data class representing a single temperature reading
data class TemperatureReading(
    val value: Float,
    val timestamp: Date = Date()
)

// Data class for temperature statistics
data class TemperatureStatistics(
    val current: Float = 0f, // Most recent temperature reading
    val average: Float = 0f, //Average of all stored readings
    val min: Float = 0f, // Minimum temperature in the stored readings
    val max: Float = 0f // Maximum temperature in the stored readings
)