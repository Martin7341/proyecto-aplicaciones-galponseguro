package com.example.galponseguro.ui

import com.example.galponseguro.ui.viewmodel.Validaciones
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class ValidacionesAuthTest {

    @Test
    fun `password de login no puede estar vacia`() {
        Validaciones.passwordLogin("") shouldBe "La contraseña es obligatoria"
        Validaciones.passwordLogin("x") shouldBe null
    }

    @Test
    fun `password nueva exige largo letras y numeros`() {
        Validaciones.passwordNueva("") shouldBe "La contraseña es obligatoria"
        Validaciones.passwordNueva("abc12") shouldBe "Mínimo 8 caracteres"
        Validaciones.passwordNueva("sololetras") shouldBe "Debe incluir letras y números"
        Validaciones.passwordNueva("12345678") shouldBe "Debe incluir letras y números"
        Validaciones.passwordNueva("Clave1234") shouldBe null
    }

    @Test
    fun `password opcional acepta vacio pero valida si se escribe`() {
        Validaciones.passwordOpcional("") shouldBe null
        Validaciones.passwordOpcional("abc") shouldBe "Mínimo 8 caracteres"
        Validaciones.passwordOpcional("Clave1234") shouldBe null
    }

    @Test
    fun `confirmacion debe coincidir`() {
        Validaciones.confirmacion("Clave1234", "") shouldBe "Confirma la contraseña"
        Validaciones.confirmacion("Clave1234", "Otra1234") shouldBe "Las contraseñas no coinciden"
        Validaciones.confirmacion("Clave1234", "Clave1234") shouldBe null
    }

    @Test
    fun `codigo debe tener 6 digitos`() {
        Validaciones.codigo("") shouldBe "El código es obligatorio"
        Validaciones.codigo("12345") shouldBe "Son 6 dígitos"
        Validaciones.codigo("12a456") shouldBe "Son 6 dígitos"
        Validaciones.codigo(" 123456 ") shouldBe null
    }
}
