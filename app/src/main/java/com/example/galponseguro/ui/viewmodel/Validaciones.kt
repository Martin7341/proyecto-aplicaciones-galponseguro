package com.example.galponseguro.ui.viewmodel

/** Reglas de validación de formularios en Kotlin puro (se pueden probar sin Android). */
object Validaciones {

    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    const val TEMPERATURA_MIN = -10.0
    const val TEMPERATURA_MAX = 60.0

    fun nombre(valor: String): String? = when {
        valor.isBlank() -> "El nombre es obligatorio"
        valor.trim().length < 3 -> "Mínimo 3 caracteres"
        else -> null
    }

    fun correo(valor: String): String? = when {
        valor.isBlank() -> "El correo es obligatorio"
        !EMAIL.matches(valor.trim()) -> "Correo no válido"
        else -> null
    }

    fun responsable(valor: String): String? = when {
        valor.isBlank() -> "El responsable es obligatorio"
        valor.trim().length < 3 -> "Mínimo 3 caracteres"
        else -> null
    }

    fun accion(valor: String): String? = when {
        valor.isBlank() -> "Describe la acción realizada"
        valor.trim().length < 10 -> "Mínimo 10 caracteres"
        else -> null
    }

    fun nombreGalpon(valor: String): String? = when {
        valor.isBlank() -> "El nombre del galpón es obligatorio"
        valor.trim().length < 3 -> "Mínimo 3 caracteres"
        else -> null
    }

    // ---------- Autenticación ----------

    private val CODIGO = Regex("^\\d{6}$")

    /** En el login solo se exige que no esté vacía (la regla completa se aplica al registrar). */
    fun passwordLogin(valor: String): String? =
        if (valor.isBlank()) "La contraseña es obligatoria" else null

    fun passwordNueva(valor: String): String? = when {
        valor.isBlank() -> "La contraseña es obligatoria"
        valor.length < 8 -> "Mínimo 8 caracteres"
        valor.none { it.isLetter() } || valor.none { it.isDigit() } -> "Debe incluir letras y números"
        else -> null
    }

    /** Para el perfil: la contraseña nueva es opcional, pero si se escribe debe ser válida. */
    fun passwordOpcional(valor: String): String? =
        if (valor.isEmpty()) null else passwordNueva(valor)

    fun confirmacion(password: String, confirmacion: String): String? = when {
        confirmacion.isBlank() -> "Confirma la contraseña"
        password != confirmacion -> "Las contraseñas no coinciden"
        else -> null
    }

    fun codigo(valor: String): String? = when {
        valor.isBlank() -> "El código es obligatorio"
        !CODIGO.matches(valor.trim()) -> "Son 6 dígitos"
        else -> null
    }

    fun parsearTemperatura(valor: String): Double? =
        valor.trim().replace(',', '.').toDoubleOrNull()

    fun parsearHumedad(valor: String): Int? = valor.trim().toIntOrNull()

    fun temperatura(valor: String): String? {
        if (valor.isBlank()) return "La temperatura es obligatoria"
        val numero = parsearTemperatura(valor) ?: return "Ingresa un número válido"
        return if (numero < TEMPERATURA_MIN || numero > TEMPERATURA_MAX) {
            "Debe estar entre ${TEMPERATURA_MIN.toInt()} y ${TEMPERATURA_MAX.toInt()} °C"
        } else null
    }

    fun humedad(valor: String): String? {
        if (valor.isBlank()) return "La humedad es obligatoria"
        val numero = parsearHumedad(valor) ?: return "Ingresa un número entero"
        return if (numero < 0 || numero > 100) "Debe estar entre 0 y 100 %" else null
    }
}
