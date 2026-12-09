package com.bkuc.businessledger.data

import java.text.SimpleDateFormat
import java.util.Locale

data class ProductRef(val name: String, val unit: String? = null)

data class Purchase(
    val id: String,
    val supplier: String? = null,
    val quantity: Int,
    val unitCost: Double,
    val total: Double,
    val purchaseDate: String,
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
