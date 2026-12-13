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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.galponseguro.data.model.Permiso
import com.example.galponseguro.ui.components.CampoPassword
import com.example.galponseguro.ui.components.CampoTexto
import com.example.galponseguro.ui.components.RolChip
import com.example.galponseguro.ui.viewmodel.PerfilViewModel

@Composable
fun PerfilScreen(
    viewModel: PerfilViewModel,
    onCerrarSesion: () -> Unit
) {
    val sesion by viewModel.sesion.collectAsStateWithLifecycle()
    val formulario by viewModel.formulario.collectAsStateWithLifecycle()
    val errores by viewModel.errores.collectAsStateWithLifecycle()
    val guardado by viewModel.guardado.collectAsStateWithLifecycle()
    val cargando by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Mi perfil", style = MaterialTheme.typography.headlineSmall)

        // Tarjeta del rol: usa el polimorfismo de Rol (bienvenida, descripción y permisos de cada subclase)
        sesion?.let { actual ->
            val rol = actual.usuario.rol
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = rol.bienvenida(actual.usuario.nombre),
                        style = MaterialTheme.typography.titleMedium
                    )
                    RolChip(rol = rol)
                    Text(text = rol.descripcion, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Permisos: " + Permiso.entries.filter { rol.puede(it) }
                            .joinToString(", ") { it.name.lowercase().replace('_', ' ') },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        CampoTexto(
            valor = formulario.nombre,
            onCambio = viewModel::cambiarNombre,
            etiqueta = "Nombre",
            error = errores.nombre,
            icono = Icons.Default.Person,
            modifier = Modifier.fillMaxWidth()
        )

        CampoTexto(
            valor = formulario.correo,
            onCambio = viewModel::cambiarCorreo,
            etiqueta = "Correo electrónico",
            error = errores.correo,
            icono = Icons.Default.Email,
            teclado = KeyboardType.Email,
            modifier = Modifier.fillMaxWidth()
        )

        CampoPassword(
            valor = formulario.nuevaPassword,
            onCambio = viewModel::cambiarPassword,
            etiqueta = "Nueva contraseña (opcional)",
            error = errores.nuevaPassword,
            imeAction = ImeAction.Done,
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedVisibility(visible = error != null) {
            Text(text = error ?: "", color = MaterialTheme.colorScheme.error)
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando,
            onClick = viewModel::guardar
        ) {
            if (cargando) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Guardar perfil")
            }
        }

        AnimatedVisibility(visible = guardado) {
            Text(
                text = "Perfil guardado correctamente",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onCerrarSesion) {
            Text("Cerrar sesión")
        }
    }
}
