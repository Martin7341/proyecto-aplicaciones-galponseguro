package com.example.galponseguro.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.galponseguro.data.model.AppException
import com.example.galponseguro.data.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginFormState(
    val correo: String = "",
    val password: String = ""
)

data class LoginErrores(
    val correo: String? = null,
    val password: String? = null
)

data class RegistroFormState(
    val nombre: String = "",
    val correo: String = "",
    val password: String = "",
    val confirmacion: String = ""
)

data class RegistroErrores(
    val nombre: String? = null,
    val correo: String? = null,
    val password: String? = null,
    val confirmacion: String? = null
)

data class RecuperarFormState(
    val correo: String = "",
    val codigo: String = "",
    val nuevaPassword: String = "",
    val confirmacion: String = ""
)

data class RecuperarErrores(
    val correo: String? = null,
    val codigo: String? = null,
    val nuevaPassword: String? = null,
    val confirmacion: String? = null
)

/**
 * [mensaje] es un aviso positivo (cuenta creada, contraseña cambiada); [error] viene de la validación o del servidor.
 * [codigoSimulado] existe porque el proyecto no envía correos reales: el servicio devuelve el código en la respuesta.
 */
data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null,
    val registroExitoso: Boolean = false,
    val recuperacionExitosa: Boolean = false,
    val codigoEnviado: Boolean = false,
    val codigoSimulado: String? = null
)

/** Lógica de inicio de sesión, registro y recuperación de contraseña (sin código de interfaz). */
class AuthViewModel(
    private val repository: UsuarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _loginForm = MutableStateFlow(LoginFormState())
    val loginForm: StateFlow<LoginFormState> = _loginForm.asStateFlow()
    private val _loginErrores = MutableStateFlow(LoginErrores())
    val loginErrores: StateFlow<LoginErrores> = _loginErrores.asStateFlow()

    private val _registroForm = MutableStateFlow(RegistroFormState())
    val registroForm: StateFlow<RegistroFormState> = _registroForm.asStateFlow()
    private val _registroErrores = MutableStateFlow(RegistroErrores())
    val registroErrores: StateFlow<RegistroErrores> = _registroErrores.asStateFlow()

    private val _recuperarForm = MutableStateFlow(RecuperarFormState())
    val recuperarForm: StateFlow<RecuperarFormState> = _recuperarForm.asStateFlow()
    private val _recuperarErrores = MutableStateFlow(RecuperarErrores())
    val recuperarErrores: StateFlow<RecuperarErrores> = _recuperarErrores.asStateFlow()

    // ---------------- Login ----------------

    fun cambiarLoginCorreo(valor: String) {
        _loginForm.update { it.copy(correo = valor) }
        _uiState.update { it.copy(error = null, mensaje = null) }
    }

    fun cambiarLoginPassword(valor: String) {
        _loginForm.update { it.copy(password = valor) }
        _uiState.update { it.copy(error = null, mensaje = null) }
    }

    fun validarLogin(): Boolean {
        val f = _loginForm.value
        val errores = LoginErrores(
            correo = Validaciones.correo(f.correo),
            password = Validaciones.passwordLogin(f.password)
        )
        _loginErrores.value = errores
        return errores.correo == null && errores.password == null
    }

    /** Si todo sale bien la sesión queda guardada y la app cambia sola a la pantalla principal. */
    fun iniciarSesion() {
        if (!validarLogin()) return
        val f = _loginForm.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, mensaje = null) }
            try {
                repository.iniciarSesion(f.correo, f.password)
                _loginForm.value = LoginFormState()
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: AppException) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = MENSAJE_INESPERADO) }
            }
        }
    }

    // ---------------- Registro ----------------

    fun cambiarRegistroNombre(valor: String) {
        _registroForm.update { it.copy(nombre = valor) }
    }

    fun cambiarRegistroCorreo(valor: String) {
        _registroForm.update { it.copy(correo = valor) }
    }

    fun cambiarRegistroPassword(valor: String) {
        _registroForm.update { it.copy(password = valor) }
    }

    fun cambiarRegistroConfirmacion(valor: String) {
        _registroForm.update { it.copy(confirmacion = valor) }
    }

    fun validarRegistro(): Boolean {
        val f = _registroForm.value
        val errores = RegistroErrores(
            nombre = Validaciones.nombre(f.nombre),
            correo = Validaciones.correo(f.correo),
            password = Validaciones.passwordNueva(f.password),
            confirmacion = Validaciones.confirmacion(f.password, f.confirmacion)
        )
        _registroErrores.value = errores
        return errores.nombre == null && errores.correo == null &&
                errores.password == null && errores.confirmacion == null
    }

    fun registrar() {
        if (!validarRegistro()) return
        val f = _registroForm.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                repository.registrar(f.nombre, f.correo, f.password)
                _registroForm.value = RegistroFormState()
                _loginForm.value = LoginFormState(correo = f.correo.trim())
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        registroExitoso = true,
                        mensaje = "Cuenta creada. Ahora inicia sesión."
                    )
                }
            } catch (e: AppException) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = MENSAJE_INESPERADO) }
            }
        }
    }

    fun consumirRegistroExitoso() {
        _uiState.update { it.copy(registroExitoso = false) }
    }

    // ---------------- Recuperar contraseña ----------------

    fun cambiarRecuperarCorreo(valor: String) {
        _recuperarForm.update { it.copy(correo = valor) }
    }

    fun cambiarRecuperarCodigo(valor: String) {
        _recuperarForm.update { it.copy(codigo = valor) }
    }

    fun cambiarRecuperarPassword(valor: String) {
        _recuperarForm.update { it.copy(nuevaPassword = valor) }
    }

    fun cambiarRecuperarConfirmacion(valor: String) {
        _recuperarForm.update { it.copy(confirmacion = valor) }
    }

    /** Paso 1: pide el código de recuperación para el correo indicado. */
    fun solicitarCodigo() {
        val errorCorreo = Validaciones.correo(_recuperarForm.value.correo)
        _recuperarErrores.value = RecuperarErrores(correo = errorCorreo)
        if (errorCorreo != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val respuesta = repository.solicitarCodigo(_recuperarForm.value.correo)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        codigoEnviado = true,
                        codigoSimulado = respuesta.codigoSimulado
                    )
                }
            } catch (e: AppException) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = MENSAJE_INESPERADO) }
            }
        }
    }

    fun validarRestablecer(): Boolean {
        val f = _recuperarForm.value
        val errores = RecuperarErrores(
            correo = Validaciones.correo(f.correo),
            codigo = Validaciones.codigo(f.codigo),
            nuevaPassword = Validaciones.passwordNueva(f.nuevaPassword),
            confirmacion = Validaciones.confirmacion(f.nuevaPassword, f.confirmacion)
        )
        _recuperarErrores.value = errores
        return errores.correo == null && errores.codigo == null &&
                errores.nuevaPassword == null && errores.confirmacion == null
    }

    /** Paso 2: cambia la contraseña usando el código recibido. */
    fun restablecer() {
        if (!validarRestablecer()) return
        val f = _recuperarForm.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                repository.restablecerPassword(f.correo, f.codigo, f.nuevaPassword)
                _loginForm.value = LoginFormState(correo = f.correo.trim())
                _recuperarForm.value = RecuperarFormState()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        recuperacionExitosa = true,
                        codigoEnviado = false,
                        codigoSimulado = null,
                        mensaje = "Contraseña actualizada. Ya puedes iniciar sesión."
                    )
                }
            } catch (e: AppException) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = MENSAJE_INESPERADO) }
            }
        }
    }

    fun consumirRecuperacionExitosa() {
        _uiState.update { it.copy(recuperacionExitosa = false) }
    }

    // ---------------- Navegación entre pantallas ----------------

    /** Se llama al abrir Registro o Recuperar para partir de un formulario limpio. */
    fun reiniciarFormularios() {
        _registroForm.value = RegistroFormState()
        _registroErrores.value = RegistroErrores()
        _recuperarForm.value = RecuperarFormState()
        _recuperarErrores.value = RecuperarErrores()
        _loginErrores.value = LoginErrores()
        _uiState.update {
            it.copy(error = null, codigoEnviado = false, codigoSimulado = null)
        }
    }

    private companion object {
        const val MENSAJE_INESPERADO = "Ocurrió un error inesperado. Intenta nuevamente."
    }
}
