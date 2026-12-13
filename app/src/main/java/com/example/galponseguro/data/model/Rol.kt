package com.example.galponseguro.data.model

/** Acciones que la app puede restringir según el rol del usuario. */
enum class Permiso {
    VER_GALPONES,
    CREAR_GALPON,
    EDITAR_GALPON,
    ELIMINAR_GALPON,
    REGISTRAR_MEDICION,
    VER_ALERTAS,
    REGISTRAR_ACCION,
    ELIMINAR_ALERTA,
    GESTIONAR_USUARIOS
}

/**
 * Rol de un usuario (POO: clase base sellada + 4 subclases).
 *
 * - Herencia: Administrador, Supervisor, Operario y Veterinario extienden de Rol.
 * - Polimorfismo: cada subclase implementa [descripcion] y [bienvenida]; Administrador además
 *   sobrescribe [puede]. La interfaz usa siempre el tipo Rol, sin saber qué subclase es.
 */
sealed class Rol(
    val clave: String,
    val titulo: String,
    val permisos: Set<Permiso>
) {
    abstract val descripcion: String

    abstract fun bienvenida(nombre: String): String

    /** Indica si el rol tiene el permiso. Se puede sobrescribir (ver [Administrador]). */
    open fun puede(permiso: Permiso): Boolean = permiso in permisos

    override fun toString(): String = clave

    companion object {
        val todos: List<Rol> by lazy { listOf(Administrador, Supervisor, Operario, Veterinario) }

        /** Convierte el texto que entrega el microservicio en el objeto Rol. */
        fun desdeClave(clave: String?): Rol =
            todos.firstOrNull { it.clave.equals(clave?.trim(), ignoreCase = true) }
                ?: throw RolDesconocidoException(clave)
    }
}

/** Control total: galpones, alertas y gestión de usuarios. */
object Administrador : Rol(
    clave = "ADMINISTRADOR",
    titulo = "Administrador",
    permisos = Permiso.entries.toSet()
) {
    override val descripcion = "Control total: galpones, alertas y gestión de usuarios y roles."

    override fun bienvenida(nombre: String) = "Bienvenido, administrador $nombre"

    override fun puede(permiso: Permiso): Boolean = true
}

/** Gestiona galpones y alertas, pero no administra usuarios. */
object Supervisor : Rol(
    clave = "SUPERVISOR",
    titulo = "Supervisor",
    permisos = Permiso.entries.toSet() - Permiso.GESTIONAR_USUARIOS
) {
    override val descripcion = "Crea, edita y elimina galpones y alertas. No gestiona usuarios."

    override fun bienvenida(nombre: String) = "Hola, supervisor $nombre"
}

/** Trabajo diario en terreno: ajusta mediciones y registra acciones correctivas. */
object Operario : Rol(
    clave = "OPERARIO",
    titulo = "Operario",
    permisos = setOf(
        Permiso.VER_GALPONES,
        Permiso.REGISTRAR_MEDICION,
        Permiso.VER_ALERTAS,
        Permiso.REGISTRAR_ACCION
    )
) {
    override val descripcion = "Ajusta mediciones y registra acciones correctivas. No crea ni elimina galpones."

    override fun bienvenida(nombre: String) = "Buen turno, $nombre"
}

/** Revisa el estado sanitario: consulta datos y registra acciones, sin modificar mediciones. */
object Veterinario : Rol(
    clave = "VETERINARIO",
    titulo = "Veterinario",
    permisos = setOf(
        Permiso.VER_GALPONES,
        Permiso.VER_ALERTAS,
        Permiso.REGISTRAR_ACCION
    )
) {
    override val descripcion = "Consulta galpones y alertas y registra acciones. No modifica mediciones."

    override fun bienvenida(nombre: String) = "Hola, Dr(a). $nombre"
}
