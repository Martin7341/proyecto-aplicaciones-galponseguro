package com.example.galponseguro.data.repository

import com.example.galponseguro.data.model.AppException
import com.example.galponseguro.data.model.CodigoInvalidoException
import com.example.galponseguro.data.model.CorreoYaRegistradoException
import com.example.galponseguro.data.model.CredencialesInvalidasException
import com.example.galponseguro.data.model.ErrorServidorException
import com.example.galponseguro.data.model.LoginRequest
import com.example.galponseguro.data.model.PerfilRequest
import com.example.galponseguro.data.model.RecuperarRequest
import com.example.galponseguro.data.model.RecuperarResponse
import com.example.galponseguro.data.model.RegistroRequest
import com.example.galponseguro.data.model.RestablecerRequest
import com.example.galponseguro.data.model.Rol
import com.example.galponseguro.data.model.RolRequest
import com.example.galponseguro.data.model.Sesion
import com.example.galponseguro.data.model.SesionExpiradaException
import com.example.galponseguro.data.model.SinConexionException
import com.example.galponseguro.data.model.SinPermisoException
import com.example.galponseguro.data.model.Usuario
import com.example.galponseguro.data.model.UsuarioNoEncontradoException
import com.example.galponseguro.data.model.toSesion
import com.example.galponseguro.data.model.toUsuario
import com.example.galponseguro.data.remote.UsuarioApi
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.io.IOException

/**
 * Accede a usuarios-service y guarda la sesión en [SesionRepository].
 * Traduce los errores HTTP / de red a [AppException] para que los ViewModels muestren un mensaje claro.
 */
class UsuarioRepository(
    private val api: UsuarioApi,
    private val sesionRepository: SesionRepository
) {

    // ---------------- Autenticación ----------------

    suspend fun iniciarSesion(correo: String, password: String): Sesion {
        val sesion = llamar(sesionRequerida = false) {
            api.login(LoginRequest(correo.trim(), password)).toSesion()
        }
        sesionRepository.guardar(sesion)
        return sesion
    }

    suspend fun registrar(nombre: String, correo: String, password: String): Usuario =
        llamar(sesionRequerida = false) {
            api.registrar(RegistroRequest(nombre.trim(), correo.trim(), password)).toUsuario()
        }

    /** Cierra la sesión local siempre, aunque el servidor no responda. */
    suspend fun cerrarSesion() {
        val sesion = sesionRepository.sesion.first()
        if (sesion != null) {
            try {
                api.logout(bearer(sesion.token))
            } catch (e: Exception) {
                // Si no hay conexión igual se cierra la sesión local.
            }
        }
        sesionRepository.cerrar()
    }

    // ---------------- Recuperar contraseña ----------------

    suspend fun solicitarCodigo(correo: String): RecuperarResponse =
        llamar(sesionRequerida = false) { api.recuperar(RecuperarRequest(correo.trim())) }

    suspend fun restablecerPassword(correo: String, codigo: String, nuevaPassword: String) {
        llamar(sesionRequerida = false, en400 = CodigoInvalidoException()) {
            api.restablecer(RestablecerRequest(correo.trim(), codigo.trim(), nuevaPassword))
        }
    }

    // ---------------- Perfil ----------------

    suspend fun actualizarPerfil(nombre: String, correo: String, nuevaPassword: String?): Usuario {
        val sesion = sesionActual()
        val usuario = llamar(sesionRequerida = true) {
            api.actualizarPerfil(
                bearer(sesion.token),
                PerfilRequest(nombre.trim(), correo.trim(), nuevaPassword?.takeIf { it.isNotBlank() })
            ).toUsuario()
        }
        sesionRepository.guardar(sesion.copy(usuario = usuario))
        return usuario
    }

    // ---------------- Administración de usuarios ----------------

    suspend fun listarUsuarios(): List<Usuario> {
        val sesion = sesionActual()
        return llamar(sesionRequerida = true) {
            api.listarUsuarios(bearer(sesion.token)).map { it.toUsuario() }
        }
    }

    suspend fun cambiarRol(id: Long, rol: Rol): Usuario {
        val sesion = sesionActual()
        return llamar(sesionRequerida = true) {
            api.cambiarRol(bearer(sesion.token), id, RolRequest(rol.clave)).toUsuario()
        }
    }

    suspend fun eliminarUsuario(id: Long) {
        val sesion = sesionActual()
        llamar(sesionRequerida = true) { api.eliminarUsuario(bearer(sesion.token), id) }
    }

    // ---------------- Utilidades ----------------

    private fun bearer(token: String) = "Bearer $token"

    private suspend fun sesionActual(): Sesion =
        sesionRepository.sesion.first() ?: throw SesionExpiradaException()

    private suspend fun <T> llamar(
        sesionRequerida: Boolean,
        en400: AppException? = null,
        bloque: suspend () -> T
    ): T {
        try {
            return bloque()
        } catch (e: HttpException) {
            throw when (e.code()) {
                400 -> en400 ?: ErrorServidorException(400)
                401 -> if (sesionRequerida) SesionExpiradaException() else CredencialesInvalidasException()
                403 -> SinPermisoException()
                404 -> UsuarioNoEncontradoException()
                409 -> CorreoYaRegistradoException()
                else -> ErrorServidorException(e.code())
            }
        } catch (e: IOException) {
            throw SinConexionException(e)
        }
    }
}
