package com.example.galponseguro.ui

import com.example.galponseguro.ui.viewmodel.Validaciones
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class ValidacionesTest {

    // ----- nombre / responsable / galpón -----
    @Test
    fun `nombre vacio es obligatorio`() {
        Validaciones.nombre("  ") shouldBe "El nombre es obligatorio"
    }

    @Test
    fun `nombre corto es invalido`() {
        Validaciones.nombre("Al") shouldBe "Mínimo 3 caracteres"
    }

    @Test
    fun `nombre correcto no tiene error`() {
        Validaciones.nombre("Ana") shouldBe null
    }

    @Test
    fun `responsable vacio es obligatorio`() {
        Validaciones.responsable("") shouldBe "El responsable es obligatorio"
    }

    @Test
    fun `responsable corto es invalido`() {
        Validaciones.responsable("Lu") shouldBe "Mínimo 3 caracteres"
    }

    @Test
    fun `responsable correcto no tiene error`() {
        Validaciones.responsable("Luis") shouldBe null
    }

    @Test
    fun `nombre de galpon vacio es obligatorio`() {
        Validaciones.nombreGalpon("") shouldBe "El nombre del galpón es obligatorio"
    }

    @Test
    fun `nombre de galpon corto es invalido`() {
        Validaciones.nombreGalpon("G1") shouldBe "Mínimo 3 caracteres"
    }

    @Test
    fun `nombre de galpon correcto no tiene error`() {
        Validaciones.nombreGalpon("Galpón 1") shouldBe null
    }

    // ----- correo -----
    @Test
    fun `correo vacio es obligatorio`() {
        Validaciones.correo("") shouldBe "El correo es obligatorio"
    }

    @Test
    fun `correo sin arroba es invalido`() {
        Validaciones.correo("ana.correo.cl") shouldBe "Correo no válido"
    }

    @Test
    fun `correo sin dominio es invalido`() {
        Validaciones.correo("ana@correo") shouldBe "Correo no válido"
    }

    @Test
    fun `correo valido no tiene error`() {
        Validaciones.correo(" ana@correo.cl ") shouldBe null
    }

    // ----- accion -----
    @Test
    fun `accion vacia pide descripcion`() {
        Validaciones.accion("") shouldBe "Describe la acción realizada"
    }

    @Test
    fun `accion corta es invalida`() {
        Validaciones.accion("Ventilé") shouldBe "Mínimo 10 caracteres"
    }

    @Test
    fun `accion correcta no tiene error`() {
        Validaciones.accion("Se activó la ventilación") shouldBe null
    }

    // ----- temperatura -----
    @Test
    fun `temperatura vacia es obligatoria`() {
        Validaciones.temperatura("") shouldBe "La temperatura es obligatoria"
    }

    @Test
    fun `temperatura no numerica es invalida`() {
        Validaciones.temperatura("abc") shouldBe "Ingresa un número válido"
    }

    @Test
    fun `temperatura sobre el maximo es invalida`() {
        Validaciones.temperatura("61") shouldBe "Debe estar entre -10 y 60 °C"
    }

    @Test
    fun `temperatura bajo el minimo es invalida`() {
        Validaciones.temperatura("-11") shouldBe "Debe estar entre -10 y 60 °C"
    }

    @Test
    fun `temperatura con coma decimal es valida`() {
        Validaciones.temperatura("25,5") shouldBe null
    }

    @Test
    fun `parsear temperatura acepta coma y punto`() {
        Validaciones.parsearTemperatura("25,5") shouldBe 25.5
        Validaciones.parsearTemperatura("25.5") shouldBe 25.5
        Validaciones.parsearTemperatura("x") shouldBe null
    }

    // ----- humedad -----
    @Test
    fun `humedad vacia es obligatoria`() {
        Validaciones.humedad(" ") shouldBe "La humedad es obligatoria"
    }

    @Test
    fun `humedad decimal es invalida`() {
        Validaciones.humedad("55.5") shouldBe "Ingresa un número entero"
    }

    @Test
    fun `humedad fuera de rango es invalida`() {
        Validaciones.humedad("101") shouldBe "Debe estar entre 0 y 100 %"
        Validaciones.humedad("-1") shouldBe "Debe estar entre 0 y 100 %"
    }

    @Test
    fun `humedad en rango es valida`() {
        Validaciones.humedad("0") shouldBe null
        Validaciones.humedad("100") shouldBe null
    }

    @Test
    fun `parsear humedad devuelve entero o nulo`() {
        Validaciones.parsearHumedad(" 60 ") shouldBe 60
        Validaciones.parsearHumedad("a") shouldBe null
    }
}
