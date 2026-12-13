package com.example.galponseguro.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat

/** Recurso nativo 3: ubicación del dispositivo (LocationManager). Se usa para consultar el clima del lugar. */
val PERMISOS_UBICACION = arrayOf(
    Manifest.permission.ACCESS_COARSE_LOCATION,
    Manifest.permission.ACCESS_FINE_LOCATION
)

fun tienePermisoUbicacion(context: Context): Boolean =
    PERMISOS_UBICACION.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

/**
 * Entrega (latitud, longitud) o null si no hay permiso, no hay proveedor activo o no se pudo obtener.
 * Primero usa la última ubicación conocida; si no existe, pide una ubicación actual (Android 11+).
 */
@SuppressLint("MissingPermission")
fun obtenerUbicacion(context: Context, onResultado: (Pair<Double, Double>?) -> Unit) {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    if (manager == null || !tienePermisoUbicacion(context)) {
        onResultado(null)
        return
    }

    val conocida: Location? = try {
        manager.getProviders(true)
            .mapNotNull { manager.getLastKnownLocation(it) }
            .maxByOrNull { it.time }
    } catch (e: SecurityException) {
        null
    }
    if (conocida != null) {
        onResultado(conocida.latitude to conocida.longitude)
        return
    }

    val proveedor = manager.getProviders(true).firstOrNull { it != LocationManager.PASSIVE_PROVIDER }
    if (proveedor == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
        onResultado(null)
        return
    }
    try {
        manager.getCurrentLocation(proveedor, null, ContextCompat.getMainExecutor(context)) { ubicacion ->
            onResultado(ubicacion?.let { it.latitude to it.longitude })
        }
    } catch (e: SecurityException) {
        onResultado(null)
    }
}
