package com.example.galponseguro.util

import io.kotest.matchers.string.shouldMatch
import org.junit.jupiter.api.Test

class FechasTest {

    @Test
    fun `la fecha actual usa el formato dd-MM-yyyy HH-mm`() {
        fechaActualFormateada() shouldMatch Regex("""\d{2}/\d{2}/\d{4} \d{2}:\d{2}""")
    }
}
