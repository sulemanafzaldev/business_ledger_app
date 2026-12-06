package com.bkuc.businessledger.repo

import com.bkuc.businessledger.data.CompleteSaleParams
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.Sale
import com.bkuc.businessledger.data.SaleItemParam
import com.bkuc.businessledger.data.SupabaseProvider
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SalesRepository {

    private val db get() = SupabaseProvider.client.postgrest

    suspend fun getProducts(): List<Product> =
        db.from("products").select().decodeList<Product>()

    suspend fun getSales(): List<Sale> =
        db.from("sales")
            .select(Columns.raw("id, quantity, unit_price, total, profit, customer_name, sale_date, products(name, unit)")) {
                order("sale_date", Order.DESCENDING)
                order("created_at", Order.DESCENDING)
            }
            .decodeList<Sale>()

    suspend fun completeSale(params: CompleteSaleParams) {
        db.rpc(
            function = "complete_sale",
            parameters = buildJsonObject {
                put("p_product_id", params.productId)
                put("p_quantity", params.quantity)
                put("p_unit_price", params.unitPrice)
                put("p_sale_date", params.saleDate)
                put("p_customer", params.customer)
            }
        )
    }

    suspend fun completeSaleMulti(
        items: List<SaleItemParam>,
        dateIso: String,
        customer: String?,
        note: String?
    ) {
        db.rpc(
            function = "complete_sale_multi",
            parameters = buildJsonObject {
                put("p_items", buildJsonArray {
                    items.forEach {
                        add(buildJsonObject {
                            put("product_id", it.productId)
                            put("quantity", it.quantity)
                            put("unit_price", it.unitPrice)
                        })
                    }
                })
                put("p_sale_date", dateIso)
                put("p_customer", customer)
                put("p_note", note)
            }
        )
    }
}