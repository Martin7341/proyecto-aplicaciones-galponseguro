package com.example.galponseguro.data.repository

import com.example.galponseguro.data.model.ClimaExterno
import com.example.galponseguro.data.model.toClimaExterno
import com.example.galponseguro.data.remote.ClimaApi

/** Consume la API externa Open-Meteo. No toca los microservicios ni Room. */
class ClimaRepository(
    private val api: ClimaApi
) {
    companion object {
        const val CAMPOS_ACTUALES = "temperature_2m,relative_humidity_2m,wind_speed_10m"
    }

    suspend fun obtenerClima(latitud: Double, longitud: Double): ClimaExterno {
        return api.getClimaActual(latitud, longitud, CAMPOS_ACTUALES).toClimaExterno()
    }
}
