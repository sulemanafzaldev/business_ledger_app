package com.bkuc.businessledger.repo

import com.bkuc.businessledger.data.ExpenseInput
import com.bkuc.businessledger.data.ExpenseRow
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Order

class ExpensesRepository(private val db: Postgrest) {

    suspend fun add(input: ExpenseInput) {
        db.from("expenses").insert(input)
    }

    suspend fun list(): List<ExpenseRow> =
        db.from("expenses")
            .select { order("expense_date", Order.DESCENDING) }
            .decodeList<ExpenseRow>()
}
