package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.bkuc.businessledger.data.ExpenseInput
import com.bkuc.businessledger.repo.ExpensesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

data class ExpensesSummary(val total: Double = 0.0, val count: Int = 0)

@OptIn(ExperimentalCoroutinesApi::class)
class ExpensesViewModel(private val repository: ExpensesRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    val items = query.debounce(250).flatMapLatest(repository::pagedExpenses).cachedIn(viewModelScope)

    private val _summary = MutableLiveData(ExpensesSummary())
    val summary: LiveData<ExpensesSummary> = _summary

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    init { load() }

    fun load() {
        viewModelScope.launch {
            try {
                val aggregate = repository.expensesAggregate()
                _summary.value = ExpensesSummary(
                    total = aggregate.total,
                    count = aggregate.count.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                )
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load expenses"
            }
        }
    }

    fun onSearch(text: String) { query.value = text.trim() }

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
