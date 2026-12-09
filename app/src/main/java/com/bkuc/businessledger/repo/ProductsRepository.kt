package com.bkuc.businessledger.repo


import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.ProductInput
import com.bkuc.businessledger.data.local.BusinessLedgerDatabase
import com.bkuc.businessledger.data.local.toDomain
import com.bkuc.businessledger.data.local.toEntity
import androidx.room.withTransaction
import java.util.UUID

class ProductsRepository(private val database: BusinessLedgerDatabase) {

    suspend fun getProducts(): List<Product> = database.productDao().getAll().map { it.toDomain() }

    suspend fun add(input: ProductInput) {
        validate(input)
        database.withTransaction {
            val product = input.toEntity(UUID.randomUUID().toString())
            require(!database.productDao().hasDuplicate(product.name, product.unit, product.category, "")) {
                "A product with this name, unit, and category already exists"
            }
            database.productDao().insert(product)
        }
    }

    suspend fun update(id: String, input: ProductInput) {
        validate(input)
        database.withTransaction {
            val current = database.productDao().getById(id)
                ?: throw IllegalArgumentException("Product no longer exists")
            val product = input.toEntity(id).copy(description = current.description)
            require(!database.productDao().hasDuplicate(product.name, product.unit, product.category, id)) {
                "A product with this name, unit, and category already exists"
            }
            database.productDao().update(product)
        }
    }

    suspend fun delete(id: String) {
        database.productDao().deleteById(id)
    }

    private fun validate(input: ProductInput) {
        require(input.name.isNotBlank()) { "Product name cannot be empty" }
        require(input.stock >= 0) { "Stock cannot be negative" }
        require(input.lowStockLevel >= 0) { "Low stock level cannot be negative" }
        require(input.purchasePrice.isFinite() && input.purchasePrice >= 0.0) {
            "Purchase price must be a valid non-negative amount"
        }
        require(input.salePrice.isFinite() && input.salePrice >= 0.0) {
            "Sale price must be a valid non-negative amount"
        }
    }
}
