package com.example.galponseguro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.galponseguro.data.model.AppException
import com.example.galponseguro.data.model.Rol
import com.example.galponseguro.data.model.Usuario
import com.example.galponseguro.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UsuariosUiState(
    val usuarios: List<Usuario> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

/** Administración de usuarios y roles (pantalla solo para el rol Administrador). */
class UsuariosViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UsuariosUiState())
    val uiState: StateFlow<UsuariosUiState> = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val lista = repository.listarUsuarios()
                _uiState.value = UsuariosUiState(usuarios = lista)
            } catch (e: AppException) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = "No fue posible cargar los usuarios") }
            }
        }
    }

    fun cambiarRol(usuario: Usuario, rol: Rol) {
        if (usuario.rol == rol) return
        viewModelScope.launch {
            try {
                val actualizado = repository.cambiarRol(usuario.id, rol)
                _uiState.update { estado ->
                    estado.copy(
                        usuarios = estado.usuarios.map { if (it.id == actualizado.id) actualizado else it },
                        error = null
                    )
                }
            } catch (e: AppException) {
                _uiState.update { it.copy(error = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "No fue posible cambiar el rol") }
            }
        }
    }

    fun eliminar(usuario: Usuario) {
        viewModelScope.launch {
            try {
                repository.eliminarUsuario(usuario.id)
                _uiState.update { estado ->
                    estado.copy(usuarios = estado.usuarios.filter { it.id != usuario.id }, error = null)
                }
            } catch (e: AppException) {
                _uiState.update { it.copy(error = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "No fue posible eliminar el usuario") }
            }
        }
    }
}
