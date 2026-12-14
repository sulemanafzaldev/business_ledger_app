package com.bkuc.businessledger.repo

import com.bkuc.businessledger.data.Purchase
import com.bkuc.businessledger.data.local.BusinessLedgerDatabase
import com.bkuc.businessledger.data.local.PurchaseEntity
import com.bkuc.businessledger.data.local.toDomain
import androidx.room.withTransaction
import androidx.paging.Pager
import androidx.paging.map
import com.bkuc.businessledger.data.local.LocalPaging
import kotlinx.coroutines.flow.map
import java.util.UUID

class PurchasesRepository(private val database: BusinessLedgerDatabase) {

    suspend fun getPurchases(): List<Purchase> =
        database.purchaseDao().getAllWithProduct().map { it.toDomain() }

    fun pagedPurchases(query: String) = Pager(LocalPaging.config) {
        database.purchaseDao().page(query.trim())
    }.flow.map { page -> page.map { it.toDomain() } }

    suspend fun purchasesAggregate() = database.purchaseDao().getAggregate()

    suspend fun addPurchase(
        productId: String,
        quantity: Int,
        unitCost: Double,
        date: String,
        supplier: String?
    ) {
        require(quantity > 0) { "Quantity must be greater than zero" }
        require(unitCost.isFinite() && unitCost > 0.0) { "Unit cost must be greater than zero" }

        database.withTransaction {
            val productDao = database.productDao()
            val product = productDao.getById(productId)
                ?: throw IllegalArgumentException("Product no longer exists")
            check(product.stock <= Int.MAX_VALUE - quantity) { "Stock quantity is too large" }
            val total = quantity.toDouble() * unitCost
            require(total.isFinite()) { "Purchase total is too large" }

            database.purchaseDao().insert(
                PurchaseEntity(
                    id = UUID.randomUUID().toString(),
                    productId = productId,
                    supplier = supplier?.trim()?.ifEmpty { null },
                    quantity = quantity,
                    unitCost = unitCost,
                    total = total,
                    purchaseDate = date,
                    createdAt = System.currentTimeMillis()
                )
            )
            productDao.update(product.copy(stock = product.stock + quantity))
        }
    }
}
