package com.example.weatherapplication.model


import com.google.gson.annotations.SerializedName

data class CityInfo(
    @SerializedName("name")
    val name: String = "",

    @SerializedName("latitude")
    val latitude: Double = 0.0,

    @SerializedName("longitude")
    val longitude: Double = 0.0,

    @SerializedName("country")
    val country: String = "",

    @SerializedName("population")
    val population: Long = 0L
) {
    override fun toString(): String {
        return "$name ($country) [$latitude, $longitude]"
    }
}