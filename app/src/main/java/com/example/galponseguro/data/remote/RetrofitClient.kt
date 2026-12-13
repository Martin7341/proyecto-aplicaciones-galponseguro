package com.example.galponseguro.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Configuración de Retrofit.
 * 10.0.2.2 = el PC desde el emulador. En un teléfono físico usa la IP de tu PC
 * y agrégala también en res/xml/network_security_config.xml.
 */
object RetrofitClient {

    const val URL_GALPONES = "http://10.0.2.2:8081/"
    const val URL_ALERTAS = "http://10.0.2.2:8082/"
    const val URL_USUARIOS = "http://10.0.2.2:8083/"
    const val URL_CLIMA = "https://api.open-meteo.com/"

    private fun crearRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val galponApi: GalponApi by lazy {
        crearRetrofit(URL_GALPONES).create(GalponApi::class.java)
    }

    val alertaApi: AlertaApi by lazy {
        crearRetrofit(URL_ALERTAS).create(AlertaApi::class.java)
    }

    val usuarioApi: UsuarioApi by lazy {
        crearRetrofit(URL_USUARIOS).create(UsuarioApi::class.java)
    }

    val climaApi: ClimaApi by lazy {
        crearRetrofit(URL_CLIMA).create(ClimaApi::class.java)
    }
}
