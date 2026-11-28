package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.data.CompleteSaleParams
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.SalesRepository
import kotlinx.coroutines.launch

data class SaleSummary(val availableStock: Int, val total: Double, val profit: Double)

sealed interface SaveState {
    data object Idle : SaveState
    data object Loading : SaveState
    data object Success : SaveState
}

class NewSaleViewModel : ViewModel() {

    private val repository = SalesRepository()

    private val _products = MutableLiveData<List<Product>>()
    val products: LiveData<List<Product>> = _products

    private val _summary = MutableLiveData(SaleSummary(0, 0.0, 0.0))
    val summary: LiveData<SaleSummary> = _summary

    private val _suggestedPrice = MutableLiveData<String>()
    val suggestedPrice: LiveData<String> = _suggestedPrice

    private val _saveState = MutableLiveData<SaveState>(SaveState.Idle)
    val saveState: LiveData<SaveState> = _saveState

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    private var selected: Product? = null
    private var quantity = 1
    private var price = 0.0

    init {
        loadProducts()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            try {
                _products.value = repository.getProducts().filter { it.stock > 0 }
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load products"
            }
        }
    }

    fun onProductSelected(index: Int) {
        selected = _products.value?.getOrNull(index) ?: return
        price = selected!!.salePrice
        _suggestedPrice.value = formatNumber(price)
        recalculate()
    }

    fun onQuantityChanged(text: String) {
        quantity = text.toIntOrNull() ?: 0
        recalculate()
    }

    fun onPriceChanged(text: String) {
        price = text.toDoubleOrNull() ?: 0.0
        recalculate()
    }

    private fun recalculate() {
        val p = selected ?: return
        _summary.value = SaleSummary(
            availableStock = p.stock,
            total = quantity * price,
            profit = (price - p.purchasePrice) * quantity
        )
    }

    fun completeSale(dateIso: String, customer: String) {
        val p = selected
        when {
            p == null -> return showMessage("Please select a product")
            quantity <= 0 -> return showMessage("Enter a valid quantity")
            quantity > p.stock -> return showMessage("Only ${p.stock} units available")
            price <= 0 -> return showMessage("Enter a valid sale price")
        }

        _saveState.value = SaveState.Loading
        viewModelScope.launch {
            try {
                repository.completeSale(
                    CompleteSaleParams(
                        productId = p!!.id,
                        quantity = quantity,
                        unitPrice = price,
                        saleDate = dateIso,
                        customer = customer.trim().ifEmpty { null }
                    )
                )
                _saveState.value = SaveState.Success
            } catch (e: Exception) {
                _saveState.value = SaveState.Idle
                showMessage(e.message ?: "Could not save sale")
            }
        }
    }

    private fun showMessage(text: String) {
        _message.value = text
    }

    fun messageShown() {
        _message.value = null
    }

    private fun formatNumber(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
}