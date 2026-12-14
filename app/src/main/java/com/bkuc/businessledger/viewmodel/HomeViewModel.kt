package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.data.ProductInput
import com.bkuc.businessledger.data.ExpenseInput
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.Sale
import com.bkuc.businessledger.data.StockStatus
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
    val expensesThisMonth: String,
    val products: String,
    val categories: String,
    val unitsInStock: String,
    val stockValue: String,
    val recentSales: List<Sale>,
    val lowStockProducts: List<Product>
)

data class HomeChart(
    val title: String,
    val total: String,
    val profit: String,
    val months: List<String>,
    val sales: List<Float>,
    val profits: List<Float>
)

class HomeViewModel(
    private val repository: DashboardRepository,
    private val productsRepo: ProductsRepository,
    private val categoriesRepo: CategoriesRepository,
    private val expensesRepo: ExpensesRepository
) : ViewModel() {

    private val _uiState = MutableLiveData(emptyState())
    val uiState: LiveData<HomeUiState> = _uiState

    private val _chart = MutableLiveData(
        HomeChart("", rs(0.0), rs(0.0), emptyList(), emptyList(), emptyList())
    )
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
                val sixMonthsAgo = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                    add(Calendar.MONTH, -5)
                }
                val chartStart = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(sixMonthsAgo.time)

                val products = repository.products()
                val sales = repository.salesSince(monthStart)
                val expenses = repository.expensesSince(monthStart)
                val categoryCount = (
                    categoriesRepo.list().map { it.name } + products.mapNotNull { it.category }
                ).map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinctBy { it.lowercase(Locale.ROOT) }
                    .size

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
                    expensesThisMonth = rs(expenseTotal),
                    products = products.size.toString(),
                    categories = categoryCount.toString(),
                    unitsInStock = products.sumOf { it.stock.toLong() }.toString(),
                    stockValue = rs(products.sumOf { it.stock * it.purchasePrice }),
                    recentSales = repository.recentSales(),
                    lowStockProducts = products
                        .filter { it.status == StockStatus.LOW || it.status == StockStatus.OUT }
                        .take(5)
                )

                val chartSales = repository.salesSince(chartStart)
                val months = (5 downTo 0).map { offset ->
                    Calendar.getInstance().apply {
                        set(Calendar.DAY_OF_MONTH, 1)
                        add(Calendar.MONTH, -offset)
                    }.time
                }
                val monthKeys = months.map {
                    SimpleDateFormat("yyyy-MM", Locale.US).format(it)
                }
                val groupedByMonth = chartSales.groupBy { it.saleDate.take(7) }
                val salesByMonth = monthKeys.map { key ->
                    groupedByMonth[key].orEmpty().sumOf { it.total }.toFloat()
                }
                val profitByMonth = monthKeys.map { key ->
                    groupedByMonth[key].orEmpty().sumOf { it.profit }.toFloat()
                }
                _chart.value = HomeChart(
                    title = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(now),
                    total = rs(salesMonth),
                    profit = rs(gross) + " profit",
                    months = months.map { SimpleDateFormat("MMM", Locale.ENGLISH).format(it) },
                    sales = salesByMonth,
                    profits = profitByMonth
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
        expensesThisMonth = rs(0.0), unitsInStock = "0", stockValue = rs(0.0),
        recentSales = emptyList(), lowStockProducts = emptyList()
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
