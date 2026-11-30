package com.example.galponseguro.data.repository

import com.example.galponseguro.data.model.Galpon
import com.example.galponseguro.data.model.GalponRequest
import com.example.galponseguro.data.remote.GalponApi

/** Accede al microservicio galpones-service. */
class GalponRepository(
    private val api: GalponApi
) {
    suspend fun obtenerTodos(): List<Galpon> = api.getGalpones()

    suspend fun crear(request: GalponRequest): Galpon = api.crearGalpon(request)

    suspend fun actualizar(id: Long, request: GalponRequest): Galpon =
        api.actualizarGalpon(id, request)

    suspend fun eliminar(id: Long) {
        api.eliminarGalpon(id)
    }
}
