package com.example.galponseguro.ui

import com.example.galponseguro.data.model.Administrador
import com.example.galponseguro.data.model.CorreoYaRegistradoException
import com.example.galponseguro.data.model.Operario
import com.example.galponseguro.data.model.Sesion
import com.example.galponseguro.data.model.SinPermisoException
import com.example.galponseguro.data.model.Supervisor
import com.example.galponseguro.data.model.Usuario
import com.example.galponseguro.data.repository.SesionRepository
import com.example.galponseguro.data.repository.UsuarioRepository
import com.example.galponseguro.ui.viewmodel.PerfilViewModel
import com.example.galponseguro.ui.viewmodel.SesionViewModel
import com.example.galponseguro.ui.viewmodel.UsuariosViewModel
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SesionViewModelTest {

    private val usuarioRepository = mockk<UsuarioRepository>()
    private val sesionRepository = mockk<SesionRepository>()
    private val sesion = Sesion("tok", Usuario(1, "Ana", "ana@correo.cl", Operario))

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `al inicio esta cargando y luego muestra la sesion guardada`() = runTest {
        every { sesionRepository.sesion } returns flowOf(sesion)
        val vm = SesionViewModel(usuarioRepository, sesionRepository)

        vm.uiState.value.cargando shouldBe true
        advanceUntilIdle()

        vm.uiState.value.cargando shouldBe false
        vm.uiState.value.sesion shouldBe sesion
    }

    @Test
    fun `sin sesion guardada el estado queda sin sesion`() = runTest {
        every { sesionRepository.sesion } returns flowOf(null)
        val vm = SesionViewModel(usuarioRepository, sesionRepository)

        advanceUntilIdle()

        vm.uiState.value.cargando shouldBe false
        vm.uiState.value.sesion shouldBe null
    }

    @Test
    fun `cerrar sesion delega en el repositorio`() = runTest {
        every { sesionRepository.sesion } returns flowOf(sesion)
        coEvery { usuarioRepository.cerrarSesion() } returns Unit
        val vm = SesionViewModel(usuarioRepository, sesionRepository)

        vm.cerrarSesion()
        advanceUntilIdle()

        coVerify(exactly = 1) { usuarioRepository.cerrarSesion() }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PerfilViewModelTest {

    private val usuarioRepository = mockk<UsuarioRepository>()
    private val sesionRepository = mockk<SesionRepository>()
    private val sesion = Sesion("tok", Usuario(1, "Ana", "ana@correo.cl", Supervisor))

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun crear(conSesion: Sesion? = sesion): PerfilViewModel {
        every { sesionRepository.sesion } returns flowOf(conSesion)
        return PerfilViewModel(usuarioRepository, sesionRepository)
    }

    @Test
    fun `carga el perfil de la sesion al iniciar`() = runTest {
        val vm = crear()
        advanceUntilIdle()

        vm.formulario.value.nombre shouldBe "Ana"
        vm.formulario.value.correo shouldBe "ana@correo.cl"
        vm.sesion.value shouldBe sesion
    }

    @Test
    fun `sin sesion el formulario queda vacio`() = runTest {
        val vm = crear(conSesion = null)
        advanceUntilIdle()

        vm.formulario.value.nombre shouldBe ""
        vm.sesion.value shouldBe null
    }

    @Test
    fun `guardar un perfil valido lo envia al servicio`() = runTest {
        coEvery { usuarioRepository.actualizarPerfil(any(), any(), any()) } returns
                Usuario(1, "Ana María", "ana@correo.cl", Supervisor)
        val vm = crear()
        advanceUntilIdle()
        vm.cambiarNombre("Ana María")

        vm.guardar()
        advanceUntilIdle()

        coVerify(exactly = 1) { usuarioRepository.actualizarPerfil("Ana María", "ana@correo.cl", "") }
        vm.guardado.value shouldBe true
        vm.isLoading.value shouldBe false
        vm.error.value shouldBe null
    }

    @Test
    fun `guardar un perfil invalido muestra errores y no llama al servicio`() = runTest {
        val vm = crear()
        advanceUntilIdle()
        vm.cambiarNombre("A")
        vm.cambiarCorreo("correo-malo")
        vm.cambiarPassword("abc")

        vm.guardar()
        advanceUntilIdle()

        vm.errores.value.nombre shouldBe "Mínimo 3 caracteres"
        vm.errores.value.correo shouldBe "Correo no válido"
        vm.errores.value.nuevaPassword shouldBe "Mínimo 8 caracteres"
        vm.guardado.value shouldBe false
        coVerify(exactly = 0) { usuarioRepository.actualizarPerfil(any(), any(), any()) }
    }

    @Test
    fun `la contrasena nueva es opcional`() = runTest {
        val vm = crear()
        advanceUntilIdle()

        vm.validarFormulario() shouldBe true
        vm.errores.value.nuevaPassword shouldBe null
    }

    @Test
    fun `un error del servicio se muestra y no marca guardado`() = runTest {
        coEvery { usuarioRepository.actualizarPerfil(any(), any(), any()) } throws CorreoYaRegistradoException()
        val vm = crear()
        advanceUntilIdle()

        vm.guardar()
        advanceUntilIdle()

        vm.error.value shouldBe "Ya existe una cuenta con ese correo"
        vm.guardado.value shouldBe false
    }

    @Test
    fun `un error inesperado muestra mensaje generico`() = runTest {
        coEvery { usuarioRepository.actualizarPerfil(any(), any(), any()) } throws RuntimeException("boom")
        val vm = crear()
        advanceUntilIdle()

        vm.guardar()
        advanceUntilIdle()

        vm.error.value shouldBe "No fue posible guardar el perfil"
    }

    @Test
    fun `editar un campo oculta el mensaje de guardado`() = runTest {
        coEvery { usuarioRepository.actualizarPerfil(any(), any(), any()) } returns sesion.usuario
        val vm = crear()
        advanceUntilIdle()
        vm.guardar()
        advanceUntilIdle()
        vm.guardado.value shouldBe true

        vm.cambiarCorreo("otro@correo.cl")
        vm.guardado.value shouldBe false

        vm.guardar()
        advanceUntilIdle()
        vm.cambiarPassword("Nueva1234")
        vm.guardado.value shouldBe false
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class UsuariosViewModelTest {

    private val repository = mockk<UsuarioRepository>()
    private val ana = Usuario(1, "Ana", "ana@correo.cl", Administrador)
    private val luis = Usuario(2, "Luis", "luis@correo.cl", Operario)

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private suspend fun cargado(): UsuariosViewModel {
        coEvery { repository.listarUsuarios() } returns listOf(ana, luis)
        return UsuariosViewModel(repository).also { it.cargar() }
    }

    @Test
    fun `cargar trae la lista de usuarios`() = runTest {
        val vm = cargado()
        advanceUntilIdle()

        vm.uiState.value.usuarios shouldBe listOf(ana, luis)
        vm.uiState.value.isLoading shouldBe false
    }

    @Test
    fun `cargar sin permiso muestra el mensaje`() = runTest {
        coEvery { repository.listarUsuarios() } throws SinPermisoException()
        val vm = UsuariosViewModel(repository)

        vm.cargar()
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No tienes permiso para realizar esta acción"
    }

    @Test
    fun `cargar con error inesperado muestra mensaje generico`() = runTest {
        coEvery { repository.listarUsuarios() } throws RuntimeException("boom")
        val vm = UsuariosViewModel(repository)

        vm.cargar()
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No fue posible cargar los usuarios"
    }

    @Test
    fun `cambiar rol actualiza al usuario en la lista`() = runTest {
        val vm = cargado()
        advanceUntilIdle()
        coEvery { repository.cambiarRol(2, Supervisor) } returns luis.copy(rol = Supervisor)

        vm.cambiarRol(luis, Supervisor)
        advanceUntilIdle()

        vm.uiState.value.usuarios.first { it.id == 2L }.rol shouldBe Supervisor
    }

    @Test
    fun `cambiar al mismo rol no llama al servicio`() = runTest {
        val vm = cargado()
        advanceUntilIdle()

        vm.cambiarRol(luis, Operario)
        advanceUntilIdle()

        coVerify(exactly = 0) { repository.cambiarRol(any(), any()) }
    }

    @Test
    fun `error al cambiar rol conserva la lista`() = runTest {
        val vm = cargado()
        advanceUntilIdle()
        coEvery { repository.cambiarRol(any(), any()) } throws SinPermisoException()

        vm.cambiarRol(luis, Supervisor)
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No tienes permiso para realizar esta acción"
        vm.uiState.value.usuarios shouldBe listOf(ana, luis)
    }

    @Test
    fun `error inesperado al cambiar rol muestra mensaje generico`() = runTest {
        val vm = cargado()
        advanceUntilIdle()
        coEvery { repository.cambiarRol(any(), any()) } throws RuntimeException("boom")

        vm.cambiarRol(luis, Supervisor)
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No fue posible cambiar el rol"
    }

    @Test
    fun `eliminar quita al usuario de la lista`() = runTest {
        val vm = cargado()
        advanceUntilIdle()
        coEvery { repository.eliminarUsuario(2) } returns Unit

        vm.eliminar(luis)
        advanceUntilIdle()

        vm.uiState.value.usuarios shouldBe listOf(ana)
    }

    @Test
    fun `error al eliminar conserva la lista`() = runTest {
        val vm = cargado()
        advanceUntilIdle()
        coEvery { repository.eliminarUsuario(any()) } throws SinPermisoException()

        vm.eliminar(luis)
        advanceUntilIdle()

        vm.uiState.value.usuarios.size shouldBe 2
        vm.uiState.value.error shouldBe "No tienes permiso para realizar esta acción"
    }

    @Test
    fun `error inesperado al eliminar muestra mensaje generico`() = runTest {
        val vm = cargado()
        advanceUntilIdle()
        coEvery { repository.eliminarUsuario(any()) } throws RuntimeException("boom")

        vm.eliminar(luis)
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No fue posible eliminar el usuario"
    }
}
