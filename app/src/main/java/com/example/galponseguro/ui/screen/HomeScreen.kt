package com.example.galponseguro.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.galponseguro.data.model.EstadoGalpon
import com.example.galponseguro.data.model.Galpon
import com.example.galponseguro.data.model.Permiso
import com.example.galponseguro.data.model.Rol
import com.example.galponseguro.ui.components.RolChip
import com.example.galponseguro.ui.viewmodel.ClimaUiState
import com.example.galponseguro.ui.viewmodel.ClimaViewModel
import com.example.galponseguro.ui.viewmodel.GalponViewModel
import com.example.galponseguro.util.PERMISOS_UBICACION
import com.example.galponseguro.util.VibradorAlerta
import com.example.galponseguro.util.obtenerUbicacion
import com.example.galponseguro.util.tienePermisoUbicacion

@Composable
fun HomeScreen(
    viewModel: GalponViewModel,
    climaViewModel: ClimaViewModel,
    rol: Rol,
    onIrAlertas: () -> Unit,
    onNuevoGalpon: () -> Unit,
    onEditarGalpon: (Galpon) -> Unit
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val clima by climaViewModel.uiState.collectAsStateWithLifecycle()
    val eventoCritico by viewModel.eventoCritico.collectAsStateWithLifecycle()
    var galponAEliminar by remember { mutableStateOf<Galpon?>(null) }
    val contexto = LocalContext.current

    // Recurso nativo: vibración cuando un galpón pasa a Crítico
    LaunchedEffect(eventoCritico) {
        if (eventoCritico != null) {
            VibradorAlerta(contexto).vibrar()
        }
    }

    // Recurso nativo: ubicación (pide el permiso en tiempo de ejecución)
    val pedirUbicacion = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        if (resultado.values.any { it }) {
            obtenerUbicacion(contexto) { coordenadas ->
                if (coordenadas != null) {
                    climaViewModel.usarUbicacion(coordenadas.first, coordenadas.second)
                } else {
                    climaViewModel.informarAviso("No se pudo obtener tu ubicación. Activa el GPS e intenta de nuevo.")
                }
            }
        } else {
            climaViewModel.informarAviso("Sin permiso de ubicación se muestra el clima de Santiago.")
        }
    }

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

    val puedeCrear = rol.puede(Permiso.CREAR_GALPON)
    val puedeEditar = rol.puede(Permiso.EDITAR_GALPON)
    val puedeEliminar = rol.puede(Permiso.ELIMINAR_GALPON)
    val puedeMedir = rol.puede(Permiso.REGISTRAR_MEDICION)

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
                text = "Estado de los galpones",
                style = MaterialTheme.typography.headlineSmall
            )
            RolChip(rol = rol)
        }

        // Aviso animado cuando un galpón pasa a crítico (acompaña a la vibración)
        AnimatedVisibility(visible = eventoCritico != null) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(start = 16.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "¡Alerta crítica en ${eventoCritico ?: ""}!",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = viewModel::consumirEventoCritico) { Text("Entendido") }
                }
            }
        }

        ClimaCard(
            state = clima,
            onReintentar = climaViewModel::cargarClima,
            onUsarUbicacion = {
                if (tienePermisoUbicacion(contexto)) {
                    obtenerUbicacion(contexto) { coordenadas ->
                        if (coordenadas != null) {
                            climaViewModel.usarUbicacion(coordenadas.first, coordenadas.second)
                        } else {
                            climaViewModel.informarAviso("No se pudo obtener tu ubicación. Activa el GPS e intenta de nuevo.")
                        }
                    }
                } else {
                    pedirUbicacion.launch(PERMISOS_UBICACION)
                }
            },
            onUsarSantiago = climaViewModel::usarSantiago
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onIrAlertas, modifier = Modifier.weight(1f)) {
                Text("Avisos")
            }
            if (puedeCrear) {
                Button(onClick = onNuevoGalpon, modifier = Modifier.weight(1f)) {
                    Text("Nuevo")
                }
            }
            OutlinedButton(onClick = viewModel::cargarGalpones, modifier = Modifier.weight(1f)) {
                Text("Actualizar")
            }
        }

        AnimatedVisibility(visible = estado.error != null) {
            Text(text = estado.error ?: "", color = MaterialTheme.colorScheme.error)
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
                Text(
                    if (puedeCrear) "No hay galpones registrados. Crea uno con «Nuevo»."
                    else "No hay galpones registrados."
                )
            }

            else -> {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    if (maxWidth < 600.dp) {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(items = estado.galpones, key = { it.id }) { galpon ->
                                GalponCard(
                                    galpon = galpon,
                                    puedeMedir = puedeMedir,
                                    puedeEditar = puedeEditar,
                                    puedeEliminar = puedeEliminar,
                                    onBajarTemp = { viewModel.bajarTemperatura(galpon.id) },
                                    onSubirTemp = { viewModel.subirTemperatura(galpon.id) },
                                    onBajarHum = { viewModel.bajarHumedad(galpon.id) },
                                    onSubirHum = { viewModel.subirHumedad(galpon.id) },
                                    onEditar = { onEditarGalpon(galpon) },
                                    onEliminar = { galponAEliminar = galpon },
                                    modifier = Modifier.animateItem()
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
                                    puedeMedir = puedeMedir,
                                    puedeEditar = puedeEditar,
                                    puedeEliminar = puedeEliminar,
                                    onBajarTemp = { viewModel.bajarTemperatura(galpon.id) },
                                    onSubirTemp = { viewModel.subirTemperatura(galpon.id) },
                                    onBajarHum = { viewModel.bajarHumedad(galpon.id) },
                                    onSubirHum = { viewModel.subirHumedad(galpon.id) },
                                    onEditar = { onEditarGalpon(galpon) },
                                    onEliminar = { galponAEliminar = galpon },
                                    modifier = Modifier.animateItem()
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
    onReintentar: () -> Unit,
    onUsarUbicacion: () -> Unit,
    onUsarSantiago: () -> Unit
) {
    Card(modifier = Modifier
        .fillMaxWidth()
        .animateContentSize()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Clima exterior (${state.lugar}) · Open-Meteo",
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
            state.aviso?.let { aviso ->
                Text(text = aviso, style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onUsarUbicacion) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.padding(start = 4.dp))
                    Text("Mi ubicación")
                }
                TextButton(onClick = onUsarSantiago) { Text("Santiago") }
            }
        }
    }
}

@Composable
fun GalponCard(
    galpon: Galpon,
    puedeMedir: Boolean,
    puedeEditar: Boolean,
    puedeEliminar: Boolean,
    onBajarTemp: () -> Unit,
    onSubirTemp: () -> Unit,
    onBajarHum: () -> Unit,
    onSubirHum: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    modifier: Modifier = Modifier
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
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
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
            if (puedeMedir) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onBajarTemp) { Text("Temp -1") }
                    Button(onClick = onSubirTemp) { Text("Temp +1") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onBajarHum) { Text("Hum -5") }
                    Button(onClick = onSubirHum) { Text("Hum +5") }
                }
            }
            if (puedeEditar || puedeEliminar) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (puedeEditar) {
                        OutlinedButton(onClick = onEditar) { Text("Editar") }
                    }
                    if (puedeEliminar) {
                        OutlinedButton(onClick = onEliminar) { Text("Eliminar") }
                    }
                }
            }
        }
    }
}
