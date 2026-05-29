package com.example.weatherapplication.model

data class CityWeatherItem(
    val cityInfo: CityInfo,
    var weatherResponse: WeatherResponse? = null,
    var isLoading: Boolean = true,
    var errorMessage: String? = null
) {
    val hasError: Boolean
        get() = !errorMessage.isNullOrEmpty()

    fun updateWeatherResponse(response: WeatherResponse) {
        this.weatherResponse = response
        this.isLoading = false
    }

    fun updateError(message: String) {
        this.errorMessage = message
        this.isLoading = false
    }
}
