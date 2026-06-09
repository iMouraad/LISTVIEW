package com.uteq.myapplication.services

import com.uteq.myapplication.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Singleton para gestionar la conexión con Supabase.
 * Utiliza las credenciales configuradas en BuildConfig a través de local.properties.
 */
object SupabaseManager {
    // Sanear la URL eliminando cualquier contrabarra (/) de escape producida por local.properties
    private val sanitizedUrl = BuildConfig.SUPABASE_URL.replace("\\", "")

    val client = createSupabaseClient(
        supabaseUrl = sanitizedUrl,
        supabaseKey = BuildConfig.SUPABASE_KEY
    ) {
        install(Postgrest)
    }
}
