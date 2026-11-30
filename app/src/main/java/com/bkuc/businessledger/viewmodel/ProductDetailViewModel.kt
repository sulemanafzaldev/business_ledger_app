package com.bkuc.businessledger.viewmodel


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.data.Purchase
import com.bkuc.businessledger.data.Sale
import com.bkuc.businessledger.repo.ProductDetailRepository
import kotlinx.coroutines.launch

data class ProductDetailUi(
    val purchases: List<Purchase>,
    val sales: List<Sale>,
    val averageCost: Double?   // purchases se nikla hua, na ho to null
)

class ProductDetailViewModel : ViewModel() {

    private val repo = ProductDetailRepository()
    private var loaded = false

    private val _ui = MutableLiveData<ProductDetailUi>()
    val ui: LiveData<ProductDetailUi> = _ui

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    fun load(productId: String) {
        if (loaded) return
        loaded = true
        viewModelScope.launch {
            try {
                val purchases = repo.purchases(productId)
                val sales = repo.sales(productId)
                val units = purchases.sumOf { it.quantity }
                _ui.value = ProductDetailUi(
                    purchases = purchases,
                    sales = sales,
                    averageCost = if (units > 0) purchases.sumOf { it.total } / units else null
                )
            } catch (e: Exception) {
                loaded = false
                _message.value = e.message ?: "Could not load history"
            }
        }
    }

    fun messageShown() { _message.value = null }
}