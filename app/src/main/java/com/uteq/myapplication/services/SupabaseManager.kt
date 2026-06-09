package com.uteq.myapplication.services

import com.uteq.myapplication.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

/**
 * Singleton para gestionar la conexión con Supabase.
 * Utiliza las credenciales configuradas en BuildConfig a través de local.properties.
 */
object SupabaseManager {
    val client = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_KEY
    ) {
        install(Postgrest)
    }
}
