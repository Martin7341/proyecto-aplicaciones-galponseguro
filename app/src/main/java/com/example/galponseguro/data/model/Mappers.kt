package com.example.galponseguro.data.model

fun AlertaDto.toEntity(): Alerta = Alerta(
    id = id,
    galponNombre = galponNombre,
    temperatura = temperatura,
    humedad = humedad,
    nivel = nivel,
    fecha = fecha,
    atendida = atendida,
    responsable = responsable ?: "",
    accion = accion ?: ""
)

fun Alerta.toRequest(): AlertaRequest = AlertaRequest(
    galponNombre = galponNombre,
    temperatura = temperatura,
    humedad = humedad,
    nivel = nivel,
    fecha = fecha,
    atendida = atendida,
    responsable = responsable,
    accion = accion
)

fun Galpon.toRequest(): GalponRequest = GalponRequest(
    nombre = nombre,
    temperatura = temperatura,
    humedad = humedad
)

fun ClimaResponse.toClimaExterno(): ClimaExterno = ClimaExterno(
    temperatura = current.temperatura,
    humedad = current.humedad,
    viento = current.viento
)

fun UsuarioDto.toUsuario(): Usuario = Usuario(
    id = id,
    nombre = nombre,
    correo = correo,
    rol = Rol.desdeClave(rol)
)

fun SesionResponse.toSesion(): Sesion = Sesion(
    token = token,
    usuario = usuario.toUsuario()
)
