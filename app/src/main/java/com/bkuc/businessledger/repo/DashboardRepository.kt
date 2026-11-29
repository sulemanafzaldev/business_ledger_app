package com.bkuc.businessledger.repo


import com.bkuc.businessledger.data.ExpenseRow
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.SaleRow
import com.bkuc.businessledger.data.SupabaseProvider
import io.github.jan.supabase.postgrest.postgrest

class DashboardRepository {

    private val db get() = SupabaseProvider.client.postgrest

    suspend fun products(): List<Product> =
        db.from("products").select().decodeList<Product>()

    suspend fun salesSince(date: String): List<SaleRow> =
        db.from("sales").select { filter { gte("sale_date", date) } }.decodeList<SaleRow>()

    suspend fun expensesSince(date: String): List<ExpenseRow> =
        db.from("expenses").select { filter { gte("expense_date", date) } }.decodeList<ExpenseRow>()
}