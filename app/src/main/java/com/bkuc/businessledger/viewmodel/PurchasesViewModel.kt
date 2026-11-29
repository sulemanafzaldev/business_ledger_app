package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.data.Purchase
import com.bkuc.businessledger.repo.PurchasesRepository
import kotlinx.coroutines.launch

data class PurchaseSummary(val total: Double, val count: Int, val units: Int)

class PurchasesViewModel : ViewModel() {

    private val repository = PurchasesRepository()

    private var all = listOf<Purchase>()
    private var query = ""

    private val _items = MutableLiveData<List<Purchase>>(emptyList())
    val items: LiveData<List<Purchase>> = _items

    private val _summary = MutableLiveData(PurchaseSummary(0.0, 0, 0))
    val summary: LiveData<PurchaseSummary> = _summary

    private val _banner = MutableLiveData<String?>()
    val banner: LiveData<String?> = _banner

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    init { load() }

    fun load() {
        viewModelScope.launch {
            try {
                all = repository.getPurchases()
                _summary.value = PurchaseSummary(
                    total = all.sumOf { it.total },
                    count = all.size,
                    units = all.sumOf { it.quantity }
                )
                applyFilter()
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load purchases"
            }
        }
    }

    fun onSearch(text: String) {
        query = text.trim()
        applyFilter()
    }

    private fun applyFilter() {
        _items.value = if (query.isEmpty()) all else all.filter {
            it.title.contains(query, true) || it.supplier.orEmpty().contains(query, true)
        }
    }

    fun onPurchaseSaved() {
        _banner.value = "Purchase saved and stock updated."
        load()
    }

    fun dismissBanner() { _banner.value = null }
    fun messageShown() { _message.value = null }
}