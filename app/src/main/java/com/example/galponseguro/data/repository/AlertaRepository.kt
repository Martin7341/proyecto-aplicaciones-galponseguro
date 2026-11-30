package com.example.galponseguro.data.repository

import com.example.galponseguro.data.local.AlertaDao
import com.example.galponseguro.data.model.Alerta
import com.example.galponseguro.data.model.AlertaRequest
import com.example.galponseguro.data.model.toEntity
import com.example.galponseguro.data.model.toRequest
import com.example.galponseguro.data.remote.AlertaApi
import kotlinx.coroutines.flow.Flow

/**
 * Combina el microservicio alertas-service (fuente de verdad) con Room (caché local).
 * La interfaz siempre observa Room; las operaciones CRUD pasan primero por el servidor.
 */
class AlertaRepository(
    private val api: AlertaApi,
    private val dao: AlertaDao
) {
    fun obtenerTodas(): Flow<List<Alerta>> = dao.obtenerTodas()

    /** Descarga las alertas del servidor y actualiza la caché. */
    suspend fun refrescar() {
        val remotas = api.getAlertas().map { it.toEntity() }
        dao.insertarTodas(remotas)
        dao.eliminarNoIncluidas(remotas.map { it.id })
    }

    suspend fun crear(request: AlertaRequest) {
        val creada = api.crearAlerta(request)
        dao.insertar(creada.toEntity())
    }

    suspend fun actualizar(alerta: Alerta) {
        val actualizada = api.actualizarAlerta(alerta.id, alerta.toRequest())
        dao.insertar(actualizada.toEntity())
    }

    suspend fun eliminar(alerta: Alerta) {
        api.eliminarAlerta(alerta.id)
        dao.eliminar(alerta)
    }
}
