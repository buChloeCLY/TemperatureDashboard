package com.example.temperaturedashboard.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.temperaturedashboard.TemperatureViewModel
import com.example.temperaturedashboard.models.TemperatureReading
import java.text.SimpleDateFormat
import java.util.Locale

// Main temperature dashboard screen
@Composable
fun TemperatureScreen(
    viewModel: TemperatureViewModel = viewModel()
) { // Collect temperature readings from StateFlow
    val temperatureReadings by viewModel.temperatureReadings.collectAsState()
    val isGeneratingData by viewModel.isGeneratingData.collectAsState()
    val statistics = viewModel.getStatistics()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        // Header
        Text(
            text = "Temperature Dashboard",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp, bottom = 20.dp)
                .wrapContentWidth(Alignment.CenterHorizontally)
        )

        // Control Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pause/Resume Button
            Button(
                onClick = { viewModel.toggleDataGeneration() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isGeneratingData) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.secondary
                )
            ) {
                Text(
                    text = if (isGeneratingData) "Pause" else "Resume",
                    fontWeight = FontWeight.Bold
                )
            }

            // Reset Button
            Button(
                onClick = { viewModel.resetData() },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(
                    text = "Reset",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Status indicator
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (isGeneratingData) "Generating data every 2 seconds"
                else "Paused",
                style = MaterialTheme.typography.bodySmall,
                color = if (isGeneratingData) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Current, Average, Min, Max Temperature Statistics
        TemperatureStatisticsCard(statistics = statistics)

        Spacer(modifier = Modifier.height(16.dp))

        // Simple Chart using Canvas
        Text(
            text = "Temperature Trend",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        TemperatureChartVersion2(temperatures = temperatureReadings.map { it.value })

        Spacer(modifier = Modifier.height(16.dp))

        // List of readings
        Text(
            text = "Recent Readings",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        ReadingList(temperatureReadings = temperatureReadings)
    }
}

// Displays temperature statistics
@Composable
fun TemperatureStatisticsCard(statistics: com.example.temperaturedashboard.models.TemperatureStatistics) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Temperature Statistics",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(
                    label = "Current",
                    value = formatTemperature(statistics.current),
                    isHighlighted = true
                )
                StatItem(
                    label = "Average",
                    value = formatTemperature(statistics.average)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(
                    label = "Minimum",
                    value = formatTemperature(statistics.min)
                )
                StatItem(
                    label = "Maximum",
                    value = formatTemperature(statistics.max)
                )
            }
        }
    }
}

// Format temperature
private fun formatTemperature(temp: Float): String {
    return if (temp == 0f) "0.0°F" else "${String.format("%.1f", temp)}°F"
}

// Single statistic display item
@Composable
fun StatItem(label: String, value: String, isHighlighted: Boolean = false) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = if (isHighlighted) MaterialTheme.typography.headlineSmall
            else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

// Temperature chart
@Composable
fun TemperatureChartVersion2(temperatures: List<Float>) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant

    if (temperatures.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(surfaceVariantColor)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No temperature data available\nClick 'Resume' to start",
                color = onSurfaceVariantColor,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .background(surfaceVariantColor)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Temperature scale labels
            Column(
                modifier = Modifier.width(50.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("85°F", style = MaterialTheme.typography.bodySmall, color = onSurfaceVariantColor)
                Text("75°F", style = MaterialTheme.typography.bodySmall, color = onSurfaceVariantColor)
                Text("65°F", style = MaterialTheme.typography.bodySmall, color = onSurfaceVariantColor)
            }

            // Chart canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(200.dp)
                    .padding(start = 8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val chartHeight = size.height
                    val chartWidth = size.width
                    val maxTemp = 85f
                    val minTemp = 65f
                    val tempRange = maxTemp - minTemp

                    // Draw background grid
                    for (i in 0..2) {
                        val y = (chartHeight * i / 2)
                        drawLine(
                            color = Color.Gray.copy(alpha = 0.2f),
                            start = Offset(0f, y),
                            end = Offset(chartWidth, y),
                            strokeWidth = 1f
                        )
                    }

                    // Calculate points for temperature line
                    val points = temperatures.mapIndexed { index, temp ->
                        val x = (chartWidth / (temperatures.size - 1).coerceAtLeast(1)) * index
                        val y = chartHeight - ((temp - minTemp) / tempRange) * chartHeight
                        Offset(x, y)
                    }

                    // Draw temperature line
                    if (points.size > 1) {
                        for (i in 0 until points.size - 1) {
                            drawLine(
                                color = primaryColor,
                                start = points[i],
                                end = points[i + 1],
                                strokeWidth = 3f
                            )
                        }
                    }

                    // Draw data points
                    points.forEach { point ->
                        drawCircle(
                            color = secondaryColor,
                            radius = 4f,
                            center = point
                        )
                    }
                }
            }
        }
    }
}

// List of temperature readings with timestamps
@Composable
fun ReadingList(temperatureReadings: List<TemperatureReading>) {
    if (temperatureReadings.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No temperature readings available\nClick 'Resume' to start data generation",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.height(200.dp)
        ) {
            // Display readings in reverse order (newest first)
            items(temperatureReadings.reversed()) { reading ->
                TemperatureReadingItem(reading = reading)
            }
        }
    }
}

// Single temperature reading item in the list
@Composable
fun TemperatureReadingItem(reading: TemperatureReading) {
    val dateFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = dateFormat.format(reading.timestamp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )
        Text(
            text = "${String.format("%.1f", reading.value)}°F",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewTemperatureScreen() {
    MaterialTheme {
        TemperatureScreen()
    }
}