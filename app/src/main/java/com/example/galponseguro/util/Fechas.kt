package com.example.galponseguro.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun fechaActualFormateada(): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
