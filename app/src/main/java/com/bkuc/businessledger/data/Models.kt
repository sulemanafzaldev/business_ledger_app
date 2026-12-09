package com.bkuc.businessledger.data


enum class StockStatus(val label: String) {
    ALL("All stock statuses"), IN("In stock"), LOW("Low stock"), OUT("Out of stock")
}

data class Product(
    val id: String,
    val name: String,
    val unit: String? = null,
    val category: String? = null,
    val description: String? = null,
    val stock: Int,
    val lowStockLevel: Int = 5,
    val purchasePrice: Double,
    val salePrice: Double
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

data class ProductInput(
    val name: String,
    val unit: String?,
    val category: String?,
    val stock: Int,
    val lowStockLevel: Int,
    val purchasePrice: Double,
    val salePrice: Double
)

data class SaleRow(
    val total: Double,
    val profit: Double,
    val saleDate: String
)
