package com.example.galponseguro.data

import com.example.galponseguro.data.local.AlertaDao
import com.example.galponseguro.data.model.Alerta
import com.example.galponseguro.data.model.AlertaDto
import com.example.galponseguro.data.model.AlertaRequest
import com.example.galponseguro.data.model.ClimaActual
import com.example.galponseguro.data.model.ClimaResponse
import com.example.galponseguro.data.model.Galpon
import com.example.galponseguro.data.model.GalponRequest
import com.example.galponseguro.data.remote.AlertaApi
import com.example.galponseguro.data.remote.ClimaApi
import com.example.galponseguro.data.remote.GalponApi
import com.example.galponseguro.data.repository.AlertaRepository
import com.example.galponseguro.data.repository.ClimaRepository
import com.example.galponseguro.data.repository.GalponRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.io.IOException

class GalponRepositoryTest {

    private val api = mockk<GalponApi>()
    private val repository = GalponRepository(api)

    @Test
    fun `obtener todos devuelve la lista del servidor`() = runTest {
        val lista = listOf(Galpon(1, "G1", 24.0, 55), Galpon(2, "G2", 27.0, 60))
        coEvery { api.getGalpones() } returns lista

        repository.obtenerTodos() shouldBe lista
    }

    @Test
    fun `obtener todos puede devolver lista vacia`() = runTest {
        coEvery { api.getGalpones() } returns emptyList()

        repository.obtenerTodos() shouldBe emptyList()
    }

    @Test
    fun `crear envia la peticion y devuelve el galpon creado`() = runTest {
        val request = GalponRequest("G3", 25.0, 50)
        coEvery { api.crearGalpon(request) } returns Galpon(3, "G3", 25.0, 50)

        repository.crear(request) shouldBe Galpon(3, "G3", 25.0, 50)
    }

    @Test
    fun `actualizar usa el id indicado`() = runTest {
        val request = GalponRequest("Editado", 26.0, 52)
        coEvery { api.actualizarGalpon(4, request) } returns Galpon(4, "Editado", 26.0, 52)

        repository.actualizar(4, request).nombre shouldBe "Editado"
        coVerify(exactly = 1) { api.actualizarGalpon(4, request) }
    }

    @Test
    fun `eliminar llama al servicio con el id`() = runTest {
        coEvery { api.eliminarGalpon(5) } returns Unit

        repository.eliminar(5)

        coVerify(exactly = 1) { api.eliminarGalpon(5) }
    }

    @Test
    fun `una falla de red se propaga al ViewModel`() = runTest {
        coEvery { api.getGalpones() } throws IOException("sin conexion")

        shouldThrow<IOException> { repository.obtenerTodos() }
    }
}

class AlertaRepositoryTest {

    private val api = mockk<AlertaApi>()
    private val dao = mockk<AlertaDao>(relaxUnitFun = true)
    private val repository = AlertaRepository(api, dao)

    private val dto1 = AlertaDto(1, "G1", 33.0, 60, "Crítico", "f1", false, "", "")
    private val dto2 = AlertaDto(2, "G2", 30.0, 85, "Crítico", "f2", true, "Ana", "Ventilar")

    @Test
    fun `obtener todas lee desde Room`() = runTest {
        val alertas = listOf(Alerta(1, "G1", 33.0, 60, "Crítico", "f1"))
        every { dao.obtenerTodas() } returns flowOf(alertas)

        repository.obtenerTodas().first() shouldBe alertas
    }

    @Test
    fun `refrescar guarda las alertas del servidor y limpia las que ya no existen`() = runTest {
        coEvery { api.getAlertas() } returns listOf(dto1, dto2)

        repository.refrescar()

        coVerify(exactly = 1) {
            dao.insertarTodas(
                listOf(
                    Alerta(1, "G1", 33.0, 60, "Crítico", "f1", false, "", ""),
                    Alerta(2, "G2", 30.0, 85, "Crítico", "f2", true, "Ana", "Ventilar")
                )
            )
        }
        coVerify(exactly = 1) { dao.eliminarNoIncluidas(listOf(1L, 2L)) }
    }

    @Test
    fun `refrescar con servidor vacio limpia la cache`() = runTest {
        coEvery { api.getAlertas() } returns emptyList()

        repository.refrescar()

        coVerify(exactly = 1) { dao.eliminarNoIncluidas(emptyList()) }
    }

    @Test
    fun `refrescar sin conexion no modifica la cache`() = runTest {
        coEvery { api.getAlertas() } throws IOException("sin conexion")

        shouldThrow<IOException> { repository.refrescar() }

        coVerify(exactly = 0) { dao.insertarTodas(any()) }
        coVerify(exactly = 0) { dao.eliminarNoIncluidas(any()) }
    }

    @Test
    fun `crear envia al servidor y guarda la respuesta en Room`() = runTest {
        val request = AlertaRequest("G1", 33.0, 60, "Crítico", "f1")
        coEvery { api.crearAlerta(request) } returns dto1

        repository.crear(request)

        coVerify(exactly = 1) { dao.insertar(Alerta(1, "G1", 33.0, 60, "Crítico", "f1", false, "", "")) }
    }

    @Test
    fun `crear con error no guarda nada en Room`() = runTest {
        coEvery { api.crearAlerta(any()) } throws IOException("fallo")

        shouldThrow<IOException> { repository.crear(AlertaRequest("G", 1.0, 1, "n", "f")) }

        coVerify(exactly = 0) { dao.insertar(any()) }
    }

    @Test
    fun `actualizar envia la alerta al servidor y refresca Room`() = runTest {
        val alerta = Alerta(2, "G2", 30.0, 85, "Crítico", "f2", true, "Ana", "Ventilar")
        val request = AlertaRequest("G2", 30.0, 85, "Crítico", "f2", true, "Ana", "Ventilar")
        coEvery { api.actualizarAlerta(2, request) } returns dto2

        repository.actualizar(alerta)

        coVerify(exactly = 1) { dao.insertar(alerta) }
    }

    @Test
    fun `eliminar borra en el servidor y luego en Room`() = runTest {
        val alerta = Alerta(1, "G1", 33.0, 60, "Crítico", "f1")
        coEvery { api.eliminarAlerta(1) } returns Unit

        repository.eliminar(alerta)

        coVerify(exactly = 1) { api.eliminarAlerta(1) }
        coVerify(exactly = 1) { dao.eliminar(alerta) }
    }

    @Test
    fun `eliminar con error del servidor conserva la alerta en Room`() = runTest {
        coEvery { api.eliminarAlerta(any()) } throws IOException("fallo")

        shouldThrow<IOException> { repository.eliminar(Alerta(1, "G", 1.0, 1, "n", "f")) }

        coVerify(exactly = 0) { dao.eliminar(any()) }
    }
}

class ClimaRepositoryTest {

    private val api = mockk<ClimaApi>()
    private val repository = ClimaRepository(api)

    @Test
    fun `obtener clima convierte la respuesta de Open-Meteo`() = runTest {
        coEvery {
            api.getClimaActual(-33.4, -70.6, ClimaRepository.CAMPOS_ACTUALES)
        } returns ClimaResponse(ClimaActual(15.5, 48, 9.0))

        val clima = repository.obtenerClima(-33.4, -70.6)

        clima.temperatura shouldBe 15.5
        clima.humedad shouldBe 48
        clima.viento shouldBe 9.0
    }

    @Test
    fun `obtener clima propaga la excepcion si la API falla`() = runTest {
        coEvery { api.getClimaActual(any(), any(), any()) } throws IOException("sin internet")

        shouldThrow<IOException> { repository.obtenerClima(0.0, 0.0) }
    }
}
