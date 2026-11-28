package com.bkuc.businessledger.data


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Locale

@Serializable
data class Sale(
    val id: String,
    val quantity: Int,
    @SerialName("unit_price") val unitPrice: Double,
    val total: Double,
    val profit: Double,
    @SerialName("customer_name") val customerName: String? = null,
    @SerialName("sale_date") val saleDate: String,
    val products: ProductRef? = null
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