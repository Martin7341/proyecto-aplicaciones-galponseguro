package com.example.galponseguro.data

import com.example.galponseguro.data.model.Administrador
import com.example.galponseguro.data.model.AppException
import com.example.galponseguro.data.model.CodigoInvalidoException
import com.example.galponseguro.data.model.CorreoYaRegistradoException
import com.example.galponseguro.data.model.CredencialesInvalidasException
import com.example.galponseguro.data.model.ErrorServidorException
import com.example.galponseguro.data.model.Operario
import com.example.galponseguro.data.model.Permiso
import com.example.galponseguro.data.model.Rol
import com.example.galponseguro.data.model.RolDesconocidoException
import com.example.galponseguro.data.model.SesionExpiradaException
import com.example.galponseguro.data.model.SinConexionException
import com.example.galponseguro.data.model.SinPermisoException
import com.example.galponseguro.data.model.Supervisor
import com.example.galponseguro.data.model.UsuarioNoEncontradoException
import com.example.galponseguro.data.model.Veterinario
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import java.io.IOException

/** Pruebas de POO: herencia (las 4 subclases de Rol) y polimorfismo (mismo mensaje, distinto resultado). */
class RolTest {

    @Test
    fun `existen cuatro roles y todos heredan de Rol`() {
        val roles: List<Rol> = Rol.todos

        roles.size shouldBe 4
        roles.map { it.clave } shouldBe listOf("ADMINISTRADOR", "SUPERVISOR", "OPERARIO", "VETERINARIO")
    }

    @Test
    fun `administrador tiene todos los permisos`() {
        Permiso.entries.forEach { Administrador.puede(it) shouldBe true }
    }

    @Test
    fun `supervisor puede todo menos gestionar usuarios`() {
        Supervisor.puede(Permiso.CREAR_GALPON) shouldBe true
        Supervisor.puede(Permiso.ELIMINAR_ALERTA) shouldBe true
        Supervisor.puede(Permiso.GESTIONAR_USUARIOS) shouldBe false
    }

    @Test
    fun `operario ajusta mediciones pero no crea ni elimina`() {
        Operario.puede(Permiso.REGISTRAR_MEDICION) shouldBe true
        Operario.puede(Permiso.REGISTRAR_ACCION) shouldBe true
        Operario.puede(Permiso.CREAR_GALPON) shouldBe false
        Operario.puede(Permiso.ELIMINAR_ALERTA) shouldBe false
    }

    @Test
    fun `veterinario solo consulta y registra acciones`() {
        Veterinario.puede(Permiso.VER_GALPONES) shouldBe true
        Veterinario.puede(Permiso.REGISTRAR_ACCION) shouldBe true
        Veterinario.puede(Permiso.REGISTRAR_MEDICION) shouldBe false
        Veterinario.puede(Permiso.EDITAR_GALPON) shouldBe false
    }

    @Test
    fun `los privilegios de los cuatro roles son distintos`() {
        Rol.todos.map { rol -> Permiso.entries.filter { rol.puede(it) }.toSet() }.toSet().size shouldBe 4
    }

    @Test
    fun `polimorfismo cada rol responde distinto al mismo mensaje`() {
        val saludos = Rol.todos.map { it.bienvenida("Ana") }

        saludos.toSet().size shouldBe 4
        saludos.all { it.contains("Ana") } shouldBe true
    }

    @Test
    fun `cada rol tiene una descripcion propia`() {
        Rol.todos.map { it.descripcion }.toSet().size shouldBe 4
    }

    @Test
    fun `desde clave encuentra el rol sin importar mayusculas ni espacios`() {
        Rol.desdeClave("operario") shouldBe Operario
        Rol.desdeClave(" ADMINISTRADOR ") shouldBe Administrador
        Rol.desdeClave("Veterinario") shouldBe Veterinario
        Rol.desdeClave("SUPERVISOR") shouldBe Supervisor
    }

    @Test
    fun `desde clave con un rol desconocido lanza excepcion`() {
        shouldThrow<RolDesconocidoException> { Rol.desdeClave("GERENTE") }
        shouldThrow<RolDesconocidoException> { Rol.desdeClave(null) }
    }

    @Test
    fun `toString devuelve la clave del rol`() {
        Operario.toString() shouldBe "OPERARIO"
        Operario.titulo shouldBe "Operario"
    }
}

/** Pruebas del manejo de excepciones: todas heredan de AppException y traen un mensaje para el usuario. */
class AppExceptionTest {

    @Test
    fun `cada excepcion tiene su mensaje`() {
        CredencialesInvalidasException().message shouldBe "Correo o contraseña incorrectos"
        CorreoYaRegistradoException().message shouldBe "Ya existe una cuenta con ese correo"
        CodigoInvalidoException().message shouldBe "El código es inválido o expiró"
        UsuarioNoEncontradoException().message shouldBe "No existe una cuenta con ese correo"
        SesionExpiradaException().message shouldBe "Tu sesión expiró. Inicia sesión nuevamente"
        SinPermisoException().message shouldBe "No tienes permiso para realizar esta acción"
        ErrorServidorException(500).message shouldBe "Error del servidor (500)"
        RolDesconocidoException("X").message shouldBe "Rol desconocido: X"
    }

    @Test
    fun `sin conexion conserva la causa original`() {
        val causa = IOException("timeout")

        val error = SinConexionException(causa)

        error.cause shouldBe causa
        error.message shouldBe "No hay conexión con el servidor de usuarios"
    }

    @Test
    fun `se pueden capturar todas como AppException`() {
        val errores: List<AppException> = listOf(
            CredencialesInvalidasException(),
            SinPermisoException(),
            ErrorServidorException(503)
        )

        errores.all { it is Exception } shouldBe true
        (errores[2] as ErrorServidorException).codigo shouldBe 503
    }
}
