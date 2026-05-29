package com.example.weatherapplication.model

import com.google.gson.annotations.SerializedName

data class WeatherResponse(
    @SerializedName("latitude")
    val latitude: Double = 0.0,

    @SerializedName("longitude")
    val longitude: Double = 0.0,

    @SerializedName("timezone")
    val timezone: String = "",

    @SerializedName("current_weather")
    val currentWeather: CurrentWeather? = null,

    @SerializedName("daily")
    val daily: DailyWeather? = null
)
