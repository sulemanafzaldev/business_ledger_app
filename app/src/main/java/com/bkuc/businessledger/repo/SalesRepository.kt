package com.bkuc.businessledger.repo

import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.SaleItemParam
import com.bkuc.businessledger.data.Sale
import com.bkuc.businessledger.data.local.BusinessLedgerDatabase
import com.bkuc.businessledger.data.local.SaleEntity
import com.bkuc.businessledger.data.local.toDomain
import androidx.room.withTransaction
import androidx.paging.Pager
import com.bkuc.businessledger.data.local.LocalPaging
import kotlinx.coroutines.flow.map
import androidx.paging.map
import java.util.UUID

class SalesRepository(private val database: BusinessLedgerDatabase) {

    suspend fun getProducts(): List<Product> =
        database.productDao().getAll().map { it.toDomain() }

    suspend fun getSales(): List<Sale> =
        database.saleDao().getAllWithProduct().map { it.toDomain() }

    fun pagedSales(query: String) = Pager(LocalPaging.config) {
        database.saleDao().page(query.trim())
    }.flow.map { page -> page.map { it.toDomain() } }

    suspend fun salesAggregate() = database.saleDao().getAggregate()

    suspend fun completeSaleMulti(
        items: List<SaleItemParam>,
        dateIso: String,
        customer: String?,
        note: String?
    ) {
        require(items.isNotEmpty()) { "Add at least one sale item" }
        require(items.all { it.quantity > 0 && it.unitPrice.isFinite() && it.unitPrice > 0.0 }) {
            "Sale items must have a valid quantity and price"
        }

        database.withTransaction {
            val productDao = database.productDao()
            val groupedItems = items.groupBy { it.productId }
            val products = groupedItems.mapValues { (productId, _) ->
                productDao.getById(productId)
                    ?: throw IllegalArgumentException("A selected product no longer exists")
            }

            groupedItems.forEach { (productId, productItems) ->
                val product = products.getValue(productId)
                val requested = productItems.sumOf { it.quantity.toLong() }
                require(requested <= product.stock.toLong()) {
                    "Only ${product.stock} units of ${product.name} are available"
                }
            }

            val createdAt = System.currentTimeMillis()
            database.saleDao().insertAll(items.map { item ->
                val product = products.getValue(item.productId)
                val total = item.quantity.toDouble() * item.unitPrice
                require(total.isFinite()) { "Sale total is too large" }
                val profit = total - item.quantity.toDouble() * product.purchasePrice
                require(profit.isFinite()) { "Sale profit is too large" }
                SaleEntity(
                    id = UUID.randomUUID().toString(),
                    productId = item.productId,
                    quantity = item.quantity,
                    unitPrice = item.unitPrice,
                    unitCost = product.purchasePrice,
                    total = total,
                    profit = profit,
                    customerName = customer?.trim()?.ifEmpty { null },
                    note = note?.trim()?.ifEmpty { null },
                    saleDate = dateIso,
                    createdAt = createdAt
                )
            })

            groupedItems.forEach { (productId, productItems) ->
                val product = products.getValue(productId)
                val sold = productItems.sumOf { it.quantity.toLong() }.toInt()
                productDao.update(product.copy(stock = product.stock - sold))
            }
        }
    }
}
