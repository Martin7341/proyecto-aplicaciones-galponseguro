package com.example.galponseguro

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.example.galponseguro.data.local.AppDatabase
import com.example.galponseguro.data.remote.RetrofitClient
import com.example.galponseguro.data.repository.AlertaRepository
import com.example.galponseguro.data.repository.ClimaRepository
import com.example.galponseguro.data.repository.GalponRepository
import com.example.galponseguro.data.repository.SesionRepository
import com.example.galponseguro.data.repository.UsuarioRepository

private val Context.dataStore by preferencesDataStore(name = "preferencias_usuario")

/** Inyección de dependencias manual (como en las Guías 14 y 16, sin Hilt). */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val database = AppDatabase.getDatabase(appContext)

    val galponRepository = GalponRepository(RetrofitClient.galponApi)
    val alertaRepository = AlertaRepository(RetrofitClient.alertaApi, database.alertaDao())
    val climaRepository = ClimaRepository(RetrofitClient.climaApi)
    val sesionRepository = SesionRepository(appContext.dataStore)
    val usuarioRepository = UsuarioRepository(RetrofitClient.usuarioApi, sesionRepository)
}
