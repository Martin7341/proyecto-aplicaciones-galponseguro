package com.example.galponseguro.ui

import android.graphics.Bitmap
import android.net.Uri
import com.example.galponseguro.data.model.ClimaExterno
import com.example.galponseguro.data.repository.ClimaRepository
import com.example.galponseguro.ui.viewmodel.CamaraGaleriaViewModel
import com.example.galponseguro.ui.viewmodel.ClimaViewModel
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
class ClimaViewModelTest {

    private val repository = mockk<ClimaRepository>()

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `carga el clima exterior al iniciar`() = runTest {
        val clima = ClimaExterno(15.0, 50, 8.0)
        coEvery {
            repository.obtenerClima(ClimaViewModel.SANTIAGO_LATITUD, ClimaViewModel.SANTIAGO_LONGITUD)
        } returns clima

        val vm = ClimaViewModel(repository)
        advanceUntilIdle()

        vm.uiState.value.clima shouldBe clima
        vm.uiState.value.isLoading shouldBe false
        vm.uiState.value.error shouldBe null
    }

    @Test
    fun `muestra estado de carga`() = runTest {
        coEvery { repository.obtenerClima(any(), any()) } coAnswers {
            delay(1000)
            ClimaExterno(1.0, 1, 1.0)
        }

        val vm = ClimaViewModel(repository)
        runCurrent()

        vm.uiState.value.isLoading shouldBe true
        advanceUntilIdle()
        vm.uiState.value.isLoading shouldBe false
    }

    @Test
    fun `si la API externa falla informa el error`() = runTest {
        coEvery { repository.obtenerClima(any(), any()) } throws IOException("sin internet")

        val vm = ClimaViewModel(repository)
        advanceUntilIdle()

        vm.uiState.value.error shouldBe "No fue posible obtener el clima exterior"
        vm.uiState.value.clima shouldBe null
    }

    @Test
    fun `reintentar despues de un error obtiene el clima`() = runTest {
        val clima = ClimaExterno(10.0, 40, 5.0)
        coEvery { repository.obtenerClima(any(), any()) } throws IOException("fallo") andThen clima

        val vm = ClimaViewModel(repository)
        advanceUntilIdle()
        vm.cargarClima()
        advanceUntilIdle()

        vm.uiState.value.clima shouldBe clima
        vm.uiState.value.error shouldBe null
    }

    @Test
    fun `usar ubicacion consulta las coordenadas del dispositivo`() = runTest {
        coEvery { repository.obtenerClima(any(), any()) } returns ClimaExterno(20.0, 40, 3.0)
        val vm = ClimaViewModel(repository)
        advanceUntilIdle()

        vm.usarUbicacion(-23.65, -70.4)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.obtenerClima(-23.65, -70.4) }
        vm.uiState.value.lugar shouldBe ClimaViewModel.LUGAR_UBICACION
    }

    @Test
    fun `usar Santiago vuelve a las coordenadas por defecto`() = runTest {
        coEvery { repository.obtenerClima(any(), any()) } returns ClimaExterno(20.0, 40, 3.0)
        val vm = ClimaViewModel(repository)
        vm.usarUbicacion(-23.65, -70.4)
        advanceUntilIdle()

        vm.usarSantiago()
        advanceUntilIdle()

        vm.uiState.value.lugar shouldBe ClimaViewModel.LUGAR_SANTIAGO
        coVerify(atLeast = 2) {
            repository.obtenerClima(ClimaViewModel.SANTIAGO_LATITUD, ClimaViewModel.SANTIAGO_LONGITUD)
        }
    }

    @Test
    fun `informar aviso muestra el mensaje sin perder el clima`() = runTest {
        val clima = ClimaExterno(10.0, 40, 5.0)
        coEvery { repository.obtenerClima(any(), any()) } returns clima
        val vm = ClimaViewModel(repository)
        advanceUntilIdle()

        vm.informarAviso("Sin permiso de ubicación")

        vm.uiState.value.aviso shouldBe "Sin permiso de ubicación"
        vm.uiState.value.clima shouldBe clima
    }

    @Test
    fun `usa las coordenadas indicadas`() = runTest {
        coEvery { repository.obtenerClima(-20.0, -69.0) } returns ClimaExterno(30.0, 10, 2.0)

        ClimaViewModel(repository, latitud = -20.0, longitud = -69.0)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.obtenerClima(-20.0, -69.0) }
    }
}

class CamaraGaleriaViewModelTest {

    @Test
    fun `estado inicial no tiene imagen`() {
        val vm = CamaraGaleriaViewModel()

        vm.uiState.value.bitmap shouldBe null
        vm.uiState.value.uri shouldBe null
        vm.uiState.value.origen shouldBe ""
    }

    @Test
    fun `imagen desde camara guarda el bitmap`() {
        val bitmap = mockk<Bitmap>()
        val vm = CamaraGaleriaViewModel()

        vm.imagenDesdeCamara(bitmap)

        vm.uiState.value.bitmap shouldBe bitmap
        vm.uiState.value.origen shouldBe "Cámara"
    }

    @Test
    fun `imagen desde camara nula deja el origen vacio`() {
        val vm = CamaraGaleriaViewModel()

        vm.imagenDesdeCamara(null)

        vm.uiState.value.origen shouldBe ""
    }

    @Test
    fun `imagen desde galeria guarda la uri`() {
        val uri = mockk<Uri>()
        val vm = CamaraGaleriaViewModel()

        vm.imagenDesdeGaleria(uri)

        vm.uiState.value.uri shouldBe uri
        vm.uiState.value.origen shouldBe "Galería"
    }

    @Test
    fun `imagen desde galeria nula deja el origen vacio`() {
        val vm = CamaraGaleriaViewModel()

        vm.imagenDesdeGaleria(null)

        vm.uiState.value.origen shouldBe ""
    }

    @Test
    fun `limpiar imagen vuelve al estado inicial`() {
        val vm = CamaraGaleriaViewModel()
        vm.imagenDesdeCamara(mockk<Bitmap>())

        vm.limpiarImagen()

        vm.uiState.value.bitmap shouldBe null
        vm.uiState.value.origen shouldBe ""
    }
}
