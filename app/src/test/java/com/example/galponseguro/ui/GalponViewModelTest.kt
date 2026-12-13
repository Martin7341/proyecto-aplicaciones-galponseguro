package com.example.galponseguro.ui

import com.example.galponseguro.data.model.AlertaRequest
import com.example.galponseguro.data.model.Galpon
import com.example.galponseguro.data.model.GalponRequest
import com.example.galponseguro.data.repository.AlertaRepository
import com.example.galponseguro.data.repository.GalponRepository
import com.example.galponseguro.ui.viewmodel.GalponViewModel
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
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
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class GalponViewModelTest {

    private val repository = mockk<GalponRepository>()
    private val alertaRepository = mockk<AlertaRepository>(relaxed = true)

    private val g1 = Galpon(1, "Galpón 1", 24.0, 55)
    private val g2 = Galpon(2, "Galpón 2", 31.0, 60)

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun crearViewModel(lista: List<Galpon> = listOf(g1, g2)): GalponViewModel {
        coEvery { repository.obtenerTodos() } returns lista
        return GalponViewModel(repository, alertaRepository) { "01/01/2026 10:00" }
    }

    // ---------------- READ ----------------

    @Test
    fun `carga los galpones al iniciar`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()

        vm.uiState.value.galpones shouldBe listOf(g1, g2)
        vm.uiState.value.isLoading shouldBe false
        vm.uiState.value.error shouldBe null
    }

    @Test
    fun `muestra estado de carga mientras espera al servidor`() = runTest {
        coEvery { repository.obtenerTodos() } coAnswers {
            delay(1000)
            listOf(g1)
        }
        val vm = GalponViewModel(repository, alertaRepository) { "f" }

        runCurrent()
        vm.uiState.value.isLoading shouldBe true

        advanceUntilIdle()
        vm.uiState.value.isLoading shouldBe false
        vm.uiState.value.galpones shouldBe listOf(g1)
    }

    @Test
    fun `muestra error si falla la carga`() = runTest {
        coEvery { repository.obtenerTodos() } throws IOException("sin conexion")
        val vm = GalponViewModel(repository, alertaRepository) { "f" }
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No fue posible cargar los galpones"
        vm.uiState.value.isLoading shouldBe false
        vm.uiState.value.galpones shouldBe emptyList()
    }

    @Test
    fun `recargar vuelve a pedir los datos`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()

        vm.cargarGalpones()
        advanceUntilIdle()

        coVerify(exactly = 2) { repository.obtenerTodos() }
    }

    // ---------------- Mediciones ----------------

    @Test
    fun `subir temperatura envia +1 grado al servidor`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        val request = slot<GalponRequest>()
        coEvery { repository.actualizar(1, capture(request)) } returns g1.copy(temperatura = 25.0)

        vm.subirTemperatura(1)
        advanceUntilIdle()

        request.captured.temperatura shouldBe 25.0
        vm.uiState.value.galpones.first { it.id == 1L }.temperatura shouldBe 25.0
    }

    @Test
    fun `bajar temperatura envia -1 grado`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        val request = slot<GalponRequest>()
        coEvery { repository.actualizar(1, capture(request)) } returns g1.copy(temperatura = 23.0)

        vm.bajarTemperatura(1)
        advanceUntilIdle()

        request.captured.temperatura shouldBe 23.0
    }

    @Test
    fun `subir humedad suma 5 y no pasa de 100`() = runTest {
        val vm = crearViewModel(listOf(g1.copy(humedad = 98)))
        advanceUntilIdle()
        val request = slot<GalponRequest>()
        coEvery { repository.actualizar(1, capture(request)) } returns g1.copy(humedad = 100)

        vm.subirHumedad(1)
        advanceUntilIdle()

        request.captured.humedad shouldBe 100
    }

    @Test
    fun `bajar humedad resta 5 y no baja de 0`() = runTest {
        val vm = crearViewModel(listOf(g1.copy(humedad = 3)))
        advanceUntilIdle()
        val request = slot<GalponRequest>()
        coEvery { repository.actualizar(1, capture(request)) } returns g1.copy(humedad = 0)

        vm.bajarHumedad(1)
        advanceUntilIdle()

        request.captured.humedad shouldBe 0
    }

    @Test
    fun `cambiar medicion de un galpon inexistente no llama al servidor`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()

        vm.subirTemperatura(99)
        advanceUntilIdle()

        coVerify(exactly = 0) { repository.actualizar(any(), any()) }
    }

    @Test
    fun `al pasar a critico se registra una alerta en el microservicio`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        coEvery { repository.actualizar(2, any()) } returns g2.copy(temperatura = 32.0)

        vm.subirTemperatura(2)
        advanceUntilIdle()

        coVerify(exactly = 1) {
            alertaRepository.crear(
                AlertaRequest(
                    galponNombre = "Galpón 2",
                    temperatura = 32.0,
                    humedad = 60,
                    nivel = "Crítico",
                    fecha = "01/01/2026 10:00"
                )
            )
        }
    }

    @Test
    fun `si ya estaba critico no se repite la alerta`() = runTest {
        val critico = Galpon(3, "Galpón 3", 33.0, 60)
        val vm = crearViewModel(listOf(critico))
        advanceUntilIdle()
        coEvery { repository.actualizar(3, any()) } returns critico.copy(temperatura = 34.0)

        vm.subirTemperatura(3)
        advanceUntilIdle()

        coVerify(exactly = 0) { alertaRepository.crear(any()) }
    }

    @Test
    fun `una medicion normal no genera alerta`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        coEvery { repository.actualizar(1, any()) } returns g1.copy(temperatura = 25.0)

        vm.subirTemperatura(1)
        advanceUntilIdle()

        coVerify(exactly = 0) { alertaRepository.crear(any()) }
    }

    @Test
    fun `error al actualizar medicion muestra mensaje y conserva el valor anterior`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        coEvery { repository.actualizar(1, any()) } throws IOException("fallo")

        vm.subirTemperatura(1)
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No fue posible actualizar la medición"
        vm.uiState.value.galpones.first { it.id == 1L }.temperatura shouldBe 24.0
    }

    @Test
    fun `error al registrar la alerta muestra mensaje`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        coEvery { repository.actualizar(2, any()) } returns g2.copy(temperatura = 32.0)
        coEvery { alertaRepository.crear(any()) } throws IOException("fallo")

        vm.subirTemperatura(2)
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No fue posible registrar la alerta"
    }

    // ---------------- CREATE ----------------

    @Test
    fun `crear galpon valido lo agrega a la lista y marca guardado`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        coEvery { repository.crear(GalponRequest("Galpón 3", 25.5, 60)) } returns Galpon(3, "Galpón 3", 25.5, 60)

        vm.iniciarNuevo()
        vm.cambiarNombre("  Galpón 3 ")
        vm.cambiarTemperatura("25,5")
        vm.cambiarHumedad("60")
        vm.guardarGalpon()
        advanceUntilIdle()

        vm.uiState.value.galpones.size shouldBe 3
        vm.uiState.value.galpones.last().nombre shouldBe "Galpón 3"
        vm.guardado.value shouldBe true
    }

    @Test
    fun `formulario invalido muestra errores y no llama al servidor`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()

        vm.iniciarNuevo()
        vm.cambiarNombre("")
        vm.cambiarTemperatura("abc")
        vm.cambiarHumedad("200")
        vm.guardarGalpon()
        advanceUntilIdle()

        vm.errores.value.nombre shouldBe "El nombre del galpón es obligatorio"
        vm.errores.value.temperatura shouldBe "Ingresa un número válido"
        vm.errores.value.humedad shouldBe "Debe estar entre 0 y 100 %"
        vm.guardado.value shouldBe false
        coVerify(exactly = 0) { repository.crear(any()) }
    }

    @Test
    fun `error del servidor al crear muestra mensaje y no marca guardado`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        coEvery { repository.crear(any()) } throws IOException("fallo")

        vm.iniciarNuevo()
        vm.cambiarNombre("Galpón 4")
        vm.cambiarTemperatura("20")
        vm.cambiarHumedad("50")
        vm.guardarGalpon()
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No fue posible guardar el galpón"
        vm.guardado.value shouldBe false
    }

    @Test
    fun `iniciar nuevo limpia el formulario`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        vm.cambiarNombre("algo")

        vm.iniciarNuevo()

        vm.formulario.value.nombre shouldBe ""
        vm.galponEditando.value shouldBe null
    }

    // ---------------- UPDATE ----------------

    @Test
    fun `iniciar edicion carga los datos del galpon en el formulario`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()

        vm.iniciarEdicion(g1)

        vm.galponEditando.value shouldBe g1
        vm.formulario.value.nombre shouldBe "Galpón 1"
        vm.formulario.value.temperatura shouldBe "24.0"
        vm.formulario.value.humedad shouldBe "55"
    }

    @Test
    fun `editar galpon reemplaza el elemento de la lista`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        coEvery { repository.actualizar(1, GalponRequest("Galpón Norte", 24.0, 55)) } returns
                Galpon(1, "Galpón Norte", 24.0, 55)

        vm.iniciarEdicion(g1)
        vm.cambiarNombre("Galpón Norte")
        vm.guardarGalpon()
        advanceUntilIdle()

        vm.uiState.value.galpones.first { it.id == 1L }.nombre shouldBe "Galpón Norte"
        vm.uiState.value.galpones.size shouldBe 2
        vm.guardado.value shouldBe true
    }

    @Test
    fun `consumir guardado reinicia la bandera`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        coEvery { repository.crear(any()) } returns Galpon(9, "Galpón 9", 20.0, 50)
        vm.iniciarNuevo()
        vm.cambiarNombre("Galpón 9")
        vm.cambiarTemperatura("20")
        vm.cambiarHumedad("50")
        vm.guardarGalpon()
        advanceUntilIdle()

        vm.consumirGuardado()

        vm.guardado.value shouldBe false
    }

    // ---------------- DELETE ----------------

    @Test
    fun `eliminar galpon lo quita de la lista`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        coEvery { repository.eliminar(1) } returns Unit

        vm.eliminar(g1)
        advanceUntilIdle()

        vm.uiState.value.galpones shouldBe listOf(g2)
    }

    @Test
    fun `error al eliminar conserva la lista y muestra mensaje`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        coEvery { repository.eliminar(1) } throws IOException("fallo")

        vm.eliminar(g1)
        advanceUntilIdle()

        vm.uiState.value.galpones.size shouldBe 2
        vm.uiState.value.error shouldBe "No fue posible eliminar el galpón"
    }

    // ---------------- Evento de alerta crítica (vibración en la pantalla) ----------------

    @Test
    fun `al pasar a critico se publica el evento para vibrar`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        coEvery { repository.actualizar(2, any()) } returns g2.copy(temperatura = 32.0)

        vm.subirTemperatura(2)
        advanceUntilIdle()

        vm.eventoCritico.value shouldBe "Galpón 2"
    }

    @Test
    fun `consumir el evento critico lo limpia`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        coEvery { repository.actualizar(2, any()) } returns g2.copy(temperatura = 32.0)
        vm.subirTemperatura(2)
        advanceUntilIdle()

        vm.consumirEventoCritico()

        vm.eventoCritico.value shouldBe null
    }

    @Test
    fun `una medicion normal no publica evento critico`() = runTest {
        val vm = crearViewModel()
        advanceUntilIdle()
        coEvery { repository.actualizar(1, any()) } returns g1.copy(temperatura = 25.0)

        vm.subirTemperatura(1)
        advanceUntilIdle()

        vm.eventoCritico.value shouldBe null
    }
}
