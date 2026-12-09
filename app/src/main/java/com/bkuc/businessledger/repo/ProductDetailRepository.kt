package com.bkuc.businessledger.repo


import com.bkuc.businessledger.data.Purchase
import com.bkuc.businessledger.data.Sale
import com.bkuc.businessledger.data.local.BusinessLedgerDatabase
import com.bkuc.businessledger.data.local.toDomain

class ProductDetailRepository(private val database: BusinessLedgerDatabase) {

    suspend fun purchases(productId: String): List<Purchase> =
        database.purchaseDao().getForProduct(productId).map { it.toDomain() }

    suspend fun sales(productId: String): List<Sale> =
        database.saleDao().getForProduct(productId).map { it.toDomain() }
}
