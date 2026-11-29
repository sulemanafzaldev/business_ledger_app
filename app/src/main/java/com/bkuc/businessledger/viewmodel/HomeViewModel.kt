package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.repo.DashboardRepository
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HomeUiState(
    val date: String,
    val greeting: String,
    val salesThisMonth: String,
    val grossProfit: String,
    val netProfit: String,
    val todaySales: String,
    val products: String,
    val categories: String,
    val unitsInStock: String,
    val stockValue: String
)

class HomeViewModel : ViewModel() {

    private val repository = DashboardRepository()

    private val _uiState = MutableLiveData(emptyState())
    val uiState: LiveData<HomeUiState> = _uiState

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            try {
                val monthStart = SimpleDateFormat("yyyy-MM-01", Locale.US).format(Date())
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

                val products = repository.products()
                val sales = repository.salesSince(monthStart)
                // expenses table na ho ya khali ho to 0 maan lo
                val expenses = runCatching { repository.expensesSince(monthStart) }
                    .getOrDefault(emptyList())

                val salesMonth = sales.sumOf { it.total }
                val gross = sales.sumOf { it.profit }
                val expenseTotal = expenses.sumOf { it.amount }
                val todaySales = sales.filter { it.saleDate == today }.sumOf { it.total }

                _uiState.value = HomeUiState(
                    date = dateText(),
                    greeting = greeting(),
                    salesThisMonth = rs(salesMonth),
                    grossProfit = rs(gross),
                    netProfit = rs(gross - expenseTotal),
                    todaySales = rs(todaySales),
                    products = products.size.toString(),
                    categories = products.mapNotNull { it.category?.trim()?.lowercase() }
                        .filter { it.isNotEmpty() }.distinct().size.toString(),
                    unitsInStock = products.sumOf { it.stock }.toString(),
                    stockValue = rs(products.sumOf { it.stock * it.purchasePrice })
                )
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load dashboard"
            }
        }
    }

    fun messageShown() { _message.value = null }

    private fun emptyState() = HomeUiState(
        date = dateText(), greeting = greeting(),
        salesThisMonth = rs(0.0), grossProfit = rs(0.0), netProfit = rs(0.0),
        todaySales = rs(0.0), products = "0", categories = "0",
        unitsInStock = "0", stockValue = rs(0.0)
    )

    private fun dateText() =
        SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.ENGLISH).format(Date())

    private fun greeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    private fun rs(amount: Double) =
        "Rs " + NumberFormat.getIntegerInstance(Locale.US).format(amount.toLong())
}