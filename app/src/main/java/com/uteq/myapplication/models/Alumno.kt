package com.uteq.myapplication.models

import kotlinx.serialization.Serializable

@Serializable
data class Alumno(
    val id: Int = 0,
    val nombres: String = "",
    val correo: String = "",
    val telefono: String = "",
    val foto: String = "",
    val paralelo: String = ""
)
