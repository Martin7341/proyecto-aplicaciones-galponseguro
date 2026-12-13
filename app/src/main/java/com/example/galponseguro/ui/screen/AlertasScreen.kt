package com.example.galponseguro.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.galponseguro.data.model.Alerta
import com.example.galponseguro.ui.viewmodel.AlertaViewModel

@Composable
fun AlertasScreen(
    viewModel: AlertaViewModel,
    puedeRegistrarAccion: Boolean,
    puedeEliminar: Boolean,
    onAccionClick: () -> Unit
) {
    val alertas by viewModel.alertas.collectAsStateWithLifecycle()
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var alertaAEliminar by remember { mutableStateOf<Alerta?>(null) }

    alertaAEliminar?.let { alerta ->
        AlertDialog(
            onDismissRequest = { alertaAEliminar = null },
            title = { Text("Eliminar alerta") },
            text = { Text("¿Eliminar la alerta de ${alerta.galponNombre}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminar(alerta)
                        alertaAEliminar = null
                    }
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { alertaAEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Historial de alertas (${alertas.size})",
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedButton(onClick = viewModel::refrescar) { Text("Actualizar") }
        }

        if (estado.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        AnimatedVisibility(visible = estado.error != null) {
            Text(text = estado.error ?: "", color = MaterialTheme.colorScheme.error)
        }

        if (alertas.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "No hay alertas registradas")
                Text(text = "Sube la temperatura de un galpón en Inicio para generar una")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(items = alertas, key = { it.id }) { alerta ->
                    Card(modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                        .animateContentSize()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${alerta.galponNombre} - ${alerta.nivel}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(text = "Medición: ${alerta.temperatura} °C / ${alerta.humedad} %")
                            Text(text = "Fecha: ${alerta.fecha}")
                            Text(
                                text = "Estado: " +
                                        if (alerta.atendida) "Atendida" else "Pendiente"
                            )
                            if (alerta.atendida) {
                                Text(text = "Responsable: ${alerta.responsable}")
                                Text(text = "Acción: ${alerta.accion}")
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (puedeRegistrarAccion) {
                                    Button(
                                        onClick = {
                                            viewModel.seleccionar(alerta)
                                            onAccionClick()
                                        }
                                    ) {
                                        Text(
                                            if (alerta.atendida) "Editar acción"
                                            else "Registrar acción"
                                        )
                                    }
                                }
                                if (puedeEliminar) {
                                    OutlinedButton(onClick = { alertaAEliminar = alerta }) {
                                        Text("Eliminar")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
