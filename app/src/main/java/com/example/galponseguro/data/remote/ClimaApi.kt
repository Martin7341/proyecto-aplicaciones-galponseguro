package com.example.galponseguro.data.remote

import com.example.galponseguro.data.model.ClimaResponse
import retrofit2.http.GET
import retrofit2.http.Query

/** API externa pública Open-Meteo (https://open-meteo.com). No requiere API key. */
interface ClimaApi {

    @GET("v1/forecast")
    suspend fun getClimaActual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") campos: String
    ): ClimaResponse
}
