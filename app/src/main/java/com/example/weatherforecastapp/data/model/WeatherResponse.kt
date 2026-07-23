package com.example.weatherforecastapp.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data class untuk memetakan response JSON utama dari Open-Meteo API.
 */
data class WeatherResponse(
    @SerializedName("daily")
    val daily: DailyWeather,
    @SerializedName("hourly")
    val hourly: HourlyWeather?
)

/**
 * Data class untuk memetakan objek 'daily' dari response API.
 */
data class DailyWeather(
    @SerializedName("time")
    val time: List<String>,
    @SerializedName("temperature_2m_max")
    val temperatureMax: List<Double>,
    @SerializedName("temperature_2m_min")
    val temperatureMin: List<Double>,
    @SerializedName("precipitation_sum")
    val precipitationSum: List<Double>,
    @SerializedName("precipitation_probability_max")
    val precipitationProbabilityMax: List<Int>
)

/**
 * Data class untuk memetakan objek 'hourly' dari response API.
 */
data class HourlyWeather(
    @SerializedName("time")
    val time: List<String>,
    @SerializedName("temperature_2m")
    val temperature2m: List<Double>,
    @SerializedName("relative_humidity_2m")
    val relativeHumidity2m: List<Int>
)

/**
 * Data class UI-friendly yang merepresentasikan prakiraan cuaca per hari.
 */
data class DayForecast(
    val date: String,
    val temperatureMax: Double,
    val temperatureMin: Double,
    val precipitationSum: Double,
    val precipitationProbability: Int
)
