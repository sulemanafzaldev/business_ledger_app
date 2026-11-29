package com.bkuc.businessledger.utils

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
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

    private val _uiState = MutableLiveData<HomeUiState>()
    val uiState: LiveData<HomeUiState> = _uiState

    init {
        loadDashboard()
    }

    // TODO: replace the sample numbers with a Repository (Room / API)
    private fun loadDashboard() {
        _uiState.value = HomeUiState(
            date = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.ENGLISH).format(Date()),
            greeting = greeting(),
            salesThisMonth = rs(0),
            grossProfit = rs(0),
            netProfit = rs(0),
            todaySales = rs(0),
            products = "0",
            categories = "0",
            unitsInStock = "0",
            stockValue = rs(0)
        )
    }

    private fun greeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    private fun rs(amount: Long) = "Rs " + NumberFormat.getIntegerInstance(Locale.US).format(amount)
}