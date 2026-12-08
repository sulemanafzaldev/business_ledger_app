package com.bkuc.businessledger.repo

import com.bkuc.businessledger.data.Purchase
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class PurchasesRepository(private val db: Postgrest) {

    suspend fun getPurchases(): List<Purchase> =
        db.from("purchases")
            .select(Columns.raw("id, supplier, quantity, unit_cost, total, purchase_date, products(name, unit)")) {
                order("purchase_date", Order.DESCENDING)
            }
            .decodeList<Purchase>()

    suspend fun addPurchase(
        productId: String,
        quantity: Int,
        unitCost: Double,
        date: String,
        supplier: String?
    ) {
        db.rpc(
            function = "add_purchase",
            parameters = buildJsonObject {
                put("p_product_id", productId)
                put("p_quantity", quantity)
                put("p_unit_cost", unitCost)
                put("p_purchase_date", date)
                put("p_supplier", supplier)
            }
        )
    }
}
