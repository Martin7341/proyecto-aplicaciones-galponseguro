package com.example.galponseguro.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Alerta guardada en Room como caché local.
 * El id lo asigna el microservicio alertas-service (por eso no es autoGenerate).
 */
@Entity(tableName = "alertas")
data class Alerta(
    @PrimaryKey
    val id: Long,
    val galponNombre: String,
    val temperatura: Double,
    val humedad: Int,
    val nivel: String,
    val fecha: String,
    val atendida: Boolean = false,
    val responsable: String = "",
    val accion: String = ""
)
