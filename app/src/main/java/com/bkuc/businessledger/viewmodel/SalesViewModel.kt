package com.bkuc.businessledger.viewmodel


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.data.Sale
import com.bkuc.businessledger.data.SalesRepository
import kotlinx.coroutines.launch

data class SalesSummary(val total: Double, val profit: Double, val units: Int)

class SalesViewModel : ViewModel() {

    private val repository = SalesRepository()

    private var all = listOf<Sale>()
    private var query = ""

    private val _items = MutableLiveData<List<Sale>>(emptyList())
    val items: LiveData<List<Sale>> = _items

    private val _summary = MutableLiveData(SalesSummary(0.0, 0.0, 0))
    val summary: LiveData<SalesSummary> = _summary

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    init { load() }

    fun load() {
        viewModelScope.launch {
            try {
                all = repository.getSales()
                _summary.value = SalesSummary(
                    total = all.sumOf { it.total },
                    profit = all.sumOf { it.profit },
                    units = all.sumOf { it.quantity }
                )
                applyFilter()
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load sales"
            }
        }
    }

    fun onSearch(text: String) {
        query = text.trim()
        applyFilter()
    }

    private fun applyFilter() {
        _items.value = if (query.isEmpty()) all else all.filter {
            it.title.contains(query, true) || it.customerName.orEmpty().contains(query, true)
        }
    }

    fun messageShown() { _message.value = null }
}