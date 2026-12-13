package com.example.galponseguro.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.galponseguro.ui.components.CampoPassword
import com.example.galponseguro.ui.components.CampoTexto
import com.example.galponseguro.ui.components.LogoGalpon
import com.example.galponseguro.ui.viewmodel.AuthViewModel

@Composable
fun RegistroScreen(
    viewModel: AuthViewModel,
    onRegistrado: () -> Unit,
    onVolver: () -> Unit
) {
    val form by viewModel.registroForm.collectAsStateWithLifecycle()
    val errores by viewModel.registroErrores.collectAsStateWithLifecycle()
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.reiniciarFormularios() }

    // Vuelve al login solo cuando usuarios-service confirmó la creación de la cuenta
    LaunchedEffect(estado.registroExitoso) {
        if (estado.registroExitoso) {
            viewModel.consumirRegistroExitoso()
            onRegistrado()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        LogoGalpon(tamano = 72.dp)
        Text(
            text = "Crear cuenta",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Las cuentas nuevas se crean como Operario. Un administrador puede cambiar tu rol.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        CampoTexto(
            valor = form.nombre,
            onCambio = viewModel::cambiarRegistroNombre,
            etiqueta = "Nombre completo",
            error = errores.nombre,
            icono = Icons.Default.Person,
            modifier = Modifier.fillMaxWidth()
        )
        CampoTexto(
            valor = form.correo,
            onCambio = viewModel::cambiarRegistroCorreo,
            etiqueta = "Correo electrónico",
            error = errores.correo,
            icono = Icons.Default.Email,
            teclado = KeyboardType.Email,
            modifier = Modifier.fillMaxWidth()
        )
        CampoPassword(
            valor = form.password,
            onCambio = viewModel::cambiarRegistroPassword,
            etiqueta = "Contraseña (mín. 8, letras y números)",
            error = errores.password,
            modifier = Modifier.fillMaxWidth()
        )
        CampoPassword(
            valor = form.confirmacion,
            onCambio = viewModel::cambiarRegistroConfirmacion,
            etiqueta = "Repite la contraseña",
            error = errores.confirmacion,
            imeAction = ImeAction.Done,
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedVisibility(visible = estado.error != null) {
            Text(
                text = estado.error ?: "",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        Button(
            onClick = viewModel::registrar,
            enabled = !estado.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            if (estado.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Registrarme")
            }
        }

        TextButton(onClick = onVolver) { Text("Ya tengo cuenta") }
    }
}
