package com.example.galponseguro.ui

import com.example.galponseguro.data.model.CodigoInvalidoException
import com.example.galponseguro.data.model.CorreoYaRegistradoException
import com.example.galponseguro.data.model.CredencialesInvalidasException
import com.example.galponseguro.data.model.Operario
import com.example.galponseguro.data.model.RecuperarResponse
import com.example.galponseguro.data.model.Sesion
import com.example.galponseguro.data.model.Usuario
import com.example.galponseguro.data.model.UsuarioNoEncontradoException
import com.example.galponseguro.data.repository.UsuarioRepository
import com.example.galponseguro.ui.viewmodel.AuthViewModel
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val repository = mockk<UsuarioRepository>()
    private val usuario = Usuario(1, "Ana Pérez", "ana@correo.cl", Operario)
    private val sesion = Sesion("tok", usuario)

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun vm() = AuthViewModel(repository)

    // ---------------- Login ----------------

    @Test
    fun `login valido inicia sesion y limpia el formulario`() = runTest {
        coEvery { repository.iniciarSesion("ana@correo.cl", "Clave123") } returns sesion
        val vm = vm()
        vm.cambiarLoginCorreo("ana@correo.cl")
        vm.cambiarLoginPassword("Clave123")

        vm.iniciarSesion()
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.iniciarSesion("ana@correo.cl", "Clave123") }
        vm.loginForm.value.password shouldBe ""
        vm.uiState.value.isLoading shouldBe false
        vm.uiState.value.error shouldBe null
    }

    @Test
    fun `login con campos vacios muestra errores y no llama al servidor`() = runTest {
        val vm = vm()

        vm.iniciarSesion()
        advanceUntilIdle()

        vm.loginErrores.value.correo shouldBe "El correo es obligatorio"
        vm.loginErrores.value.password shouldBe "La contraseña es obligatoria"
        coVerify(exactly = 0) { repository.iniciarSesion(any(), any()) }
    }

    @Test
    fun `login muestra el estado de carga`() = runTest {
        coEvery { repository.iniciarSesion(any(), any()) } coAnswers {
            delay(1000)
            sesion
        }
        val vm = vm()
        vm.cambiarLoginCorreo("ana@correo.cl")
        vm.cambiarLoginPassword("Clave123")

        vm.iniciarSesion()
        runCurrent()
        vm.uiState.value.isLoading shouldBe true

        advanceUntilIdle()
        vm.uiState.value.isLoading shouldBe false
    }

    @Test
    fun `login con credenciales malas muestra el mensaje del servidor`() = runTest {
        coEvery { repository.iniciarSesion(any(), any()) } throws CredencialesInvalidasException()
        val vm = vm()
        vm.cambiarLoginCorreo("ana@correo.cl")
        vm.cambiarLoginPassword("mala")

        vm.iniciarSesion()
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "Correo o contraseña incorrectos"
        vm.uiState.value.isLoading shouldBe false
    }

    @Test
    fun `login con error inesperado muestra mensaje generico`() = runTest {
        coEvery { repository.iniciarSesion(any(), any()) } throws RuntimeException("boom")
        val vm = vm()
        vm.cambiarLoginCorreo("ana@correo.cl")
        vm.cambiarLoginPassword("Clave123")

        vm.iniciarSesion()
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "Ocurrió un error inesperado. Intenta nuevamente."
    }

    @Test
    fun `escribir en el login borra el error anterior`() = runTest {
        coEvery { repository.iniciarSesion(any(), any()) } throws CredencialesInvalidasException()
        val vm = vm()
        vm.cambiarLoginCorreo("ana@correo.cl")
        vm.cambiarLoginPassword("mala")
        vm.iniciarSesion()
        advanceUntilIdle()

        vm.cambiarLoginPassword("otra")

        vm.uiState.value.error shouldBe null
    }

    // ---------------- Registro ----------------

    private fun llenarRegistro(vm: AuthViewModel, confirmacion: String = "Clave123") {
        vm.cambiarRegistroNombre("Ana Pérez")
        vm.cambiarRegistroCorreo("ana@correo.cl")
        vm.cambiarRegistroPassword("Clave123")
        vm.cambiarRegistroConfirmacion(confirmacion)
    }

    @Test
    fun `registro valido crea la cuenta y deja el correo listo en el login`() = runTest {
        coEvery { repository.registrar("Ana Pérez", "ana@correo.cl", "Clave123") } returns usuario
        val vm = vm()
        llenarRegistro(vm)

        vm.registrar()
        advanceUntilIdle()

        vm.uiState.value.registroExitoso shouldBe true
        vm.uiState.value.mensaje shouldBe "Cuenta creada. Ahora inicia sesión."
        vm.loginForm.value.correo shouldBe "ana@correo.cl"
        vm.registroForm.value.nombre shouldBe ""
    }

    @Test
    fun `consumir registro exitoso reinicia la bandera`() = runTest {
        coEvery { repository.registrar(any(), any(), any()) } returns usuario
        val vm = vm()
        llenarRegistro(vm)
        vm.registrar()
        advanceUntilIdle()

        vm.consumirRegistroExitoso()

        vm.uiState.value.registroExitoso shouldBe false
    }

    @Test
    fun `registro invalido muestra todos los errores`() = runTest {
        val vm = vm()
        vm.cambiarRegistroNombre("A")
        vm.cambiarRegistroCorreo("x")
        vm.cambiarRegistroPassword("123")

        vm.registrar()
        advanceUntilIdle()

        vm.registroErrores.value.nombre shouldBe "Mínimo 3 caracteres"
        vm.registroErrores.value.correo shouldBe "Correo no válido"
        vm.registroErrores.value.password shouldBe "Mínimo 8 caracteres"
        vm.registroErrores.value.confirmacion shouldBe "Confirma la contraseña"
        coVerify(exactly = 0) { repository.registrar(any(), any(), any()) }
    }

    @Test
    fun `registro con contrasenas distintas lo rechaza`() = runTest {
        val vm = vm()
        llenarRegistro(vm, confirmacion = "Otra12345")

        vm.registrar()

        vm.registroErrores.value.confirmacion shouldBe "Las contraseñas no coinciden"
    }

    @Test
    fun `registro con correo repetido muestra el error`() = runTest {
        coEvery { repository.registrar(any(), any(), any()) } throws CorreoYaRegistradoException()
        val vm = vm()
        llenarRegistro(vm)

        vm.registrar()
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "Ya existe una cuenta con ese correo"
        vm.uiState.value.registroExitoso shouldBe false
    }

    @Test
    fun `registro con error inesperado muestra mensaje generico`() = runTest {
        coEvery { repository.registrar(any(), any(), any()) } throws RuntimeException("boom")
        val vm = vm()
        llenarRegistro(vm)

        vm.registrar()
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "Ocurrió un error inesperado. Intenta nuevamente."
    }

    // ---------------- Recuperar contraseña ----------------

    @Test
    fun `solicitar codigo con correo invalido no llama al servidor`() = runTest {
        val vm = vm()
        vm.cambiarRecuperarCorreo("malo")

        vm.solicitarCodigo()
        advanceUntilIdle()

        vm.recuperarErrores.value.correo shouldBe "Correo no válido"
        coVerify(exactly = 0) { repository.solicitarCodigo(any()) }
    }

    @Test
    fun `solicitar codigo muestra el paso 2 con el codigo simulado`() = runTest {
        coEvery { repository.solicitarCodigo("ana@correo.cl") } returns RecuperarResponse("ok", "123456")
        val vm = vm()
        vm.cambiarRecuperarCorreo("ana@correo.cl")

        vm.solicitarCodigo()
        advanceUntilIdle()

        vm.uiState.value.codigoEnviado shouldBe true
        vm.uiState.value.codigoSimulado shouldBe "123456"
    }

    @Test
    fun `solicitar codigo de un correo inexistente muestra el error`() = runTest {
        coEvery { repository.solicitarCodigo(any()) } throws UsuarioNoEncontradoException()
        val vm = vm()
        vm.cambiarRecuperarCorreo("nadie@correo.cl")

        vm.solicitarCodigo()
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No existe una cuenta con ese correo"
        vm.uiState.value.codigoEnviado shouldBe false
    }

    @Test
    fun `solicitar codigo con error inesperado muestra mensaje generico`() = runTest {
        coEvery { repository.solicitarCodigo(any()) } throws RuntimeException("boom")
        val vm = vm()
        vm.cambiarRecuperarCorreo("ana@correo.cl")

        vm.solicitarCodigo()
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "Ocurrió un error inesperado. Intenta nuevamente."
    }

    private fun llenarRestablecer(vm: AuthViewModel) {
        vm.cambiarRecuperarCorreo("ana@correo.cl")
        vm.cambiarRecuperarCodigo("123456")
        vm.cambiarRecuperarPassword("Nueva1234")
        vm.cambiarRecuperarConfirmacion("Nueva1234")
    }

    @Test
    fun `restablecer con datos invalidos muestra errores`() = runTest {
        val vm = vm()
        vm.cambiarRecuperarCorreo("ana@correo.cl")
        vm.cambiarRecuperarCodigo("12")
        vm.cambiarRecuperarPassword("abc")

        vm.restablecer()
        advanceUntilIdle()

        vm.recuperarErrores.value.codigo shouldBe "Son 6 dígitos"
        vm.recuperarErrores.value.nuevaPassword shouldBe "Mínimo 8 caracteres"
        vm.recuperarErrores.value.confirmacion shouldBe "Confirma la contraseña"
        coVerify(exactly = 0) { repository.restablecerPassword(any(), any(), any()) }
    }

    @Test
    fun `restablecer valido cambia la contrasena y avisa`() = runTest {
        coEvery { repository.restablecerPassword("ana@correo.cl", "123456", "Nueva1234") } returns Unit
        val vm = vm()
        llenarRestablecer(vm)

        vm.restablecer()
        advanceUntilIdle()

        vm.uiState.value.recuperacionExitosa shouldBe true
        vm.uiState.value.mensaje shouldBe "Contraseña actualizada. Ya puedes iniciar sesión."
        vm.loginForm.value.correo shouldBe "ana@correo.cl"
        vm.recuperarForm.value.codigo shouldBe ""

        vm.consumirRecuperacionExitosa()
        vm.uiState.value.recuperacionExitosa shouldBe false
    }

    @Test
    fun `restablecer con codigo incorrecto muestra el error`() = runTest {
        coEvery { repository.restablecerPassword(any(), any(), any()) } throws CodigoInvalidoException()
        val vm = vm()
        llenarRestablecer(vm)

        vm.restablecer()
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "El código es inválido o expiró"
        vm.uiState.value.recuperacionExitosa shouldBe false
    }

    @Test
    fun `restablecer con error inesperado muestra mensaje generico`() = runTest {
        coEvery { repository.restablecerPassword(any(), any(), any()) } throws RuntimeException("boom")
        val vm = vm()
        llenarRestablecer(vm)

        vm.restablecer()
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "Ocurrió un error inesperado. Intenta nuevamente."
    }

    @Test
    fun `reiniciar formularios deja las pantallas limpias`() = runTest {
        coEvery { repository.solicitarCodigo(any()) } returns RecuperarResponse("ok", "111111")
        val vm = vm()
        vm.cambiarRecuperarCorreo("ana@correo.cl")
        vm.solicitarCodigo()
        advanceUntilIdle()
        llenarRegistro(vm)

        vm.reiniciarFormularios()

        vm.uiState.value.codigoEnviado shouldBe false
        vm.uiState.value.codigoSimulado shouldBe null
        vm.registroForm.value.nombre shouldBe ""
        vm.recuperarForm.value.correo shouldBe ""
    }
}
