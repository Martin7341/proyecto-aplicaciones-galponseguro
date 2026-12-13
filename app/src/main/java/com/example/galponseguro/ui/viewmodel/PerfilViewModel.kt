package com.example.galponseguro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.galponseguro.data.model.AppException
import com.example.galponseguro.data.model.Sesion
import com.example.galponseguro.data.repository.SesionRepository
import com.example.galponseguro.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerfilUiState(
    val nombre: String = "",
    val correo: String = "",
    val nuevaPassword: String = ""
)

data class PerfilErrores(
    val nombre: String? = null,
    val correo: String? = null,
    val nuevaPassword: String? = null
)

/** Perfil del usuario: se edita en usuarios-service y la copia local de la sesión se actualiza (DataStore). */
class PerfilViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val sesionRepository: SesionRepository
) : ViewModel() {

    private val _sesion = MutableStateFlow<Sesion?>(null)
    val sesion: StateFlow<Sesion?> = _sesion.asStateFlow()

    private val _formulario = MutableStateFlow(PerfilUiState())
    val formulario: StateFlow<PerfilUiState> = _formulario.asStateFlow()

    private val _errores = MutableStateFlow(PerfilErrores())
    val errores: StateFlow<PerfilErrores> = _errores.asStateFlow()

    private val _guardado = MutableStateFlow(false)
    val guardado: StateFlow<Boolean> = _guardado.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        viewModelScope.launch {
            sesionRepository.sesion.collect { actual ->
                _sesion.value = actual
                if (actual != null) {
                    _formulario.value = PerfilUiState(
                        nombre = actual.usuario.nombre,
                        correo = actual.usuario.correo
                    )
                }
            }
        }
    }

    fun cambiarNombre(valor: String) {
        _formulario.update { it.copy(nombre = valor) }
        _guardado.value = false
    }

    fun cambiarCorreo(valor: String) {
        _formulario.update { it.copy(correo = valor) }
        _guardado.value = false
    }

    fun cambiarPassword(valor: String) {
        _formulario.update { it.copy(nuevaPassword = valor) }
        _guardado.value = false
    }

    fun validarFormulario(): Boolean {
        val f = _formulario.value
        val errores = PerfilErrores(
            nombre = Validaciones.nombre(f.nombre),
            correo = Validaciones.correo(f.correo),
            nuevaPassword = Validaciones.passwordOpcional(f.nuevaPassword)
        )
        _errores.value = errores
        return errores.nombre == null && errores.correo == null && errores.nuevaPassword == null
    }

    fun guardar() {
        if (!validarFormulario()) {
            _guardado.value = false
            return
        }
        val f = _formulario.value
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                usuarioRepository.actualizarPerfil(f.nombre, f.correo, f.nuevaPassword)
                _guardado.value = true
            } catch (e: AppException) {
                _error.value = e.message
                _guardado.value = false
            } catch (e: Exception) {
                _error.value = "No fue posible guardar el perfil"
                _guardado.value = false
            } finally {
                _isLoading.value = false
            }
        }
    }
}
