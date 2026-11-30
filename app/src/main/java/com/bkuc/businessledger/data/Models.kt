package com.bkuc.businessledger.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class StockStatus(val label: String) {
    ALL("All stock statuses"), IN("In stock"), LOW("Low stock"), OUT("Out of stock")
}

@Serializable
data class Product(
    val id: String,
    val name: String,
    val unit: String? = null,
    val category: String? = null,
    val description: String? = null,
    val stock: Int,
    @SerialName("low_stock_level") val lowStockLevel: Int = 5,
    @SerialName("purchase_price") val purchasePrice: Double,
    @SerialName("sale_price") val salePrice: Double
) {
    val label: String
        get() = buildString {
            append(name)
            if (!unit.isNullOrBlank()) append(" · $unit")
            append(" · $stock available")
        }

    val title: String
        get() = if (unit.isNullOrBlank()) name else "$name · $unit"

    val status: StockStatus
        get() = when {
            stock <= 0 -> StockStatus.OUT
            stock <= lowStockLevel -> StockStatus.LOW
            else -> StockStatus.IN
        }
}

@Serializable
data class ProductInput(
    val name: String,
    val unit: String?,
    val category: String?,
    val stock: Int,
    @SerialName("low_stock_level") val lowStockLevel: Int,
    @SerialName("purchase_price") val purchasePrice: Double,
    @SerialName("sale_price") val salePrice: Double
)

@Serializable
data class CompleteSaleParams(
    @SerialName("p_product_id") val productId: String,
    @SerialName("p_quantity") val quantity: Int,
    @SerialName("p_unit_price") val unitPrice: Double,
    @SerialName("p_sale_date") val saleDate: String,   // yyyy-MM-dd
    @SerialName("p_customer") val customer: String? = null
)
@Serializable
data class SaleRow(
    val total: Double,
    val profit: Double,
    @SerialName("sale_date") val saleDate: String
)

@Serializable
data class ExpenseRow(
    val amount: Double,
    @SerialName("expense_date") val expenseDate: String
)