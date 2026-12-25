package com.bkuc.businessledger.data


import java.text.SimpleDateFormat
import java.util.Locale

data class Sale(
    val id: String,
    val quantity: Int,
    val unitPrice: Double,
    val total: Double,
    val profit: Double,
    val customerName: String? = null,
    val saleDate: String,
    val products: ProductRef? = null,
    val note: String? = null
) {
    val title: String
        get() {
            val p = products ?: return "Unknown product"
            return if (p.unit.isNullOrBlank()) p.name else "${p.name} · ${p.unit}"
        }

    val dateText: String
        get() = runCatching {
            val d = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(saleDate)!!
            SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(d)
        }.getOrDefault(saleDate)
}
