package com.example.galponseguro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.galponseguro.data.model.ClimaExterno
import com.example.galponseguro.data.repository.ClimaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** [lugar] indica de dónde es el clima; [aviso] es un mensaje informativo (por ejemplo, ubicación no disponible). */
data class ClimaUiState(
    val clima: ClimaExterno? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val lugar: String = ClimaViewModel.LUGAR_SANTIAGO,
    val aviso: String? = null
)

/** Estado de la API externa. Es independiente de los ViewModels de los microservicios. */
class ClimaViewModel(
    private val repository: ClimaRepository,
    latitud: Double = SANTIAGO_LATITUD,
    longitud: Double = SANTIAGO_LONGITUD
) : ViewModel() {

    companion object {
        const val SANTIAGO_LATITUD = -33.4489
        const val SANTIAGO_LONGITUD = -70.6693
        const val LUGAR_SANTIAGO = "Santiago"
        const val LUGAR_UBICACION = "Tu ubicación"
    }

    private var latitudActual = latitud
    private var longitudActual = longitud
    private var lugarActual = LUGAR_SANTIAGO

    private val _uiState = MutableStateFlow(ClimaUiState())
    val uiState: StateFlow<ClimaUiState> = _uiState.asStateFlow()

    init {
        cargarClima()
    }

    fun cargarClima() {
        viewModelScope.launch {
            _uiState.value = ClimaUiState(isLoading = true, lugar = lugarActual)
            try {
                val clima = repository.obtenerClima(latitudActual, longitudActual)
                _uiState.value = ClimaUiState(clima = clima, lugar = lugarActual)
            } catch (e: Exception) {
                _uiState.value = ClimaUiState(
                    error = "No fue posible obtener el clima exterior",
                    lugar = lugarActual
                )
            }
        }
    }

    /** Recurso nativo (ubicación): consulta el clima de las coordenadas del dispositivo. */
    fun usarUbicacion(latitud: Double, longitud: Double) {
        latitudActual = latitud
        longitudActual = longitud
        lugarActual = LUGAR_UBICACION
        cargarClima()
    }

    fun usarSantiago() {
        latitudActual = SANTIAGO_LATITUD
        longitudActual = SANTIAGO_LONGITUD
        lugarActual = LUGAR_SANTIAGO
        cargarClima()
    }

    fun informarAviso(texto: String) {
        _uiState.update { it.copy(aviso = texto) }
    }
}
