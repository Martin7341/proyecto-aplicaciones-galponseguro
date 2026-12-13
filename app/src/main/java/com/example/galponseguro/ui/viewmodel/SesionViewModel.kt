package com.example.galponseguro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.galponseguro.data.model.Sesion
import com.example.galponseguro.data.repository.SesionRepository
import com.example.galponseguro.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** [cargando] es true solo mientras se lee la sesión guardada en DataStore al abrir la app. */
data class SesionUiState(
    val cargando: Boolean = true,
    val sesion: Sesion? = null
)

/** Decide si la app muestra el login o la pantalla principal. */
class SesionViewModel(
    private val usuarioRepository: UsuarioRepository,
    sesionRepository: SesionRepository
) : ViewModel() {

    val uiState: StateFlow<SesionUiState> = sesionRepository.sesion
        .map { SesionUiState(cargando = false, sesion = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = SesionUiState()
        )

    fun cerrarSesion() {
        viewModelScope.launch {
            usuarioRepository.cerrarSesion()
        }
    }
}
