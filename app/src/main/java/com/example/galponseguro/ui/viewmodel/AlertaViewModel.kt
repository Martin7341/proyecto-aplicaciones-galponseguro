package com.example.galponseguro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.galponseguro.data.model.Alerta
import com.example.galponseguro.data.repository.AlertaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AlertaUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

data class AccionFormState(
    val responsable: String = "",
    val accion: String = ""
)

data class AccionErrores(
    val responsable: String? = null,
    val accion: String? = null
)

class AlertaViewModel(
    private val repository: AlertaRepository
) : ViewModel() {

    /** La lista sale de Room (caché); se sincroniza con el microservicio en refrescar(). */
    val alertas: StateFlow<List<Alerta>> = repository.obtenerTodas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(AlertaUiState())
    val uiState: StateFlow<AlertaUiState> = _uiState.asStateFlow()

    private val _alertaSeleccionada = MutableStateFlow<Alerta?>(null)
    val alertaSeleccionada: StateFlow<Alerta?> = _alertaSeleccionada.asStateFlow()

    private val _formulario = MutableStateFlow(AccionFormState())
    val formulario: StateFlow<AccionFormState> = _formulario.asStateFlow()

    private val _errores = MutableStateFlow(AccionErrores())
    val errores: StateFlow<AccionErrores> = _errores.asStateFlow()

    private val _accionGuardada = MutableStateFlow(false)
    val accionGuardada: StateFlow<Boolean> = _accionGuardada.asStateFlow()

    init {
        refrescar()
    }

    fun refrescar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                repository.refrescar()
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "No se pudo sincronizar con el servidor. Mostrando datos guardados."
                    )
                }
            }
        }
    }

    fun seleccionar(alerta: Alerta) {
        _alertaSeleccionada.value = alerta
        _formulario.value = AccionFormState(
            responsable = alerta.responsable,
            accion = alerta.accion
        )
        _errores.value = AccionErrores()
        _accionGuardada.value = false
        _uiState.update { it.copy(error = null) }
    }

    fun cambiarResponsable(valor: String) {
        _formulario.update { it.copy(responsable = valor) }
    }

    fun cambiarAccion(valor: String) {
        _formulario.update { it.copy(accion = valor) }
    }

    fun validarFormulario(): Boolean {
        val f = _formulario.value
        val errorResponsable = Validaciones.responsable(f.responsable)
        val errorAccion = Validaciones.accion(f.accion)
        _errores.value = AccionErrores(
            responsable = errorResponsable,
            accion = errorAccion
        )
        return errorResponsable == null && errorAccion == null
    }

    fun guardarAccion() {
        val alerta = _alertaSeleccionada.value ?: return
        if (!validarFormulario()) return

        val f = _formulario.value
        viewModelScope.launch {
            try {
                repository.actualizar(
                    alerta.copy(
                        responsable = f.responsable.trim(),
                        accion = f.accion.trim(),
                        atendida = true
                    )
                )
                _accionGuardada.value = true
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "No fue posible guardar la acción") }
            }
        }
    }

    fun consumirAccionGuardada() {
        _accionGuardada.value = false
    }

    fun eliminar(alerta: Alerta) {
        viewModelScope.launch {
            try {
                repository.eliminar(alerta)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "No fue posible eliminar la alerta") }
            }
        }
    }
}
