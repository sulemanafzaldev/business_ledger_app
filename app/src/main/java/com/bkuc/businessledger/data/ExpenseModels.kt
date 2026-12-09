package com.bkuc.businessledger.data

data class ExpenseRow(
    val id: String,
    val title: String? = null,
    val amount: Double,
    val expenseDate: String
)

data class ExpenseInput(
    val title: String?,
    val amount: Double,
    val expenseDate: String
)
