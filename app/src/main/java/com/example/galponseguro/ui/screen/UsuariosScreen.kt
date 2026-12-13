package com.example.galponseguro.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.galponseguro.data.model.Rol
import com.example.galponseguro.data.model.Usuario
import com.example.galponseguro.ui.components.RolChip
import com.example.galponseguro.ui.viewmodel.UsuariosViewModel

/** Solo para el Administrador: lista usuarios, cambia su rol o los elimina. */
@Composable
fun UsuariosScreen(
    viewModel: UsuariosViewModel,
    usuarioActualId: Long
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    var usuarioAEliminar by remember { mutableStateOf<Usuario?>(null) }

    LaunchedEffect(Unit) { viewModel.cargar() }

    usuarioAEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { usuarioAEliminar = null },
            title = { Text("Eliminar usuario") },
            text = { Text("¿Eliminar a ${usuario.nombre}? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.eliminar(usuario)
                        usuarioAEliminar = null
                    }
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { usuarioAEliminar = null }) { Text("Cancelar") }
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
                text = "Usuarios (${estado.usuarios.size})",
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedButton(onClick = viewModel::cargar) { Text("Actualizar") }
        }

        if (estado.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        AnimatedVisibility(visible = estado.error != null) {
            Text(text = estado.error ?: "", color = MaterialTheme.colorScheme.error)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items = estado.usuarios, key = { it.id }) { usuario ->
                TarjetaUsuario(
                    usuario = usuario,
                    esElMismo = usuario.id == usuarioActualId,
                    onCambiarRol = { rol -> viewModel.cambiarRol(usuario, rol) },
                    onEliminar = { usuarioAEliminar = usuario }
                )
            }
        }
    }
}

@Composable
private fun TarjetaUsuario(
    usuario: Usuario,
    esElMismo: Boolean,
    onCambiarRol: (Rol) -> Unit,
    onEliminar: () -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }

    Card(modifier = Modifier
        .fillMaxWidth()
        .animateContentSize()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (esElMismo) "${usuario.nombre} (tú)" else usuario.nombre,
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = usuario.correo, style = MaterialTheme.typography.bodyMedium)
            RolChip(rol = usuario.rol)
            Text(text = usuario.rol.descripcion, style = MaterialTheme.typography.bodySmall)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    OutlinedButton(onClick = { menuAbierto = true }, enabled = !esElMismo) {
                        Text("Cambiar rol")
                    }
                    DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                        Rol.todos.forEach { rol ->
                            DropdownMenuItem(
                                text = { Text(rol.titulo) },
                                onClick = {
                                    menuAbierto = false
                                    onCambiarRol(rol)
                                }
                            )
                        }
                    }
                }
                OutlinedButton(onClick = onEliminar, enabled = !esElMismo) { Text("Eliminar") }
            }
        }
    }
}
