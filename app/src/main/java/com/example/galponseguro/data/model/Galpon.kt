package com.example.galponseguro.data.model

enum class EstadoGalpon { NORMAL, ADVERTENCIA, CRITICO }

/** Galpón tal como lo entrega el microservicio galpones-service. */
data class Galpon(
    val id: Long = 0,
    val nombre: String,
    val temperatura: Double,
    val humedad: Int
) {
    val estado: EstadoGalpon
        get() = when {
            temperatura >= 32 || humedad >= 80 -> EstadoGalpon.CRITICO
            temperatura >= 28 || humedad >= 70 -> EstadoGalpon.ADVERTENCIA
            else -> EstadoGalpon.NORMAL
        }
}
