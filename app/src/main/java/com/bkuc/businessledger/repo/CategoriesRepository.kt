package com.bkuc.businessledger.repo

import com.bkuc.businessledger.data.Category
import com.bkuc.businessledger.data.CategoryInput
import com.bkuc.businessledger.data.SupabaseProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order


class CategoriesRepository {

    private val db get() = SupabaseProvider.client.postgrest

    suspend fun list(): List<Category> =
        db.from("categories")
            .select { order("name", Order.ASCENDING) }
            .decodeList<Category>()

    suspend fun add(input: CategoryInput) {
        db.from("categories").insert(input)
    }

    suspend fun update(id: String, input: CategoryInput) {
        db.from("categories").update(input) { filter { eq("id", id) } }
    }

    suspend fun delete(id: String) {
        db.from("categories").delete { filter { eq("id", id) } }
    }
}