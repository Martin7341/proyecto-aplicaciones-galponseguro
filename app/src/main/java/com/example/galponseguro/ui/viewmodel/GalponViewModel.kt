package com.example.galponseguro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.galponseguro.data.model.AlertaRequest
import com.example.galponseguro.data.model.EstadoGalpon
import com.example.galponseguro.data.model.Galpon
import com.example.galponseguro.data.model.GalponRequest
import com.example.galponseguro.data.model.toRequest
import com.example.galponseguro.data.repository.AlertaRepository
import com.example.galponseguro.data.repository.GalponRepository
import com.example.galponseguro.util.fechaActualFormateada
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GalponUiState(
    val galpones: List<Galpon> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

data class GalponFormState(
    val nombre: String = "",
    val temperatura: String = "",
    val humedad: String = ""
)

data class GalponFormErrores(
    val nombre: String? = null,
    val temperatura: String? = null,
    val humedad: String? = null
)

class GalponViewModel(
    private val repository: GalponRepository,
    private val alertaRepository: AlertaRepository,
    private val fechaActual: () -> String = ::fechaActualFormateada
) : ViewModel() {

    private val _uiState = MutableStateFlow(GalponUiState())
    val uiState: StateFlow<GalponUiState> = _uiState.asStateFlow()

    private val _formulario = MutableStateFlow(GalponFormState())
    val formulario: StateFlow<GalponFormState> = _formulario.asStateFlow()

    private val _errores = MutableStateFlow(GalponFormErrores())
    val errores: StateFlow<GalponFormErrores> = _errores.asStateFlow()

    private val _galponEditando = MutableStateFlow<Galpon?>(null)
    val galponEditando: StateFlow<Galpon?> = _galponEditando.asStateFlow()

    private val _guardado = MutableStateFlow(false)
    val guardado: StateFlow<Boolean> = _guardado.asStateFlow()

    /** Nombre del galpón que acaba de pasar a Crítico. La pantalla lo usa para vibrar y avisar. */
    private val _eventoCritico = MutableStateFlow<String?>(null)
    val eventoCritico: StateFlow<String?> = _eventoCritico.asStateFlow()

    init {
        cargarGalpones()
    }

    // ---------------- READ ----------------

    fun cargarGalpones() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val lista = repository.obtenerTodos()
                _uiState.value = GalponUiState(galpones = lista)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = "No fue posible cargar los galpones")
                }
            }
        }
    }

    // ---------------- Mediciones (UPDATE) ----------------

    fun subirTemperatura(id: Long) = cambiarMedicion(id, 1.0, 0)

    fun bajarTemperatura(id: Long) = cambiarMedicion(id, -1.0, 0)

    fun subirHumedad(id: Long) = cambiarMedicion(id, 0.0, 5)

    fun bajarHumedad(id: Long) = cambiarMedicion(id, 0.0, -5)

    private fun cambiarMedicion(id: Long, cambioTemp: Double, cambioHum: Int) {
        val actual = _uiState.value.galpones.firstOrNull { it.id == id } ?: return

        val nuevo = actual.copy(
            temperatura = actual.temperatura + cambioTemp,
            humedad = (actual.humedad + cambioHum).coerceIn(0, 100)
        )

        viewModelScope.launch {
            try {
                val actualizado = repository.actualizar(id, nuevo.toRequest())
                reemplazarEnLista(actualizado)
                if (actualizado.estado == EstadoGalpon.CRITICO &&
                    actual.estado != EstadoGalpon.CRITICO
                ) {
                    generarAlerta(actualizado)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "No fue posible actualizar la medición") }
            }
        }
    }

    private suspend fun generarAlerta(galpon: Galpon) {
        try {
            alertaRepository.crear(
                AlertaRequest(
                    galponNombre = galpon.nombre,
                    temperatura = galpon.temperatura,
                    humedad = galpon.humedad,
                    nivel = "Crítico",
                    fecha = fechaActual()
                )
            )
            _eventoCritico.value = galpon.nombre
        } catch (e: Exception) {
            _uiState.update { it.copy(error = "No fue posible registrar la alerta") }
        }
    }

    private fun reemplazarEnLista(galpon: Galpon) {
        _uiState.update { estado ->
            estado.copy(
                galpones = estado.galpones.map { if (it.id == galpon.id) galpon else it },
                error = null
            )
        }
    }

    // ---------------- Formulario (CREATE / UPDATE) ----------------

    fun iniciarNuevo() {
        _galponEditando.value = null
        _formulario.value = GalponFormState()
        _errores.value = GalponFormErrores()
        _guardado.value = false
        _uiState.update { it.copy(error = null) }
    }

    fun iniciarEdicion(galpon: Galpon) {
        _galponEditando.value = galpon
        _formulario.value = GalponFormState(
            nombre = galpon.nombre,
            temperatura = galpon.temperatura.toString(),
            humedad = galpon.humedad.toString()
        )
        _errores.value = GalponFormErrores()
        _guardado.value = false
        _uiState.update { it.copy(error = null) }
    }

    fun cambiarNombre(valor: String) {
        _formulario.update { it.copy(nombre = valor) }
    }

    fun cambiarTemperatura(valor: String) {
        _formulario.update { it.copy(temperatura = valor) }
    }

    fun cambiarHumedad(valor: String) {
        _formulario.update { it.copy(humedad = valor) }
    }

    fun validarFormulario(): Boolean {
        val f = _formulario.value
        val errores = GalponFormErrores(
            nombre = Validaciones.nombreGalpon(f.nombre),
            temperatura = Validaciones.temperatura(f.temperatura),
            humedad = Validaciones.humedad(f.humedad)
        )
        _errores.value = errores
        return errores.nombre == null && errores.temperatura == null && errores.humedad == null
    }

    fun guardarGalpon() {
        if (!validarFormulario()) return

        val f = _formulario.value
        val request = GalponRequest(
            nombre = f.nombre.trim(),
            temperatura = Validaciones.parsearTemperatura(f.temperatura) ?: return,
            humedad = Validaciones.parsearHumedad(f.humedad) ?: return
        )
        val editando = _galponEditando.value

        viewModelScope.launch {
            try {
                if (editando == null) {
                    val creado = repository.crear(request)
                    _uiState.update { it.copy(galpones = it.galpones + creado, error = null) }
                } else {
                    val actualizado = repository.actualizar(editando.id, request)
                    reemplazarEnLista(actualizado)
                }
                _guardado.value = true
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "No fue posible guardar el galpón") }
            }
        }
    }

    fun consumirEventoCritico() {
        _eventoCritico.value = null
    }

    fun consumirGuardado() {
        _guardado.value = false
    }

    // ---------------- DELETE ----------------

    fun eliminar(galpon: Galpon) {
        viewModelScope.launch {
            try {
                repository.eliminar(galpon.id)
                _uiState.update { estado ->
                    estado.copy(
                        galpones = estado.galpones.filter { it.id != galpon.id },
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "No fue posible eliminar el galpón") }
            }
        }
    }
}
