package com.example.galponseguro.data.model

import com.google.gson.annotations.SerializedName

// ---------- Microservicio galpones-service ----------

/** Cuerpo de POST/PUT /api/galpones (el id lo define el servidor). */
data class GalponRequest(
    val nombre: String,
    val temperatura: Double,
    val humedad: Int
)

// ---------- Microservicio alertas-service ----------

/** Respuesta del servidor para una alerta. */
data class AlertaDto(
    val id: Long,
    val galponNombre: String,
    val temperatura: Double,
    val humedad: Int,
    val nivel: String,
    val fecha: String,
    val atendida: Boolean,
    val responsable: String?,
    val accion: String?
)

/** Cuerpo de POST/PUT /api/alertas. */
data class AlertaRequest(
    val galponNombre: String,
    val temperatura: Double,
    val humedad: Int,
    val nivel: String,
    val fecha: String,
    val atendida: Boolean = false,
    val responsable: String = "",
    val accion: String = ""
)

// ---------- API externa Open-Meteo ----------

data class ClimaResponse(
    val current: ClimaActual
)

data class ClimaActual(
    @SerializedName("temperature_2m") val temperatura: Double,
    @SerializedName("relative_humidity_2m") val humedad: Int,
    @SerializedName("wind_speed_10m") val viento: Double
)

/** Modelo que usa la interfaz para mostrar el clima exterior. */
data class ClimaExterno(
    val temperatura: Double,
    val humedad: Int,
    val viento: Double
)
