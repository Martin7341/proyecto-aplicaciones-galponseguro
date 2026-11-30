package com.example.galponseguro.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.galponseguro.data.model.EstadoGalpon
import com.example.galponseguro.data.model.Galpon
import com.example.galponseguro.ui.viewmodel.ClimaUiState
import com.example.galponseguro.ui.viewmodel.ClimaViewModel
import com.example.galponseguro.ui.viewmodel.GalponViewModel

@Composable
fun HomeScreen(
    viewModel: GalponViewModel,
    climaViewModel: ClimaViewModel,
    onIrAlertas: () -> Unit,
    onNuevoGalpon: () -> Unit,
    onEditarGalpon: (Galpon) -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val clima by climaViewModel.uiState.collectAsStateWithLifecycle()
    var galponAEliminar by remember { mutableStateOf<Galpon?>(null) }

    galponAEliminar?.let { galpon ->
        AlertDialog(
            onDismissRequest = { galponAEliminar = null },
            title = { Text("Eliminar galpón") },
            text = { Text("¿Eliminar ${galpon.nombre}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminar(galpon)
                        galponAEliminar = null
                    }
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { galponAEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Estado de los galpones",
            style = MaterialTheme.typography.headlineSmall
        )

        ClimaCard(state = clima, onReintentar = climaViewModel::cargarClima)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onIrAlertas, modifier = Modifier.weight(1f)) {
                Text("Avisos")
            }
            Button(onClick = onNuevoGalpon, modifier = Modifier.weight(1f)) {
                Text("Nuevo")
            }
            OutlinedButton(onClick = viewModel::cargarGalpones, modifier = Modifier.weight(1f)) {
                Text("Actualizar")
            }
        }

        estado.error?.let { mensaje ->
            Text(text = mensaje, color = MaterialTheme.colorScheme.error)
        }

        when {
            estado.isLoading && estado.galpones.isEmpty() -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Text("Cargando galpones...")
                }
            }

            estado.galpones.isEmpty() && !estado.isLoading -> {
                Text("No hay galpones registrados. Crea uno con «Nuevo».")
            }

            else -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    if (maxWidth < 600.dp) {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(items = estado.galpones, key = { it.id }) { galpon ->
                                GalponCard(
                                    galpon = galpon,
                                    onBajarTemp = { viewModel.bajarTemperatura(galpon.id) },
                                    onSubirTemp = { viewModel.subirTemperatura(galpon.id) },
                                    onBajarHum = { viewModel.bajarHumedad(galpon.id) },
                                    onSubirHum = { viewModel.subirHumedad(galpon.id) },
                                    onEditar = { onEditarGalpon(galpon) },
                                    onEliminar = { galponAEliminar = galpon }
                                )
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(items = estado.galpones, key = { it.id }) { galpon ->
                                GalponCard(
                                    galpon = galpon,
                                    onBajarTemp = { viewModel.bajarTemperatura(galpon.id) },
                                    onSubirTemp = { viewModel.subirTemperatura(galpon.id) },
                                    onBajarHum = { viewModel.bajarHumedad(galpon.id) },
                                    onSubirHum = { viewModel.subirHumedad(galpon.id) },
                                    onEditar = { onEditarGalpon(galpon) },
                                    onEliminar = { galponAEliminar = galpon }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Tarjeta con el clima exterior obtenido de la API externa (Open-Meteo). */
@Composable
fun ClimaCard(
    state: ClimaUiState,
    onReintentar: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Clima exterior (Santiago) · Open-Meteo",
                style = MaterialTheme.typography.titleMedium
            )
            val clima = state.clima
            when {
                state.isLoading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        Text("Consultando clima...")
                    }
                }

                state.error != null -> {
                    Text(text = state.error, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = onReintentar) { Text("Reintentar") }
                }

                clima != null -> {
                    Text("Temperatura: ${clima.temperatura} °C")
                    Text("Humedad: ${clima.humedad} %")
                    Text("Viento: ${clima.viento} km/h")
                }
            }
        }
    }
}

@Composable
fun GalponCard(
    galpon: Galpon,
    onBajarTemp: () -> Unit,
    onSubirTemp: () -> Unit,
    onBajarHum: () -> Unit,
    onSubirHum: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val colorEstado by animateColorAsState(
        targetValue = when (galpon.estado) {
            EstadoGalpon.NORMAL -> Color(0xFFDDF7E8)
            EstadoGalpon.ADVERTENCIA -> Color(0xFFFFF3C4)
            EstadoGalpon.CRITICO -> Color(0xFFFFD6D6)
        },
        label = "colorEstado"
    )

    val textoEstado = when (galpon.estado) {
        EstadoGalpon.NORMAL -> "Normal"
        EstadoGalpon.ADVERTENCIA -> "Advertencia"
        EstadoGalpon.CRITICO -> "Crítico"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorEstado,
            contentColor = Color.Black
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = galpon.nombre,
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = "Temperatura: ${galpon.temperatura} °C")
            Text(text = "Humedad: ${galpon.humedad} %")
            Text(text = "Estado: $textoEstado")
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onBajarTemp) { Text("Temp -1") }
                Button(onClick = onSubirTemp) { Text("Temp +1") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onBajarHum) { Text("Hum -5") }
                Button(onClick = onSubirHum) { Text("Hum +5") }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onEditar) { Text("Editar") }
                OutlinedButton(onClick = onEliminar) { Text("Eliminar") }
            }
        }
    }
}
