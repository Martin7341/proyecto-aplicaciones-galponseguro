package com.example.galponseguro.data

import com.example.galponseguro.data.model.Alerta
import com.example.galponseguro.data.model.AlertaDto
import com.example.galponseguro.data.model.AlertaRequest
import com.example.galponseguro.data.model.ClimaActual
import com.example.galponseguro.data.model.ClimaExterno
import com.example.galponseguro.data.model.ClimaResponse
import com.example.galponseguro.data.model.EstadoGalpon
import com.example.galponseguro.data.model.Galpon
import com.example.galponseguro.data.model.GalponRequest
import com.example.galponseguro.data.model.toClimaExterno
import com.example.galponseguro.data.model.Operario
import com.example.galponseguro.data.model.Sesion
import com.example.galponseguro.data.model.SesionResponse
import com.example.galponseguro.data.model.Usuario
import com.example.galponseguro.data.model.UsuarioDto
import com.example.galponseguro.data.model.toSesion
import com.example.galponseguro.data.model.toUsuario
import com.example.galponseguro.data.model.RolDesconocidoException
import io.kotest.assertions.throwables.shouldThrow
import com.example.galponseguro.data.model.toEntity
import com.example.galponseguro.data.model.toRequest
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class GalponEstadoTest {

    @Test
    fun `galpon con valores bajos es normal`() {
        Galpon(1, "G1", 24.0, 55).estado shouldBe EstadoGalpon.NORMAL
    }

    @Test
    fun `justo bajo los limites sigue siendo normal`() {
        Galpon(1, "G1", 27.9, 69).estado shouldBe EstadoGalpon.NORMAL
    }

    @Test
    fun `temperatura de 28 es advertencia`() {
        Galpon(1, "G1", 28.0, 50).estado shouldBe EstadoGalpon.ADVERTENCIA
    }

    @Test
    fun `humedad de 70 es advertencia`() {
        Galpon(1, "G1", 20.0, 70).estado shouldBe EstadoGalpon.ADVERTENCIA
    }

    @Test
    fun `temperatura de 32 es critico`() {
        Galpon(1, "G1", 32.0, 50).estado shouldBe EstadoGalpon.CRITICO
    }

    @Test
    fun `humedad de 80 es critico`() {
        Galpon(1, "G1", 20.0, 80).estado shouldBe EstadoGalpon.CRITICO
    }

    @Test
    fun `critico tiene prioridad sobre advertencia`() {
        Galpon(1, "G1", 33.0, 72).estado shouldBe EstadoGalpon.CRITICO
    }
}

class MappersTest {

    @Test
    fun `AlertaDto se convierte a entidad Room`() {
        val dto = AlertaDto(5, "Galpon 2", 33.0, 60, "Crítico", "01/01/2026 10:00", true, "Ana", "Ventilar")

        dto.toEntity() shouldBe Alerta(5, "Galpon 2", 33.0, 60, "Crítico", "01/01/2026 10:00", true, "Ana", "Ventilar")
    }

    @Test
    fun `AlertaDto con responsable y accion nulos usa texto vacio`() {
        val dto = AlertaDto(1, "G", 30.0, 50, "Crítico", "f", false, null, null)

        val entidad = dto.toEntity()

        entidad.responsable shouldBe ""
        entidad.accion shouldBe ""
    }

    @Test
    fun `Alerta se convierte a AlertaRequest sin id`() {
        val alerta = Alerta(9, "G3", 31.0, 40, "Crítico", "f", true, "Luis", "Revisar")

        alerta.toRequest() shouldBe AlertaRequest("G3", 31.0, 40, "Crítico", "f", true, "Luis", "Revisar")
    }

    @Test
    fun `Galpon se convierte a GalponRequest`() {
        Galpon(7, "Galpon X", 22.5, 48).toRequest() shouldBe GalponRequest("Galpon X", 22.5, 48)
    }

    @Test
    fun `respuesta de clima se convierte a ClimaExterno`() {
        val respuesta = ClimaResponse(ClimaActual(temperatura = 14.2, humedad = 55, viento = 7.5))

        respuesta.toClimaExterno() shouldBe ClimaExterno(14.2, 55, 7.5)
    }

    @Test
    fun `UsuarioDto se convierte a Usuario con su Rol`() {
        UsuarioDto(3, "Luis", "luis@correo.cl", "OPERARIO").toUsuario() shouldBe
                Usuario(3, "Luis", "luis@correo.cl", Operario)
    }

    @Test
    fun `SesionResponse se convierte a Sesion`() {
        val respuesta = SesionResponse("tok", UsuarioDto(3, "Luis", "luis@correo.cl", "OPERARIO"))

        respuesta.toSesion() shouldBe Sesion("tok", Usuario(3, "Luis", "luis@correo.cl", Operario))
    }

    @Test
    fun `un rol desconocido del servidor lanza excepcion`() {
        shouldThrow<RolDesconocidoException> {
            UsuarioDto(3, "Luis", "luis@correo.cl", "REY").toUsuario()
        }
    }
}
