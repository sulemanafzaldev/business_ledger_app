package com.bkuc.businessledger.repo


import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.ProductInput
import com.bkuc.businessledger.data.SupabaseProvider
import io.github.jan.supabase.postgrest.postgrest

class ProductsRepository {

    private val db get() = SupabaseProvider.client.postgrest

    suspend fun getProducts(): List<Product> =
        db.from("products").select().decodeList<Product>()

    suspend fun add(input: ProductInput) {
        db.from("products").insert(input)
    }

    suspend fun update(id: String, input: ProductInput) {
        db.from("products").update(input) { filter { eq("id", id) } }
    }

    suspend fun delete(id: String) {
        db.from("products").delete { filter { eq("id", id) } }
    }
}