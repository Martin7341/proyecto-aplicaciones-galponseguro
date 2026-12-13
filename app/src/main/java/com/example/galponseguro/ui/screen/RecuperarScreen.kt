package com.example.galponseguro.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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

/** Recuperar contraseña en 2 pasos: 1) pedir el código con el correo, 2) escribir código y nueva contraseña. */
@Composable
fun RecuperarScreen(
    viewModel: AuthViewModel,
    onRestablecida: () -> Unit,
    onVolver: () -> Unit
) {
    val form by viewModel.recuperarForm.collectAsStateWithLifecycle()
    val errores by viewModel.recuperarErrores.collectAsStateWithLifecycle()
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.reiniciarFormularios() }

    LaunchedEffect(estado.recuperacionExitosa) {
        if (estado.recuperacionExitosa) {
            viewModel.consumirRecuperacionExitosa()
            onRestablecida()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .animateContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        LogoGalpon(tamano = 72.dp)
        Text(
            text = "Recuperar contraseña",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = if (estado.codigoEnviado) "Paso 2 de 2: ingresa el código y tu nueva contraseña"
            else "Paso 1 de 2: escribe tu correo para generar un código",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        CampoTexto(
            valor = form.correo,
            onCambio = viewModel::cambiarRecuperarCorreo,
            etiqueta = "Correo electrónico",
            error = errores.correo,
            icono = Icons.Default.Email,
            teclado = KeyboardType.Email,
            imeAction = if (estado.codigoEnviado) ImeAction.Next else ImeAction.Done,
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedVisibility(visible = estado.codigoEnviado) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Código de recuperación: ${estado.codigoSimulado ?: ""}",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Simulación: como el proyecto no envía correos reales, el código se muestra aquí. Vale 15 minutos.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                CampoTexto(
                    valor = form.codigo,
                    onCambio = viewModel::cambiarRecuperarCodigo,
                    etiqueta = "Código de 6 dígitos",
                    error = errores.codigo,
                    icono = Icons.Default.Lock,
                    teclado = KeyboardType.Number,
                    modifier = Modifier.fillMaxWidth()
                )
                CampoPassword(
                    valor = form.nuevaPassword,
                    onCambio = viewModel::cambiarRecuperarPassword,
                    etiqueta = "Nueva contraseña",
                    error = errores.nuevaPassword,
                    modifier = Modifier.fillMaxWidth()
                )
                CampoPassword(
                    valor = form.confirmacion,
                    onCambio = viewModel::cambiarRecuperarConfirmacion,
                    etiqueta = "Repite la nueva contraseña",
                    error = errores.confirmacion,
                    imeAction = ImeAction.Done,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        AnimatedVisibility(visible = estado.error != null) {
            Text(
                text = estado.error ?: "",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        Button(
            onClick = if (estado.codigoEnviado) viewModel::restablecer else viewModel::solicitarCodigo,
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
                Text(if (estado.codigoEnviado) "Cambiar contraseña" else "Generar código")
            }
        }

        TextButton(onClick = onVolver) { Text("Volver al inicio de sesión") }
    }
}
