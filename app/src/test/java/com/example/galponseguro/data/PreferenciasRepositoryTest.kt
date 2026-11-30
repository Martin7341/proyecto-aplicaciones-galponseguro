package com.example.galponseguro.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.galponseguro.data.repository.PreferenciasRepository
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class PreferenciasRepositoryTest {

    private fun crearRepositorio(
        directorio: File,
        scope: CoroutineScope
    ): PreferenciasRepository {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { File(directorio, "test.preferences_pb") }
        )
        return PreferenciasRepository(dataStore)
    }

    @Test
    fun `sin datos guardados devuelve textos vacios`(@TempDir directorio: File) = runTest {
        val scope = CoroutineScope(UnconfinedTestDispatcher(testScheduler) + Job())
        val repositorio = crearRepositorio(directorio, scope)

        repositorio.nombre.first() shouldBe ""
        repositorio.correo.first() shouldBe ""
        scope.coroutineContext[Job]?.cancel()
    }

    @Test
    fun `guarda y recupera nombre y correo`(@TempDir directorio: File) = runTest {
        val scope = CoroutineScope(UnconfinedTestDispatcher(testScheduler) + Job())
        val repositorio = crearRepositorio(directorio, scope)

        repositorio.guardarNombre("Ana Pérez")
        repositorio.guardarCorreo("ana@correo.cl")

        repositorio.nombre.first() shouldBe "Ana Pérez"
        repositorio.correo.first() shouldBe "ana@correo.cl"
        scope.coroutineContext[Job]?.cancel()
    }
}
