package com.example.weatherapplication.model

import com.google.gson.annotations.SerializedName

data class DailyWeather(
    @SerializedName("time")
    val time: List<String> = emptyList(),

    @SerializedName("temperature_2m_max")
    val temperatureMax: List<Double?> = emptyList(),

    @SerializedName("temperature_2m_min")
    val temperatureMin: List<Double?> = emptyList(),

    @SerializedName("weathercode")
    val weatherCode: List<Int?> = emptyList(),

    @SerializedName("wind_speed_10m_max")
    val windSpeedMax: List<Double?> = emptyList()
) {
    fun getSafeMax(index: Int): Double {
        return temperatureMax.getOrNull(index) ?: 0.0
    }

    fun getSafeMin(index: Int): Double {
        return temperatureMin.getOrNull(index) ?: 0.0
    }

    fun getSafeWeatherCode(index: Int): Int {
        return weatherCode.getOrNull(index) ?: 0
    }

    val daysCount: Int
        get() = time.size
}
