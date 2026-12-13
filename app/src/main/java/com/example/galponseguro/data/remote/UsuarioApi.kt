package com.example.galponseguro.data.remote

import com.example.galponseguro.data.model.LoginRequest
import com.example.galponseguro.data.model.MensajeResponse
import com.example.galponseguro.data.model.PerfilRequest
import com.example.galponseguro.data.model.RecuperarRequest
import com.example.galponseguro.data.model.RecuperarResponse
import com.example.galponseguro.data.model.RegistroRequest
import com.example.galponseguro.data.model.RestablecerRequest
import com.example.galponseguro.data.model.RolRequest
import com.example.galponseguro.data.model.SesionResponse
import com.example.galponseguro.data.model.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Microservicio usuarios-service (puerto 8083). Las rutas protegidas reciben "Bearer <token>". */
interface UsuarioApi {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): SesionResponse

    @POST("api/auth/registro")
    suspend fun registrar(@Body request: RegistroRequest): UsuarioDto

    @POST("api/auth/logout")
    suspend fun logout(@Header("Authorization") token: String)

    @POST("api/auth/recuperar")
    suspend fun recuperar(@Body request: RecuperarRequest): RecuperarResponse

    @POST("api/auth/restablecer")
    suspend fun restablecer(@Body request: RestablecerRequest): MensajeResponse

    @PUT("api/usuarios/me")
    suspend fun actualizarPerfil(
        @Header("Authorization") token: String,
        @Body request: PerfilRequest
    ): UsuarioDto

    @GET("api/usuarios")
    suspend fun listarUsuarios(@Header("Authorization") token: String): List<UsuarioDto>

    @PUT("api/usuarios/{id}/rol")
    suspend fun cambiarRol(
        @Header("Authorization") token: String,
        @Path("id") id: Long,
        @Body request: RolRequest
    ): UsuarioDto

    @DELETE("api/usuarios/{id}")
    suspend fun eliminarUsuario(
        @Header("Authorization") token: String,
        @Path("id") id: Long
    )
}
