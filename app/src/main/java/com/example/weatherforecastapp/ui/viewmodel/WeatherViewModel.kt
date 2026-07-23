package com.example.weatherforecastapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.weatherforecastapp.data.api.RetrofitInstance
import com.example.weatherforecastapp.data.repository.WeatherRepository
import com.example.weatherforecastapp.ui.state.WeatherUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel untuk mengelola data cuaca dan state UI.
 */
class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var currentCity = "Kota Malang, Jawa Timur"
    private var currentLat = -7.96
    private var currentLon = 112.625

    init {
        fetchWeather(currentCity, currentLat, currentLon)
    }

    /**
     * Mencari kota dan mengambil data cuacanya.
     */
    fun searchCity(cityName: String) {
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            try {
                val geocodingResponse = repository.searchCity(cityName)
                val result = geocodingResponse.results?.firstOrNull()
                if (result != null) {
                    currentCity = if (result.admin1 != null) "${result.name}, ${result.admin1}" else result.name
                    currentLat = result.latitude
                    currentLon = result.longitude
                    fetchWeather(currentCity, currentLat, currentLon)
                } else {
                    _uiState.value = WeatherUiState.Error("Kota '$cityName' tidak ditemukan")
                }
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(
                    e.localizedMessage ?: "Gagal mencari kota"
                )
            }
        }
    }

    /**
     * Mengambil data cuaca dari repository.
     */
    fun fetchWeather(cityName: String = currentCity, lat: Double = currentLat, lon: Double = currentLon, isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                val currentState = _uiState.value
                if (currentState is WeatherUiState.Success) {
                    _uiState.value = currentState.copy(isRefreshing = true)
                }
            } else {
                _uiState.value = WeatherUiState.Loading
            }

            try {
                val forecast = repository.get7DayForecast(lat, lon)
                _uiState.value = WeatherUiState.Success(cityName, forecast, false)
            } catch (e: Exception) {
                _uiState.value = WeatherUiState.Error(
                    e.localizedMessage ?: "Terjadi kesalahan saat mengambil data cuaca"
                )
            }
        }
    }

    fun refresh() {
        fetchWeather(isRefresh = true)
    }

    companion object {
        /**
         * Factory untuk membuat instance WeatherViewModel dengan dependency.
         */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repository = WeatherRepository(RetrofitInstance.api)
                WeatherViewModel(repository)
            }
        }
    }
}
