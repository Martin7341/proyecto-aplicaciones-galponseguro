package com.example.galponseguro.ui.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.galponseguro.data.model.Permiso
import com.example.galponseguro.data.model.Sesion
import com.example.galponseguro.ui.components.LogoGalpon
import com.example.galponseguro.ui.components.RolChip
import com.example.galponseguro.ui.screen.AccionScreen
import com.example.galponseguro.ui.screen.AlertasScreen
import com.example.galponseguro.ui.screen.GalponFormScreen
import com.example.galponseguro.ui.screen.HomeScreen
import com.example.galponseguro.ui.screen.LoginScreen
import com.example.galponseguro.ui.screen.PerfilScreen
import com.example.galponseguro.ui.screen.RecuperarScreen
import com.example.galponseguro.ui.screen.RegistroScreen
import com.example.galponseguro.ui.screen.UsuariosScreen
import com.example.galponseguro.ui.viewmodel.AlertaViewModel
import com.example.galponseguro.ui.viewmodel.AuthViewModel
import com.example.galponseguro.ui.viewmodel.CamaraGaleriaViewModel
import com.example.galponseguro.ui.viewmodel.ClimaViewModel
import com.example.galponseguro.ui.viewmodel.GalponViewModel
import com.example.galponseguro.ui.viewmodel.PerfilViewModel
import com.example.galponseguro.ui.viewmodel.SesionViewModel
import com.example.galponseguro.ui.viewmodel.UsuariosViewModel
import kotlinx.coroutines.launch

/** Navega a una pantalla principal sin apilar copias en el back stack. */
private fun NavHostController.navegarA(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

// Transiciones suaves entre pantallas (se usan en los dos NavHost)
private const val DURACION_TRANSICION = 350

private val entrada: () -> EnterTransition = {
    fadeIn(animationSpec = tween(DURACION_TRANSICION)) +
            slideInHorizontally(animationSpec = tween(DURACION_TRANSICION)) { it / 8 }
}
private val salida: () -> ExitTransition = {
    fadeOut(animationSpec = tween(DURACION_TRANSICION)) +
            slideOutHorizontally(animationSpec = tween(DURACION_TRANSICION)) { -it / 8 }
}

/** Raíz de la app: según la sesión guardada muestra carga, login o la app principal. */
@Composable
fun AppNavigation(factory: ViewModelProvider.Factory) {
    val sesionViewModel: SesionViewModel = viewModel(factory = factory)
    val estado by sesionViewModel.uiState.collectAsStateWithLifecycle()
    val sesion = estado.sesion

    Crossfade(
        targetState = when {
            estado.cargando -> 0
            sesion == null -> 1
            else -> 2
        },
        animationSpec = tween(400),
        label = "raiz"
    ) { fase ->
        when (fase) {
            0 -> PantallaCarga()
            1 -> AuthNavigation(factory = factory)
            else -> if (sesion != null) {
                PrincipalNavigation(
                    factory = factory,
                    sesion = sesion,
                    onCerrarSesion = sesionViewModel::cerrarSesion
                )
            }
        }
    }
}

@Composable
private fun PantallaCarga() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LogoGalpon()
        CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
    }
}

/** Login, registro y recuperación de contraseña (usuario sin sesión). */
@Composable
private fun AuthNavigation(factory: ViewModelProvider.Factory) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(factory = factory)

    NavHost(
        navController = navController,
        startDestination = AppRoutes.LOGIN,
        enterTransition = { entrada() },
        exitTransition = { salida() },
        popEnterTransition = { entrada() },
        popExitTransition = { salida() }
    ) {
        composable(AppRoutes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onIrRegistro = { navController.navigate(AppRoutes.REGISTRO) },
                onIrRecuperar = { navController.navigate(AppRoutes.RECUPERAR) }
            )
        }
        composable(AppRoutes.REGISTRO) {
            RegistroScreen(
                viewModel = authViewModel,
                onRegistrado = { navController.popBackStack() },
                onVolver = { navController.popBackStack() }
            )
        }
        composable(AppRoutes.RECUPERAR) {
            RecuperarScreen(
                viewModel = authViewModel,
                onRestablecida = { navController.popBackStack() },
                onVolver = { navController.popBackStack() }
            )
        }
    }
}

private data class Destino(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector,
    val permiso: Permiso?
)

private val destinos = listOf(
    Destino(AppRoutes.HOME, "Inicio", Icons.Default.Home, Permiso.VER_GALPONES),
    Destino(AppRoutes.ALERTAS, "Alertas", Icons.Default.Warning, Permiso.VER_ALERTAS),
    Destino(AppRoutes.USUARIOS, "Usuarios", Icons.Default.People, Permiso.GESTIONAR_USUARIOS),
    Destino(AppRoutes.PERFIL, "Perfil", Icons.Default.Person, null)
)

@Composable
private fun SinPermiso() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "No tienes permiso para ver esta pantalla",
            style = MaterialTheme.typography.titleMedium
        )
    }
}

/** App con sesión iniciada: menú y pantallas según los permisos del rol. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrincipalNavigation(
    factory: ViewModelProvider.Factory,
    sesion: Sesion,
    onCerrarSesion: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val usuario = sesion.usuario
    val rol = usuario.rol

    val galponViewModel: GalponViewModel = viewModel(factory = factory)
    val alertaViewModel: AlertaViewModel = viewModel(factory = factory)
    val climaViewModel: ClimaViewModel = viewModel(factory = factory)
    val imagenViewModel: CamaraGaleriaViewModel = viewModel(factory = factory)
    val perfilViewModel: PerfilViewModel = viewModel(factory = factory)
    val usuariosViewModel: UsuariosViewModel = viewModel(factory = factory)

    // Solo se muestran los destinos que el rol puede usar
    val visibles = destinos.filter { destino ->
        val permiso = destino.permiso
        permiso == null || rol.puede(permiso)
    }

    val titulo = when (currentRoute) {
        AppRoutes.ALERTAS -> "Alertas"
        AppRoutes.ACCION -> "Acción correctiva"
        AppRoutes.GALPON_FORM -> "Galpón"
        AppRoutes.PERFIL -> "Perfil"
        AppRoutes.USUARIOS -> "Usuarios"
        else -> "Inicio"
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(24.dp)) {
                    LogoGalpon(tamano = 56.dp)
                    Text(
                        text = "GalponSeguro",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(text = usuario.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(text = usuario.correo, style = MaterialTheme.typography.bodySmall)
                    RolChip(rol = rol, modifier = Modifier.padding(top = 8.dp))
                }
                visibles.forEach { destino ->
                    NavigationDrawerItem(
                        selected = currentRoute == destino.ruta,
                        onClick = {
                            navController.navegarA(destino.ruta)
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(imageVector = destino.icono, contentDescription = destino.titulo) },
                        label = { Text(destino.titulo) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
                NavigationDrawerItem(
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        onCerrarSesion()
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Cerrar sesión"
                        )
                    },
                    label = { Text("Cerrar sesión") },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(titulo) },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Abrir menú"
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    visibles.forEach { destino ->
                        NavigationBarItem(
                            selected = currentRoute == destino.ruta,
                            onClick = { navController.navegarA(destino.ruta) },
                            icon = { Icon(imageVector = destino.icono, contentDescription = destino.titulo) },
                            label = { Text(destino.titulo) }
                        )
                    }
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = AppRoutes.HOME,
                modifier = Modifier.padding(paddingValues),
                enterTransition = { entrada() },
                exitTransition = { salida() },
                popEnterTransition = { entrada() },
                popExitTransition = { salida() }
            ) {
                composable(AppRoutes.HOME) {
                    HomeScreen(
                        viewModel = galponViewModel,
                        climaViewModel = climaViewModel,
                        rol = rol,
                        onIrAlertas = { navController.navegarA(AppRoutes.ALERTAS) },
                        onNuevoGalpon = {
                            galponViewModel.iniciarNuevo()
                            navController.navigate(AppRoutes.GALPON_FORM)
                        },
                        onEditarGalpon = { galpon ->
                            galponViewModel.iniciarEdicion(galpon)
                            navController.navigate(AppRoutes.GALPON_FORM)
                        }
                    )
                }
                composable(AppRoutes.GALPON_FORM) {
                    if (rol.puede(Permiso.CREAR_GALPON) || rol.puede(Permiso.EDITAR_GALPON)) {
                        GalponFormScreen(
                            viewModel = galponViewModel,
                            onGuardado = { navController.popBackStack() }
                        )
                    } else {
                        SinPermiso()
                    }
                }
                composable(AppRoutes.ALERTAS) {
                    AlertasScreen(
                        viewModel = alertaViewModel,
                        puedeRegistrarAccion = rol.puede(Permiso.REGISTRAR_ACCION),
                        puedeEliminar = rol.puede(Permiso.ELIMINAR_ALERTA),
                        onAccionClick = { navController.navigate(AppRoutes.ACCION) }
                    )
                }
                composable(AppRoutes.ACCION) {
                    if (rol.puede(Permiso.REGISTRAR_ACCION)) {
                        AccionScreen(
                            viewModel = alertaViewModel,
                            imagenViewModel = imagenViewModel,
                            onGuardado = { navController.popBackStack() }
                        )
                    } else {
                        SinPermiso()
                    }
                }
                composable(AppRoutes.USUARIOS) {
                    if (rol.puede(Permiso.GESTIONAR_USUARIOS)) {
                        UsuariosScreen(
                            viewModel = usuariosViewModel,
                            usuarioActualId = usuario.id
                        )
                    } else {
                        SinPermiso()
                    }
                }
                composable(AppRoutes.PERFIL) {
                    PerfilScreen(
                        viewModel = perfilViewModel,
                        onCerrarSesion = onCerrarSesion
                    )
                }
            }
        }
    }
}
