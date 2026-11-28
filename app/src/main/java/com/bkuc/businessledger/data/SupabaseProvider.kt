package com.bkuc.businessledger.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.auth.Auth

object SupabaseProvider {
    val client = createSupabaseClient(
        supabaseUrl = "https://kbciankpofpbtxpinnyg.supabase.co",
        supabaseKey = "sb_publishable_Y6gBLJR3VOrcjg-1FqLABg_e2BJsDe7"
    ) {
        install(Postgrest)
        install(Auth)
    }
}