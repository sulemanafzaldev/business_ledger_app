package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.data.ProductInput
import com.bkuc.businessledger.data.ExpenseInput
import com.bkuc.businessledger.repo.CategoriesRepository
import com.bkuc.businessledger.repo.DashboardRepository
import com.bkuc.businessledger.repo.ExpensesRepository
import com.bkuc.businessledger.repo.ProductsRepository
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

data class HomeChart(
    val title: String,
    val total: String,
    val profit: String,
    val daily: List<Float>
)

class HomeViewModel(
    private val repository: DashboardRepository,
    private val productsRepo: ProductsRepository,
    private val categoriesRepo: CategoriesRepository,
    private val expensesRepo: ExpensesRepository
) : ViewModel() {

    private val _uiState = MutableLiveData(emptyState())
    val uiState: LiveData<HomeUiState> = _uiState

    private val _chart = MutableLiveData(HomeChart("", rs(0.0), rs(0.0), emptyList()))
    val chart: LiveData<HomeChart> = _chart

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            try {
                val now = Date()
                val monthStart = SimpleDateFormat("yyyy-MM-01", Locale.US).format(now)
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now)

                val products = repository.products()
                val sales = repository.salesSince(monthStart)
                val expenses = runCatching { repository.expensesSince(monthStart) }
                    .getOrDefault(emptyList())
                val categoryCount = runCatching { categoriesRepo.list().size }.getOrNull()
                    ?: products.mapNotNull { it.category?.trim()?.lowercase() }
                        .filter { it.isNotEmpty() }.distinct().size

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
                    categories = categoryCount.toString(),
                    unitsInStock = products.sumOf { it.stock }.toString(),
                    stockValue = rs(products.sumOf { it.stock * it.purchasePrice })
                )

                // Is mahine ke har din ki sales
                val days = Calendar.getInstance().getActualMaximum(Calendar.DAY_OF_MONTH)
                val daily = FloatArray(days)
                sales.forEach {
                    val d = it.saleDate.substring(8, 10).toInt() - 1
                    if (d in 0 until days) daily[d] += it.total.toFloat()
                }
                _chart.value = HomeChart(
                    title = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(now),
                    total = rs(salesMonth),
                    profit = rs(gross) + " profit",
                    daily = daily.toList()
                )
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load dashboard"
            }
        }
    }

    fun addProduct(input: ProductInput) {
        viewModelScope.launch {
            try {
                productsRepo.add(input)
                _message.value = "Product added"
                refresh()
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not save product"
            }
        }
    }

    fun addExpense(title: String, amount: Double, expenseDate: String) {
        if (!amount.isFinite() || amount <= 0.0) {
            _message.value = "Enter an amount greater than zero"
            return
        }
        viewModelScope.launch {
            try {
                expensesRepo.add(
                    ExpenseInput(title.trim().ifEmpty { null }, amount, expenseDate)
                )
                _message.value = "Expense added"
                refresh()
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not save expense"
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
        "PKR " + NumberFormat.getIntegerInstance(Locale.US).format(amount.toLong())
}
