package com.example.weatherapplication.api


import com.example.weatherapplication.model.CityInfo
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface ApiNinjasService {

    @GET("v1/city")
    fun getCityCoordinates(
        @Header("X-Api-Key") apiKey: String,
        @Query("name") cityName: String
    ): Call<List<CityInfo>>
}