package com.example.weatherapplication.util

import java.text.SimpleDateFormat
import java.util.*

object WeatherUtils {

    fun getWeatherEmoji(code: Int, isDay: Boolean): String {
        return when (code) {
            0 -> if (isDay) "☀️" else "🌙"      // Clear sky
            1, 2, 3 -> "⛅"                      // Partly cloudy
            45, 48 -> "🌫️"                      // Fog
            51, 53, 55 -> "🌦️"                  // Drizzle
            61, 63, 65 -> "🌧️"                  // Rain
            71, 73, 75 -> "❄️"                  // Snow
            80, 81, 82 -> "🌧️"                  // Rain showers
            95 -> "⛈️"                          // Thunderstorm
            else -> "🌡️"
        }
    }

    fun getWeatherDescription(code: Int): String {
        return when (code) {
            0 -> "Ясное небо"
            1, 2, 3 -> "Переменная облачность"
            45, 48 -> "Туман"
            51, 53, 55 -> "Морось"
            61, 63, 65 -> "Дождь"
            71, 73, 75 -> "Снег"
            80, 81, 82 -> "Ливень"
            95 -> "Гроза"
            else -> "Неизвестно"
        }
    }

    fun formatTemperature(temp: Double): String {
        return "${temp.toInt()}°C"
    }

    fun formatWindSpeed(speed: Double): String {
        return "${speed.toInt()} км/ч"
    }

    fun getDayOfWeek(dateString: String): String {
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = format.parse(dateString)
            val dayFormat = SimpleDateFormat("EEE", Locale("ru"))
            dayFormat.format(date)
        } catch (e: Exception) {
            dateString
        }
    }
}