package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.bkuc.businessledger.data.Purchase
import com.bkuc.businessledger.repo.PurchasesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

data class PurchaseSummary(val total: Double, val count: Int, val units: Int)

@OptIn(ExperimentalCoroutinesApi::class)
class PurchasesViewModel(private val repository: PurchasesRepository) : ViewModel() {

    private val query = MutableStateFlow("")
    val items = query.debounce(250).flatMapLatest(repository::pagedPurchases).cachedIn(viewModelScope)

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
                val aggregate = repository.purchasesAggregate()
                _summary.value = PurchaseSummary(
                    total = aggregate.total,
                    count = aggregate.count.coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                    units = aggregate.units.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                )
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load purchases"
            }
        }
    }

    fun onSearch(text: String) { query.value = text.trim() }

    fun onPurchaseSaved() {
        _banner.value = "Purchase saved and stock updated."
        load()
    }

    fun dismissBanner() { _banner.value = null }
    fun messageShown() { _message.value = null }
}
