package com.example.galponseguro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.galponseguro.ui.navigation.AppNavigation
import com.example.galponseguro.ui.theme.GalponSeguroTheme
import com.example.galponseguro.ui.viewmodel.AlertaViewModel
import com.example.galponseguro.ui.viewmodel.CamaraGaleriaViewModel
import com.example.galponseguro.ui.viewmodel.ClimaViewModel
import com.example.galponseguro.ui.viewmodel.GalponViewModel
import com.example.galponseguro.ui.viewmodel.PerfilViewModel

/** Fábrica de ViewModels con inyección manual de dependencias (patrón de las Guías 14 y 16). */
class AppViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(GalponViewModel::class.java) ->
                GalponViewModel(container.galponRepository, container.alertaRepository) as T

            modelClass.isAssignableFrom(AlertaViewModel::class.java) ->
                AlertaViewModel(container.alertaRepository) as T

            modelClass.isAssignableFrom(ClimaViewModel::class.java) ->
                ClimaViewModel(container.climaRepository) as T

            modelClass.isAssignableFrom(PerfilViewModel::class.java) ->
                PerfilViewModel(container.preferenciasRepository) as T

            modelClass.isAssignableFrom(CamaraGaleriaViewModel::class.java) ->
                CamaraGaleriaViewModel() as T

            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = AppContainer(this)
        val factory = AppViewModelFactory(container)

        setContent {
            GalponSeguroTheme {
                AppNavigation(factory = factory)
            }
        }
    }
}
