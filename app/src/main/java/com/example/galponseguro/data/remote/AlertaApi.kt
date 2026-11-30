package com.example.galponseguro.data.remote

import com.example.galponseguro.data.model.AlertaDto
import com.example.galponseguro.data.model.AlertaRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Microservicio alertas-service (puerto 8082). */
interface AlertaApi {

    @GET("api/alertas")
    suspend fun getAlertas(): List<AlertaDto>

    @GET("api/alertas/{id}")
    suspend fun getAlerta(@Path("id") id: Long): AlertaDto

    @POST("api/alertas")
    suspend fun crearAlerta(@Body request: AlertaRequest): AlertaDto

    @PUT("api/alertas/{id}")
    suspend fun actualizarAlerta(
        @Path("id") id: Long,
        @Body request: AlertaRequest
    ): AlertaDto

    @DELETE("api/alertas/{id}")
    suspend fun eliminarAlerta(@Path("id") id: Long)
}
