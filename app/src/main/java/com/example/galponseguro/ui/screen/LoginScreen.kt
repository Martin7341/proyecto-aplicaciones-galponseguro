package com.example.galponseguro.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.galponseguro.ui.components.CampoPassword
import com.example.galponseguro.ui.components.CampoTexto
import com.example.galponseguro.ui.components.LogoGalpon
import com.example.galponseguro.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onIrRegistro: () -> Unit,
    onIrRecuperar: () -> Unit
) {
    val form by viewModel.loginForm.collectAsStateWithLifecycle()
    val errores by viewModel.loginErrores.collectAsStateWithLifecycle()
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    // Animación de entrada del logo y el título
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(700)) +
                    slideInVertically(animationSpec = tween(700)) { -it / 2 }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LogoGalpon(tamano = 112.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "GalponSeguro",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Monitoreo y alertas para galpones avícolas",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        AnimatedVisibility(visible = estado.mensaje != null) {
            Text(
                text = estado.mensaje ?: "",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        CampoTexto(
            valor = form.correo,
            onCambio = viewModel::cambiarLoginCorreo,
            etiqueta = "Correo electrónico",
            error = errores.correo,
            icono = Icons.Default.Email,
            teclado = KeyboardType.Email,
            modifier = Modifier.fillMaxWidth()
        )

        CampoPassword(
            valor = form.password,
            onCambio = viewModel::cambiarLoginPassword,
            etiqueta = "Contraseña",
            error = errores.password,
            imeAction = ImeAction.Done,
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedVisibility(visible = estado.error != null) {
            Text(
                text = estado.error ?: "",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = viewModel::iniciarSesion,
            enabled = !estado.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (estado.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Iniciar sesión")
            }
        }

        TextButton(onClick = onIrRecuperar) { Text("¿Olvidaste tu contraseña?") }

        OutlinedButton(onClick = onIrRegistro, modifier = Modifier.fillMaxWidth()) {
            Text("Crear una cuenta")
        }
    }
}
