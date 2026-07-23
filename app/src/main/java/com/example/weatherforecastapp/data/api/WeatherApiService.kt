package com.example.weatherforecastapp.data.api

import com.example.weatherforecastapp.data.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Interface Retrofit untuk mendefinisikan endpoint API Open-Meteo.
 */
interface WeatherApiService {
    @GET("v1/forecast")
    suspend fun getWeatherForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily") daily: String = "temperature_2m_max,temperature_2m_min,precipitation_sum,precipitation_probability_max",
        @Query("hourly") hourly: String = "temperature_2m,relative_humidity_2m",
        @Query("timezone") timezone: String = "Asia/Bangkok",
        @Query("forecast_days") forecastDays: Int = 7
    ): WeatherResponse

    @GET("https://geocoding-api.open-meteo.com/v1/search")
    suspend fun searchCity(
        @Query("name") name: String,
        @Query("count") count: Int = 1,
        @Query("language") language: String = "id"
    ): com.example.weatherforecastapp.data.model.GeocodingResponse
}
