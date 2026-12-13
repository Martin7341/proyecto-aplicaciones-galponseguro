package com.example.galponseguro.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.galponseguro.data.model.Operario
import com.example.galponseguro.data.model.Sesion
import com.example.galponseguro.data.model.Supervisor
import com.example.galponseguro.data.model.Usuario
import com.example.galponseguro.data.repository.SesionRepository
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class SesionRepositoryTest {

    private fun crearDataStore(directorio: File, scope: CoroutineScope): DataStore<Preferences> =
        PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { File(directorio, "test.preferences_pb") }
        )

    private val sesion = Sesion("token-123", Usuario(7, "Ana Pérez", "ana@correo.cl", Supervisor))

    @Test
    fun `sin datos guardados no hay sesion`(@TempDir directorio: File) = runTest {
        val scope = CoroutineScope(UnconfinedTestDispatcher(testScheduler) + Job())
        val repositorio = SesionRepository(crearDataStore(directorio, scope))

        repositorio.sesion.first() shouldBe null
        scope.coroutineContext[Job]?.cancel()
    }

    @Test
    fun `guarda y recupera la sesion completa con su rol`(@TempDir directorio: File) = runTest {
        val scope = CoroutineScope(UnconfinedTestDispatcher(testScheduler) + Job())
        val repositorio = SesionRepository(crearDataStore(directorio, scope))

        repositorio.guardar(sesion)

        repositorio.sesion.first() shouldBe sesion
        scope.coroutineContext[Job]?.cancel()
    }

    @Test
    fun `cerrar borra la sesion guardada`(@TempDir directorio: File) = runTest {
        val scope = CoroutineScope(UnconfinedTestDispatcher(testScheduler) + Job())
        val repositorio = SesionRepository(crearDataStore(directorio, scope))
        repositorio.guardar(sesion)

        repositorio.cerrar()

        repositorio.sesion.first() shouldBe null
        scope.coroutineContext[Job]?.cancel()
    }

    @Test
    fun `guardar de nuevo reemplaza al usuario anterior`(@TempDir directorio: File) = runTest {
        val scope = CoroutineScope(UnconfinedTestDispatcher(testScheduler) + Job())
        val repositorio = SesionRepository(crearDataStore(directorio, scope))
        repositorio.guardar(sesion)
        val otra = Sesion("otro-token", Usuario(9, "Luis", "luis@correo.cl", Operario))

        repositorio.guardar(otra)

        repositorio.sesion.first() shouldBe otra
        scope.coroutineContext[Job]?.cancel()
    }

    @Test
    fun `si el rol guardado no es valido se considera sin sesion`(@TempDir directorio: File) = runTest {
        val scope = CoroutineScope(UnconfinedTestDispatcher(testScheduler) + Job())
        val dataStore = crearDataStore(directorio, scope)
        dataStore.edit {
            it[stringPreferencesKey("sesion_token")] = "token"
            it[longPreferencesKey("sesion_id")] = 1L
            it[stringPreferencesKey("sesion_rol")] = "FANTASMA"
        }
        val repositorio = SesionRepository(dataStore)

        repositorio.sesion.first() shouldBe null
        scope.coroutineContext[Job]?.cancel()
    }
}
