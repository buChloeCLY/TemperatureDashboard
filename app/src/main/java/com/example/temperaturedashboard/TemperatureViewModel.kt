package com.example.temperaturedashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.temperaturedashboard.models.TemperatureReading
import com.example.temperaturedashboard.models.TemperatureStatistics
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

// Manages temperature data simulation and UI state
class TemperatureViewModel : ViewModel() {
    // MutableStateFlow to hold temperature readings (last 20 readings)
    private val _temperatureReadings = MutableStateFlow<List<TemperatureReading>>(emptyList())
    // Public read-only StateFlow for UI observation
    val temperatureReadings: StateFlow<List<TemperatureReading>> = _temperatureReadings.asStateFlow()
    // StateFlow for data generation status
    private val _isGeneratingData = MutableStateFlow(false)
    val isGeneratingData: StateFlow<Boolean> = _isGeneratingData.asStateFlow()
    // Control job for data generation
    private var dataGenerationJob: Job? = null

    // Start generating simulated temperature data
    fun startTemperatureUpdates() {
        if (_isGeneratingData.value) return

        _isGeneratingData.value = true
        dataGenerationJob = viewModelScope.launch {
            while (_isGeneratingData.value) {
                // Generate random temperature between 65°F and 85°F
                val newTemperature = Random.nextFloat() * 20 + 65
                // Create new reading with current timestamp
                val newReading = TemperatureReading(value = newTemperature)
                // Update StateFlow with new reading (last 20)
                _temperatureReadings.update { currentReadings ->
                    (currentReadings + newReading).takeLast(20)
                }
                delay(2000L)
            }
        }
    }

    // Stop generating temperature data

    fun stopTemperatureUpdates() {
        _isGeneratingData.value = false
        dataGenerationJob?.cancel()
        dataGenerationJob = null
    }

    // Toggle between pause and resume data generation

    fun toggleDataGeneration() {
        if (_isGeneratingData.value) {
            stopTemperatureUpdates()
        } else {
            startTemperatureUpdates()
        }
    }

    // Reset all temperature data to empty state
    fun resetData() {
        stopTemperatureUpdates()
        _temperatureReadings.value = emptyList()
    }

    //  Get current temperature statistics from readings
    fun getStatistics(): TemperatureStatistics {
        val readings = _temperatureReadings.value
        return if (readings.isEmpty()) {
            TemperatureStatistics()
        } else {
            TemperatureStatistics(
                current = readings.last().value,
                average = readings.map { it.value }.average().toFloat(),
                min = readings.minOf { it.value },
                max = readings.maxOf { it.value }
            )
        }
    }

    // Clean up coroutines when ViewModel is destroyed
    override fun onCleared() {
        super.onCleared()
        stopTemperatureUpdates()
    }
}