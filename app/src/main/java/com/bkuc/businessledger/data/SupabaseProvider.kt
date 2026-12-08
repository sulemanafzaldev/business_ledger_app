package com.bkuc.businessledger.data

import com.bkuc.businessledger.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.auth.Auth

object SupabaseProvider {
    val client by lazy {
        val url = BuildConfig.SUPABASE_URL
        val publishableKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        check(url.isNotBlank() && publishableKey.isNotBlank()) {
            "Supabase is not configured. Set supabase.url and supabase.publishableKey in local.properties."
        }

        createSupabaseClient(
            supabaseUrl = url,
            supabaseKey = publishableKey
        ) {
            install(Postgrest)
            install(Auth)
        }
    }
}
