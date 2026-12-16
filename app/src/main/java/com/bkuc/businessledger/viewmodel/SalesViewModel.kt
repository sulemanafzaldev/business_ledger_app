package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.bkuc.businessledger.data.Sale
import com.bkuc.businessledger.repo.SalesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

data class SalesSummary(val total: Double, val profit: Double, val units: Int)

@OptIn(ExperimentalCoroutinesApi::class)
class SalesViewModel(private val repository: SalesRepository) : ViewModel() {

    private val query = MutableStateFlow("")
    val items = query.debounce(250).flatMapLatest(repository::pagedSales).cachedIn(viewModelScope)

    private val _summary = MutableLiveData(SalesSummary(0.0, 0.0, 0))
    val summary: LiveData<SalesSummary> = _summary

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    init { load() }

    fun load() {
        viewModelScope.launch {
            try {
                val aggregate = repository.salesAggregate()
                _summary.value = SalesSummary(
                    total = aggregate.total,
                    profit = aggregate.profit,
                    units = aggregate.units.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                )
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load sales"
            }
        }
    }

    fun onSearch(text: String) { query.value = text.trim() }
    fun messageShown() { _message.value = null }
}
