package com.bkuc.businessledger.data

import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExpenseItem(
    val id: String,
    val title: String? = null,
    val amount: Double,
    @SerialName("expense_date") val expenseDate: String
)

@Serializable
data class ExpenseInput(
    val title: String?,
    val amount: Double,
    @SerialName("expense_date") val expenseDate: String
)

class ExpensesRepository {
    private val db get() = SupabaseProvider.client.postgrest

    suspend fun add(input: ExpenseInput) {
        db.from("expenses").insert(input)
    }

    suspend fun list(): List<ExpenseItem> =
        db.from("expenses")
            .select { order("expense_date", Order.DESCENDING) }
            .decodeList<ExpenseItem>()
}