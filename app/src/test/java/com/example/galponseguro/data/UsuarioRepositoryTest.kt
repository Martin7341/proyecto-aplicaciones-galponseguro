package com.example.galponseguro.data

import com.example.galponseguro.data.model.Administrador
import com.example.galponseguro.data.model.CodigoInvalidoException
import com.example.galponseguro.data.model.CorreoYaRegistradoException
import com.example.galponseguro.data.model.CredencialesInvalidasException
import com.example.galponseguro.data.model.ErrorServidorException
import com.example.galponseguro.data.model.LoginRequest
import com.example.galponseguro.data.model.MensajeResponse
import com.example.galponseguro.data.model.Operario
import com.example.galponseguro.data.model.PerfilRequest
import com.example.galponseguro.data.model.RecuperarRequest
import com.example.galponseguro.data.model.RecuperarResponse
import com.example.galponseguro.data.model.RegistroRequest
import com.example.galponseguro.data.model.RestablecerRequest
import com.example.galponseguro.data.model.RolRequest
import com.example.galponseguro.data.model.Sesion
import com.example.galponseguro.data.model.SesionExpiradaException
import com.example.galponseguro.data.model.SesionResponse
import com.example.galponseguro.data.model.SinConexionException
import com.example.galponseguro.data.model.SinPermisoException
import com.example.galponseguro.data.model.Supervisor
import com.example.galponseguro.data.model.Usuario
import com.example.galponseguro.data.model.UsuarioDto
import com.example.galponseguro.data.model.UsuarioNoEncontradoException
import com.example.galponseguro.data.remote.UsuarioApi
import com.example.galponseguro.data.repository.SesionRepository
import com.example.galponseguro.data.repository.UsuarioRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class UsuarioRepositoryTest {

    private val api = mockk<UsuarioApi>()
    private val sesionRepository = mockk<SesionRepository>(relaxUnitFun = true)
    private val repository = UsuarioRepository(api, sesionRepository)

    private val admin = Usuario(1, "Admin", "admin@correo.cl", Administrador)
    private val sesion = Sesion("tok", admin)
    private val dtoAdmin = UsuarioDto(1, "Admin", "admin@correo.cl", "ADMINISTRADOR")
    private val dtoOperario = UsuarioDto(2, "Oscar", "oscar@correo.cl", "OPERARIO")

    private fun http(codigo: Int) =
        HttpException(Response.error<Any>(codigo, "{}".toResponseBody(null)))

    private fun conSesion() {
        every { sesionRepository.sesion } returns flowOf(sesion)
    }

    // ---------------- login / registro ----------------

    @Test
    fun `iniciar sesion guarda la sesion y la devuelve`() = runTest {
        coEvery { api.login(LoginRequest("admin@correo.cl", "Clave123")) } returns
                SesionResponse("tok", dtoAdmin)

        val resultado = repository.iniciarSesion(" admin@correo.cl ", "Clave123")

        resultado shouldBe sesion
        coVerify(exactly = 1) { sesionRepository.guardar(sesion) }
    }

    @Test
    fun `login con credenciales malas lanza CredencialesInvalidas y no guarda`() = runTest {
        coEvery { api.login(any()) } throws http(401)

        shouldThrow<CredencialesInvalidasException> { repository.iniciarSesion("a@a.cl", "mala") }
        coVerify(exactly = 0) { sesionRepository.guardar(any()) }
    }

    @Test
    fun `sin red se lanza SinConexion`() = runTest {
        coEvery { api.login(any()) } throws IOException("sin internet")

        shouldThrow<SinConexionException> { repository.iniciarSesion("a@a.cl", "Clave123") }
    }

    @Test
    fun `registrar devuelve el usuario creado como operario`() = runTest {
        coEvery { api.registrar(RegistroRequest("Oscar", "oscar@correo.cl", "Clave123")) } returns dtoOperario

        val usuario = repository.registrar(" Oscar ", " oscar@correo.cl ", "Clave123")

        usuario shouldBe Usuario(2, "Oscar", "oscar@correo.cl", Operario)
    }

    @Test
    fun `registrar con correo repetido lanza CorreoYaRegistrado`() = runTest {
        coEvery { api.registrar(any()) } throws http(409)

        shouldThrow<CorreoYaRegistradoException> { repository.registrar("Oscar", "o@o.cl", "Clave123") }
    }

    // ---------------- cerrar sesión ----------------

    @Test
    fun `cerrar sesion avisa al servidor y borra la sesion local`() = runTest {
        conSesion()
        coEvery { api.logout("Bearer tok") } returns Unit

        repository.cerrarSesion()

        coVerify(exactly = 1) { api.logout("Bearer tok") }
        coVerify(exactly = 1) { sesionRepository.cerrar() }
    }

    @Test
    fun `cerrar sesion funciona aunque el servidor no responda`() = runTest {
        conSesion()
        coEvery { api.logout(any()) } throws IOException("sin red")

        repository.cerrarSesion()

        coVerify(exactly = 1) { sesionRepository.cerrar() }
    }

    @Test
    fun `cerrar sesion sin sesion guardada no llama al servidor`() = runTest {
        every { sesionRepository.sesion } returns flowOf(null)

        repository.cerrarSesion()

        coVerify(exactly = 0) { api.logout(any()) }
        coVerify(exactly = 1) { sesionRepository.cerrar() }
    }

    // ---------------- recuperar contraseña ----------------

    @Test
    fun `solicitar codigo devuelve la respuesta del servidor`() = runTest {
        val respuesta = RecuperarResponse("ok", "123456")
        coEvery { api.recuperar(RecuperarRequest("ana@correo.cl")) } returns respuesta

        repository.solicitarCodigo(" ana@correo.cl ") shouldBe respuesta
    }

    @Test
    fun `solicitar codigo de un correo inexistente lanza UsuarioNoEncontrado`() = runTest {
        coEvery { api.recuperar(any()) } throws http(404)

        shouldThrow<UsuarioNoEncontradoException> { repository.solicitarCodigo("x@x.cl") }
    }

    @Test
    fun `restablecer envia el codigo y la nueva clave`() = runTest {
        coEvery {
            api.restablecer(RestablecerRequest("ana@correo.cl", "123456", "Nueva1234"))
        } returns MensajeResponse("ok")

        repository.restablecerPassword("ana@correo.cl", " 123456 ", "Nueva1234")

        coVerify(exactly = 1) { api.restablecer(RestablecerRequest("ana@correo.cl", "123456", "Nueva1234")) }
    }

    @Test
    fun `restablecer con codigo malo lanza CodigoInvalido`() = runTest {
        coEvery { api.restablecer(any()) } throws http(400)

        shouldThrow<CodigoInvalidoException> {
            repository.restablecerPassword("ana@correo.cl", "000000", "Nueva1234")
        }
    }

    // ---------------- perfil ----------------

    @Test
    fun `actualizar perfil guarda los datos nuevos en la sesion local`() = runTest {
        conSesion()
        val dto = UsuarioDto(1, "Admin Nuevo", "nuevo@correo.cl", "ADMINISTRADOR")
        coEvery {
            api.actualizarPerfil("Bearer tok", PerfilRequest("Admin Nuevo", "nuevo@correo.cl", null))
        } returns dto

        val usuario = repository.actualizarPerfil(" Admin Nuevo ", " nuevo@correo.cl ", "")

        usuario shouldBe Usuario(1, "Admin Nuevo", "nuevo@correo.cl", Administrador)
        coVerify(exactly = 1) { sesionRepository.guardar(Sesion("tok", usuario)) }
    }

    @Test
    fun `actualizar perfil envia la clave nueva cuando se escribe`() = runTest {
        conSesion()
        coEvery {
            api.actualizarPerfil("Bearer tok", PerfilRequest("Admin", "admin@correo.cl", "Nueva1234"))
        } returns dtoAdmin

        repository.actualizarPerfil("Admin", "admin@correo.cl", "Nueva1234")

        coVerify(exactly = 1) {
            api.actualizarPerfil("Bearer tok", PerfilRequest("Admin", "admin@correo.cl", "Nueva1234"))
        }
    }

    @Test
    fun `actualizar perfil sin sesion lanza SesionExpirada`() = runTest {
        every { sesionRepository.sesion } returns flowOf(null)

        shouldThrow<SesionExpiradaException> { repository.actualizarPerfil("Ana", "ana@correo.cl", null) }
    }

    @Test
    fun `un 401 con sesion iniciada significa sesion expirada`() = runTest {
        conSesion()
        coEvery { api.actualizarPerfil(any(), any()) } throws http(401)

        shouldThrow<SesionExpiradaException> { repository.actualizarPerfil("Ana", "ana@correo.cl", null) }
    }

    // ---------------- administración ----------------

    @Test
    fun `listar usuarios convierte los roles a objetos Rol`() = runTest {
        conSesion()
        coEvery { api.listarUsuarios("Bearer tok") } returns listOf(dtoAdmin, dtoOperario)

        repository.listarUsuarios() shouldBe listOf(admin, Usuario(2, "Oscar", "oscar@correo.cl", Operario))
    }

    @Test
    fun `listar usuarios sin ser administrador lanza SinPermiso`() = runTest {
        conSesion()
        coEvery { api.listarUsuarios(any()) } throws http(403)

        shouldThrow<SinPermisoException> { repository.listarUsuarios() }
    }

    @Test
    fun `cambiar rol envia la clave del rol`() = runTest {
        conSesion()
        coEvery { api.cambiarRol("Bearer tok", 2, RolRequest("SUPERVISOR")) } returns
                UsuarioDto(2, "Oscar", "oscar@correo.cl", "SUPERVISOR")

        repository.cambiarRol(2, Supervisor) shouldBe Usuario(2, "Oscar", "oscar@correo.cl", Supervisor)
    }

    @Test
    fun `eliminar usuario llama al servicio con el id`() = runTest {
        conSesion()
        coEvery { api.eliminarUsuario("Bearer tok", 2) } returns Unit

        repository.eliminarUsuario(2)

        coVerify(exactly = 1) { api.eliminarUsuario("Bearer tok", 2) }
    }

    @Test
    fun `un error 500 se convierte en ErrorServidor con su codigo`() = runTest {
        conSesion()
        coEvery { api.eliminarUsuario(any(), any()) } throws http(500)

        shouldThrow<ErrorServidorException> { repository.eliminarUsuario(2) }.codigo shouldBe 500
    }

    @Test
    fun `un 400 sin contexto es un ErrorServidor 400`() = runTest {
        conSesion()
        coEvery { api.listarUsuarios(any()) } throws http(400)

        shouldThrow<ErrorServidorException> { repository.listarUsuarios() }.codigo shouldBe 400
    }
}
