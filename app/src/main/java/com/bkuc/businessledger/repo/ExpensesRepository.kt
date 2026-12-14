package com.bkuc.businessledger.repo

import com.bkuc.businessledger.data.ExpenseInput
import com.bkuc.businessledger.data.ExpenseRow
import com.bkuc.businessledger.data.local.BusinessLedgerDatabase
import com.bkuc.businessledger.data.local.toDomain
import com.bkuc.businessledger.data.local.toEntity
import androidx.paging.Pager
import androidx.paging.map
import com.bkuc.businessledger.data.local.LocalPaging
import kotlinx.coroutines.flow.map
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

    fun pagedExpenses(query: String) = Pager(LocalPaging.config) {
        database.expenseDao().page(query.trim())
    }.flow.map { page -> page.map { it.toDomain() } }

    suspend fun expensesAggregate() = database.expenseDao().getAggregate()
}
