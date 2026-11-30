package com.example.galponseguro.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.galponseguro.ui.viewmodel.GalponViewModel

/** Formulario para crear o editar un galpón (CREATE / UPDATE contra galpones-service). */
@Composable
fun GalponFormScreen(
    viewModel: GalponViewModel,
    onGuardado: () -> Unit
) {
    val formulario by viewModel.formulario.collectAsStateWithLifecycle()
    val errores by viewModel.errores.collectAsStateWithLifecycle()
    val editando by viewModel.galponEditando.collectAsStateWithLifecycle()
    val guardado by viewModel.guardado.collectAsStateWithLifecycle()
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(guardado) {
        if (guardado) {
            viewModel.consumirGuardado()
            onGuardado()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (editando == null) "Nuevo galpón" else "Editar galpón",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = formulario.nombre,
            onValueChange = viewModel::cambiarNombre,
            label = { Text("Nombre") },
            isError = errores.nombre != null,
            supportingText = { errores.nombre?.let { Text(it) } },
            trailingIcon = {
                if (errores.nombre != null) {
                    Icon(imageVector = Icons.Default.Error, contentDescription = "Error")
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formulario.temperatura,
            onValueChange = viewModel::cambiarTemperatura,
            label = { Text("Temperatura (°C)") },
            isError = errores.temperatura != null,
            supportingText = { errores.temperatura?.let { Text(it) } },
            trailingIcon = {
                if (errores.temperatura != null) {
                    Icon(imageVector = Icons.Default.Error, contentDescription = "Error")
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formulario.humedad,
            onValueChange = viewModel::cambiarHumedad,
            label = { Text("Humedad (%)") },
            isError = errores.humedad != null,
            supportingText = { errores.humedad?.let { Text(it) } },
            trailingIcon = {
                if (errores.humedad != null) {
                    Icon(imageVector = Icons.Default.Error, contentDescription = "Error")
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        estado.error?.let { mensaje ->
            Text(text = mensaje, color = MaterialTheme.colorScheme.error)
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = viewModel::guardarGalpon
        ) {
            Text(if (editando == null) "Registrar galpón" else "Guardar cambios")
        }
    }
}
