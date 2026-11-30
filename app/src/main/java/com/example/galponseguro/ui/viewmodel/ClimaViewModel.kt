package com.example.galponseguro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.galponseguro.data.model.ClimaExterno
import com.example.galponseguro.data.repository.ClimaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClimaUiState(
    val clima: ClimaExterno? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

/** Estado de la API externa. Es independiente de los ViewModels de los microservicios. */
class ClimaViewModel(
    private val repository: ClimaRepository,
    private val latitud: Double = SANTIAGO_LATITUD,
    private val longitud: Double = SANTIAGO_LONGITUD
) : ViewModel() {

    companion object {
        const val SANTIAGO_LATITUD = -33.4489
        const val SANTIAGO_LONGITUD = -70.6693
    }

    private val _uiState = MutableStateFlow(ClimaUiState())
    val uiState: StateFlow<ClimaUiState> = _uiState.asStateFlow()

    init {
        cargarClima()
    }

    fun cargarClima() {
        viewModelScope.launch {
            _uiState.value = ClimaUiState(isLoading = true)
            try {
                val clima = repository.obtenerClima(latitud, longitud)
                _uiState.value = ClimaUiState(clima = clima)
            } catch (e: Exception) {
                _uiState.value = ClimaUiState(error = "No fue posible obtener el clima exterior")
            }
        }
    }
}
