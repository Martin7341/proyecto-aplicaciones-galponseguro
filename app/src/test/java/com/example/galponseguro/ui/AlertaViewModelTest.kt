package com.example.galponseguro.ui

import com.example.galponseguro.data.model.Alerta
import com.example.galponseguro.data.repository.AlertaRepository
import com.example.galponseguro.ui.viewmodel.AlertaViewModel
import io.kotest.matchers.shouldBe
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AlertaViewModelTest {

    private val repository = mockk<AlertaRepository>()
    private val pendiente = Alerta(1, "Galpón 1", 33.0, 60, "Crítico", "01/01/2026 10:00")

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun crearViewModel(alertas: List<Alerta> = listOf(pendiente)): AlertaViewModel {
        every { repository.obtenerTodas() } returns flowOf(alertas)
        coEvery { repository.refrescar() } just Runs
        return AlertaViewModel(repository)
    }

    // ---------------- READ ----------------

    @Test
    fun `expone las alertas guardadas en Room`() = runTest {
        val vm = crearViewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.alertas.collect {} }
        advanceUntilIdle()

        vm.alertas.value shouldBe listOf(pendiente)
    }

    @Test
    fun `sincroniza con el servidor al iniciar`() = runTest {
        crearViewModel()
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.refrescar() }
    }

    @Test
    fun `muestra progreso mientras sincroniza`() = runTest {
        every { repository.obtenerTodas() } returns flowOf(emptyList())
        coEvery { repository.refrescar() } coAnswers { delay(1000) }
        val vm = AlertaViewModel(repository)

        runCurrent()
        vm.uiState.value.isLoading shouldBe true

        advanceUntilIdle()
        vm.uiState.value.isLoading shouldBe false
        vm.uiState.value.error shouldBe null
    }

    @Test
    fun `sin conexion informa el error pero conserva los datos locales`() = runTest {
        every { repository.obtenerTodas() } returns flowOf(listOf(pendiente))
        coEvery { repository.refrescar() } throws IOException("sin conexion")
        val vm = AlertaViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.alertas.collect {} }
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No se pudo sincronizar con el servidor. Mostrando datos guardados."
        vm.uiState.value.isLoading shouldBe false
        vm.alertas.value shouldBe listOf(pendiente)
    }

    // ---------------- Formulario de acción ----------------

    @Test
    fun `seleccionar una alerta carga su responsable y accion en el formulario`() = runTest {
        val vm = crearViewModel()
        val atendida = pendiente.copy(atendida = true, responsable = "Ana", accion = "Se ventiló el galpón")

        vm.seleccionar(atendida)

        vm.alertaSeleccionada.value shouldBe atendida
        vm.formulario.value.responsable shouldBe "Ana"
        vm.formulario.value.accion shouldBe "Se ventiló el galpón"
    }

    @Test
    fun `validar formulario vacio informa ambos errores`() = runTest {
        val vm = crearViewModel()
        vm.seleccionar(pendiente)

        vm.validarFormulario() shouldBe false

        vm.errores.value.responsable shouldBe "El responsable es obligatorio"
        vm.errores.value.accion shouldBe "Describe la acción realizada"
    }

    @Test
    fun `validar formulario correcto no informa errores`() = runTest {
        val vm = crearViewModel()
        vm.seleccionar(pendiente)
        vm.cambiarResponsable("Ana")
        vm.cambiarAccion("Se activó la ventilación")

        vm.validarFormulario() shouldBe true

        vm.errores.value.responsable shouldBe null
        vm.errores.value.accion shouldBe null
    }

    // ---------------- UPDATE ----------------

    @Test
    fun `guardar accion valida actualiza la alerta como atendida`() = runTest {
        val vm = crearViewModel()
        coEvery { repository.actualizar(any()) } just Runs
        vm.seleccionar(pendiente)
        vm.cambiarResponsable("  Ana  ")
        vm.cambiarAccion("Se activó la ventilación")

        vm.guardarAccion()
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.actualizar(
                pendiente.copy(
                    responsable = "Ana",
                    accion = "Se activó la ventilación",
                    atendida = true
                )
            )
        }
        vm.accionGuardada.value shouldBe true
    }

    @Test
    fun `guardar accion invalida no llama al servidor`() = runTest {
        val vm = crearViewModel()
        vm.seleccionar(pendiente)
        vm.cambiarResponsable("A")

        vm.guardarAccion()
        advanceUntilIdle()

        coVerify(exactly = 0) { repository.actualizar(any()) }
        vm.accionGuardada.value shouldBe false
    }

    @Test
    fun `guardar sin alerta seleccionada no hace nada`() = runTest {
        val vm = crearViewModel()

        vm.guardarAccion()
        advanceUntilIdle()

        coVerify(exactly = 0) { repository.actualizar(any()) }
    }

    @Test
    fun `error del servidor al guardar accion muestra mensaje`() = runTest {
        val vm = crearViewModel()
        coEvery { repository.actualizar(any()) } throws IOException("fallo")
        vm.seleccionar(pendiente)
        vm.cambiarResponsable("Ana")
        vm.cambiarAccion("Se activó la ventilación")

        vm.guardarAccion()
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No fue posible guardar la acción"
        vm.accionGuardada.value shouldBe false
    }

    @Test
    fun `consumir accion guardada reinicia la bandera`() = runTest {
        val vm = crearViewModel()
        coEvery { repository.actualizar(any()) } just Runs
        vm.seleccionar(pendiente)
        vm.cambiarResponsable("Ana")
        vm.cambiarAccion("Se activó la ventilación")
        vm.guardarAccion()
        advanceUntilIdle()

        vm.consumirAccionGuardada()

        vm.accionGuardada.value shouldBe false
    }

    // ---------------- DELETE ----------------

    @Test
    fun `eliminar alerta llama al repositorio`() = runTest {
        val vm = crearViewModel()
        coEvery { repository.eliminar(pendiente) } just Runs

        vm.eliminar(pendiente)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.eliminar(pendiente) }
    }

    @Test
    fun `error al eliminar muestra mensaje`() = runTest {
        val vm = crearViewModel()
        coEvery { repository.eliminar(any()) } throws IOException("fallo")

        vm.eliminar(pendiente)
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No fue posible eliminar la alerta"
    }
}
