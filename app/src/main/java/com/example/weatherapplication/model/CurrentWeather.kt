package com.example.weatherapplication.model

import com.google.gson.annotations.SerializedName

data class CurrentWeather(
    @SerializedName("temperature")
    val temperature: Double = 0.0,

    @SerializedName("windspeed")
    val windSpeed: Double = 0.0,

    @SerializedName("winddirection")
    val windDirection: Double = 0.0,

    @SerializedName("weathercode")
    val weatherCode: Int = 0,

    @SerializedName("is_day")
    private val isDayInt: Int = 1,

    @SerializedName("time")
    val time: String = ""
) {
    val isDay: Boolean
        get() = isDayInt == 1
}
