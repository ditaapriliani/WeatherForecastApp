package com.example.weatherforecastapp.ui.state

import com.example.weatherforecastapp.data.model.DayForecast

/**
 * Sealed class untuk merepresentasikan berbagai state dari UI Cuaca.
 */
sealed class WeatherUiState {
    object Loading : WeatherUiState()
    data class Success(
        val cityName: String,
        val forecast: List<DayForecast>,
        val isRefreshing: Boolean = false
    ) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}
