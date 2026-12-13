package com.example.galponseguro.data.model

/**
 * Jerarquía de excepciones de la app (manejo de excepciones con herencia).
 * Los repositorios traducen los errores de red/HTTP a estas clases y los ViewModels muestran su mensaje.
 */
sealed class AppException(mensaje: String, causa: Throwable? = null) : Exception(mensaje, causa)

class CredencialesInvalidasException : AppException("Correo o contraseña incorrectos")

class CorreoYaRegistradoException : AppException("Ya existe una cuenta con ese correo")

class CodigoInvalidoException : AppException("El código es inválido o expiró")

class UsuarioNoEncontradoException : AppException("No existe una cuenta con ese correo")

class SesionExpiradaException : AppException("Tu sesión expiró. Inicia sesión nuevamente")

class SinPermisoException : AppException("No tienes permiso para realizar esta acción")

class SinConexionException(causa: Throwable? = null) :
    AppException("No hay conexión con el servidor de usuarios", causa)

class ErrorServidorException(val codigo: Int) : AppException("Error del servidor ($codigo)")

class RolDesconocidoException(clave: String?) : AppException("Rol desconocido: $clave")
