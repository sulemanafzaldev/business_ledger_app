package com.bkuc.businessledger.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ExpenseRow(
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
