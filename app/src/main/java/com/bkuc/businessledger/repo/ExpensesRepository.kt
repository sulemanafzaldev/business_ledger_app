package com.bkuc.businessledger.repo

import com.bkuc.businessledger.data.ExpenseInput
import com.bkuc.businessledger.data.ExpenseRow
import com.bkuc.businessledger.data.local.BusinessLedgerDatabase
import com.bkuc.businessledger.data.local.toDomain
import com.bkuc.businessledger.data.local.toEntity
import java.util.UUID

class ExpensesRepository(private val database: BusinessLedgerDatabase) {

    suspend fun add(input: ExpenseInput) {
        require(input.amount.isFinite() && input.amount > 0.0) {
            "Expense amount must be greater than zero"
        }
        database.expenseDao().insert(input.toEntity(UUID.randomUUID().toString(), System.currentTimeMillis()))
    }

    suspend fun list(): List<ExpenseRow> =
        database.expenseDao().getAll().map { it.toDomain() }
}
