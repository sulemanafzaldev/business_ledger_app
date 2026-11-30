package com.bkuc.businessledger.repo


import com.bkuc.businessledger.data.Purchase
import com.bkuc.businessledger.data.Sale
import com.bkuc.businessledger.data.SupabaseProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

class ProductDetailRepository {

    private val db get() = SupabaseProvider.client.postgrest

    suspend fun purchases(productId: String): List<Purchase> =
        db.from("purchases")
            .select(Columns.raw("id, supplier, quantity, unit_cost, total, purchase_date, products(name, unit)")) {
                filter { eq("product_id", productId) }
                order("purchase_date", Order.DESCENDING)
                order("created_at", Order.DESCENDING)
            }
            .decodeList<Purchase>()

    suspend fun sales(productId: String): List<Sale> =
        db.from("sales")
            .select(Columns.raw("id, quantity, unit_price, total, profit, customer_name, sale_date, products(name, unit)")) {
                filter { eq("product_id", productId) }
                order("sale_date", Order.DESCENDING)
                order("created_at", Order.DESCENDING)
            }
            .decodeList<Sale>()
}