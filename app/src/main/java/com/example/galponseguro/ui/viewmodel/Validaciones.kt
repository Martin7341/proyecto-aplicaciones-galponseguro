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
