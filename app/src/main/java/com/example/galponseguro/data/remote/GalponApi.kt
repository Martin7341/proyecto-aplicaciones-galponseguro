package com.example.galponseguro.data.remote

import com.example.galponseguro.data.model.Galpon
import com.example.galponseguro.data.model.GalponRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Microservicio galpones-service (puerto 8081). */
interface GalponApi {

    @GET("api/galpones")
    suspend fun getGalpones(): List<Galpon>

    @GET("api/galpones/{id}")
    suspend fun getGalpon(@Path("id") id: Long): Galpon

    @POST("api/galpones")
    suspend fun crearGalpon(@Body request: GalponRequest): Galpon

    @PUT("api/galpones/{id}")
    suspend fun actualizarGalpon(
        @Path("id") id: Long,
        @Body request: GalponRequest
    ): Galpon

    @DELETE("api/galpones/{id}")
    suspend fun eliminarGalpon(@Path("id") id: Long)
}
