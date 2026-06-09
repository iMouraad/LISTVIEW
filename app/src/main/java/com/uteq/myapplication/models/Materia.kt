package com.uteq.myapplication.models

import kotlinx.serialization.Serializable

/**
 * Modelo de datos para la tabla 'materias' de Supabase.
 */
@Serializable
data class Materia(
    val id: Long? = null,
    val nombre: String? = null,
    val nivel: Int? = null
)
