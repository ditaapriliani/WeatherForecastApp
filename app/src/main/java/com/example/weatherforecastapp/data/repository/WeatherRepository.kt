package com.example.weatherforecastapp.data.repository

import com.example.weatherforecastapp.data.api.WeatherApiService
import com.example.weatherforecastapp.data.model.DayForecast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository untuk menangani pengambilan data cuaca dari API dan transformasinya.
 */
class WeatherRepository(private val apiService: WeatherApiService) {

    /**
     * Mencari koordinat berdasarkan nama kota.
     */
    suspend fun searchCity(name: String) = withContext(Dispatchers.IO) {
        apiService.searchCity(name)
    }

    /**
     * Mengambil prakiraan cuaca dan mengubahnya menjadi format yang ramah UI.
     */
    suspend fun get7DayForecast(lat: Double, lon: Double): List<DayForecast> = withContext(Dispatchers.IO) {
        val response = apiService.getWeatherForecast(latitude = lat, longitude = lon)
        val daily = response.daily

        // Transformasi array paralel dari API menjadi List<DayForecast>
        daily.time.indices.map { index ->
            DayForecast(
                date = daily.time[index],
                temperatureMax = daily.temperatureMax[index],
                temperatureMin = daily.temperatureMin[index],
                precipitationSum = daily.precipitationSum[index],
                precipitationProbability = daily.precipitationProbabilityMax[index]
            )
        }
    }
}
