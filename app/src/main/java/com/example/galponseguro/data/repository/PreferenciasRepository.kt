package com.example.galponseguro.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Guarda el perfil del usuario en DataStore (recibe el DataStore para poder probarlo). */
class PreferenciasRepository(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val NOMBRE = stringPreferencesKey("nombre_usuario")
        private val CORREO = stringPreferencesKey("correo_usuario")
    }

    val nombre: Flow<String> = dataStore.data.map { it[NOMBRE] ?: "" }

    val correo: Flow<String> = dataStore.data.map { it[CORREO] ?: "" }

    suspend fun guardarNombre(nombre: String) {
        dataStore.edit { it[NOMBRE] = nombre }
    }

    suspend fun guardarCorreo(correo: String) {
        dataStore.edit { it[CORREO] = correo }
    }
}
