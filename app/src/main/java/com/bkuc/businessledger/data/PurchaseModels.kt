package com.bkuc.businessledger.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Locale

@Serializable
data class ProductRef(val name: String, val unit: String? = null)

@Serializable
data class Purchase(
    val id: String,
    val supplier: String? = null,
    val quantity: Int,
    @SerialName("unit_cost") val unitCost: Double,
    val total: Double,
    @SerialName("purchase_date") val purchaseDate: String,
    val products: ProductRef? = null
) {
    val title: String
        get() {
            val p = products ?: return "Unknown product"
            return if (p.unit.isNullOrBlank()) p.name else "${p.name} · ${p.unit}"
        }

    val dateText: String
        get() = runCatching {
            val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(purchaseDate)!!
            SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(d)
        }.getOrDefault(purchaseDate)
}