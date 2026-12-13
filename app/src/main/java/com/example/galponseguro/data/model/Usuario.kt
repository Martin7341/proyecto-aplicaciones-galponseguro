package com.example.galponseguro.data.model

/** Usuario ya convertido para la app (el rol es un objeto, no un texto). */
data class Usuario(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: Rol
)

/** Sesión iniciada: token entregado por usuarios-service + datos del usuario. */
data class Sesion(
    val token: String,
    val usuario: Usuario
)
