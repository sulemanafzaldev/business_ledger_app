package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.utils.ChartPoint
import com.bkuc.businessledger.repo.DashboardRepository
import com.bkuc.businessledger.repo.ProductsRepository
import com.bkuc.businessledger.data.ExpenseRow
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.Sale
import com.bkuc.businessledger.repo.SalesRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class Period(val label: String) {
    TODAY("Today"), WEEK("This week"), MONTH("This month"), PREVIOUS("Previous month")
}

data class BestSeller(val rank: Int, val title: String, val units: Int, val profit: Double)

data class ReportUi(
    val periodLabel: String = "Today",
    val totalSales: Double = 0.0,
    val cogs: Double = 0.0,
    val gross: Double = 0.0,
    val expenses: Double = 0.0,
    val net: Double = 0.0,
    val chart: List<ChartPoint> = emptyList(),
    val best: List<BestSeller> = emptyList(),
    val stock: List<Product> = emptyList()
)

class ReportsViewModel : ViewModel() {

    private val salesRepo = SalesRepository()
    private val dashRepo = DashboardRepository()
    private val productsRepo = ProductsRepository()

    private var sales = listOf<Sale>()
    private var expenses = listOf<ExpenseRow>()
    private var products = listOf<Product>()
    private var period = Period.TODAY

    private val _ui = MutableLiveData(ReportUi())
    val ui: LiveData<ReportUi> = _ui

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    private val iso = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    init { load() }

    fun load() {
        viewModelScope.launch {
            try {
                sales = salesRepo.getSales()
                expenses = runCatching { dashRepo.expensesSince("2000-01-01") }
                    .getOrDefault(emptyList())
                products = productsRepo.getProducts().sortedBy { it.name.lowercase() }
                compute()
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load reports"
            }
        }
    }

    fun onPeriod(p: Period) { period = p; compute() }
    fun messageShown() { _message.value = null }

    private fun range(p: Period): Pair<String, String> {
        val cal = Calendar.getInstance()
        val today = iso.format(cal.time)
        return when (p) {
            Period.TODAY -> today to today
            Period.WEEK -> {
                cal.firstDayOfWeek = Calendar.MONDAY
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                iso.format(cal.time) to today
            }
            Period.MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                iso.format(cal.time) to today
            }
            Period.PREVIOUS -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.add(Calendar.MONTH, -1)
                val start = iso.format(cal.time)
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
                start to iso.format(cal.time)
            }
        }
    }

    private fun compute() {
        val (from, to) = range(period)
        val s = sales.filter { it.saleDate in from..to }
        val e = expenses.filter { it.expenseDate in from..to }

        val total = s.sumOf { it.total }
        val gross = s.sumOf { it.profit }
        val expenseTotal = e.sumOf { it.amount }

        val best = s.groupBy { it.title }
            .map { (title, list) -> Triple(title, list.sumOf { it.quantity }, list.sumOf { it.profit }) }
            .sortedByDescending { it.second }
            .take(5)
            .mapIndexed { i, t -> BestSeller(i + 1, t.first, t.second, t.third) }

        _ui.value = ReportUi(
            periodLabel = period.label,
            totalSales = total,
            cogs = total - gross,
            gross = gross,
            expenses = expenseTotal,
            net = gross - expenseTotal,
            chart = monthlyChart(),
            best = best,
            stock = products
        )
    }

    // Last 6 months, independent of the selected period
    private fun monthlyChart(): List<ChartPoint> {
        val keyFmt = SimpleDateFormat("yyyy-MM", Locale.US)
        val nameFmt = SimpleDateFormat("MMM", Locale.ENGLISH)
        return (5 downTo 0).map { back ->
            val cal = Calendar.getInstance()
            cal.set(Calendar.DAY_OF_MONTH, 1)
            cal.add(Calendar.MONTH, -back)
            val key = keyFmt.format(cal.time)
            val month = sales.filter { it.saleDate.startsWith(key) }
            ChartPoint(nameFmt.format(cal.time), month.sumOf { it.total }, month.sumOf { it.profit })
        }
    }
}