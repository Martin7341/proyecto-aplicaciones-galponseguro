package com.example.galponseguro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.galponseguro.data.model.Administrador
import com.example.galponseguro.data.model.Operario
import com.example.galponseguro.data.model.Rol
import com.example.galponseguro.data.model.Supervisor
import com.example.galponseguro.data.model.Veterinario
import com.example.galponseguro.ui.theme.ColorAdministrador
import com.example.galponseguro.ui.theme.ColorOperario
import com.example.galponseguro.ui.theme.ColorSupervisor
import com.example.galponseguro.ui.theme.ColorVeterinario

/** Color propio de cada rol. `when` es exhaustivo porque Rol es una clase sellada. */
fun colorDeRol(rol: Rol): Color = when (rol) {
    Administrador -> ColorAdministrador
    Supervisor -> ColorSupervisor
    Operario -> ColorOperario
    Veterinario -> ColorVeterinario
}

/** Etiqueta de color con el nombre del rol. */
@Composable
fun RolChip(rol: Rol, modifier: Modifier = Modifier) {
    Text(
        text = rol.titulo,
        style = MaterialTheme.typography.labelMedium,
        color = Color.White,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(colorDeRol(rol))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}
