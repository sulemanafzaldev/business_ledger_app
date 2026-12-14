package com.bkuc.businessledger.repo


import com.bkuc.businessledger.data.ExpenseRow
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.Sale
import com.bkuc.businessledger.data.SaleRow
import com.bkuc.businessledger.data.local.BusinessLedgerDatabase
import com.bkuc.businessledger.data.local.toDomain

class DashboardRepository(private val database: BusinessLedgerDatabase) {

    suspend fun products(): List<Product> =
        database.productDao().getAll().map { it.toDomain() }

    suspend fun salesSince(date: String): List<SaleRow> =
        database.saleDao().getSince(date).map {
            SaleRow(total = it.total, profit = it.profit, saleDate = it.saleDate)
        }

    suspend fun recentSales(limit: Int = 5): List<Sale> =
        database.saleDao().getRecentWithProduct(limit.coerceAtLeast(0)).map { it.toDomain() }

    suspend fun expensesSince(date: String): List<ExpenseRow> =
        database.expenseDao().getSince(date).map { it.toDomain() }
}
