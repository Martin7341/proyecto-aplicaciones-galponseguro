package com.example.galponseguro.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.galponseguro.data.model.AppException
import com.example.galponseguro.data.model.Rol
import com.example.galponseguro.data.model.Sesion
import com.example.galponseguro.data.model.Usuario
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Almacenamiento LOCAL de la sesión (DataStore): el usuario sigue conectado aunque cierre la app.
 * La base de datos de usuarios y contraseñas vive SOLO en usuarios-service (almacenamiento externo).
 */
class SesionRepository(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val TOKEN = stringPreferencesKey("sesion_token")
        private val ID = longPreferencesKey("sesion_id")
        private val NOMBRE = stringPreferencesKey("sesion_nombre")
        private val CORREO = stringPreferencesKey("sesion_correo")
        private val ROL = stringPreferencesKey("sesion_rol")
    }

    /** Sesión guardada, o null si no hay (o si los datos guardados no son válidos). */
    val sesion: Flow<Sesion?> = dataStore.data.map { prefs ->
        val token = prefs[TOKEN]
        val id = prefs[ID]
        if (token.isNullOrBlank() || id == null) {
            null
        } else {
            try {
                Sesion(
                    token = token,
                    usuario = Usuario(
                        id = id,
                        nombre = prefs[NOMBRE] ?: "",
                        correo = prefs[CORREO] ?: "",
                        rol = Rol.desdeClave(prefs[ROL])
                    )
                )
            } catch (e: AppException) {
                null
            }
        }
    }

    suspend fun guardar(sesion: Sesion) {
        dataStore.edit {
            it[TOKEN] = sesion.token
            it[ID] = sesion.usuario.id
            it[NOMBRE] = sesion.usuario.nombre
            it[CORREO] = sesion.usuario.correo
            it[ROL] = sesion.usuario.rol.clave
        }
    }

    suspend fun cerrar() {
        dataStore.edit { it.clear() }
    }
}
