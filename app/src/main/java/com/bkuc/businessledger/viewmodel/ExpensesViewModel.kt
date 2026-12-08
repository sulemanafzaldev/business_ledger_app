package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.data.ExpenseInput
import com.bkuc.businessledger.data.ExpenseRow
import com.bkuc.businessledger.repo.ExpensesRepository
import kotlinx.coroutines.launch

data class ExpensesSummary(val total: Double = 0.0, val count: Int = 0)

class ExpensesViewModel(private val repository: ExpensesRepository) : ViewModel() {
    private val _items = MutableLiveData<List<ExpenseRow>>(emptyList())
    val items: LiveData<List<ExpenseRow>> = _items

    private val _summary = MutableLiveData(ExpensesSummary())
    val summary: LiveData<ExpensesSummary> = _summary

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    init { load() }

    fun load() {
        viewModelScope.launch {
            try {
                val expenses = repository.list()
                _items.value = expenses
                _summary.value = ExpensesSummary(
                    total = expenses.sumOf { it.amount },
                    count = expenses.size
                )
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load expenses"
            }
        }
    }

    fun add(title: String, amount: Double, expenseDate: String) {
        if (!amount.isFinite() || amount <= 0.0) {
            _message.value = "Enter an amount greater than zero"
            return
        }

        viewModelScope.launch {
            try {
                repository.add(
                    ExpenseInput(
                        title = title.trim().ifEmpty { null },
                        amount = amount,
                        expenseDate = expenseDate
                    )
                )
                _message.value = "Expense added"
                load()
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not save expense"
            }
        }
    }

    fun messageShown() { _message.value = null }
}
