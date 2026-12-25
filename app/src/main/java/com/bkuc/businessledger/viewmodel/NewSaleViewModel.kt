package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.SaleItemParam
import com.bkuc.businessledger.repo.SalesRepository
import kotlinx.coroutines.launch

data class SaleLine(
    val id: Long,
    val product: Product? = null,
    val quantity: Int = 1,
    val price: Double = 0.0
)

data class SaleTotals(
    val items: Int = 0,
    val quantity: Int = 0,
    val cost: Double = 0.0,
    val total: Double = 0.0,
    val profit: Double = 0.0
)

sealed interface SaveState {
    data object Idle : SaveState
    data object Loading : SaveState
    data object Success : SaveState
}

class NewSaleViewModel(private val repository: SalesRepository) : ViewModel() {

    private var nextId = 1L
    private var current = mutableListOf(SaleLine(nextId++))

    private val _products = MutableLiveData<List<Product>>(emptyList())
    val products: LiveData<List<Product>> = _products

    // Sirf tab badalta hai jab item add/remove ho (typing par nahi)
    private val _lines = MutableLiveData<List<SaleLine>>(current.toList())
    val lines: LiveData<List<SaleLine>> = _lines

    private val _totals = MutableLiveData(SaleTotals())
    val totals: LiveData<SaleTotals> = _totals

    private val _saveState = MutableLiveData<SaveState>(SaveState.Idle)
    val saveState: LiveData<SaveState> = _saveState

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    init {
        loadProducts()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            try {
                val list = repository.getProducts().filter { it.stock > 0 }
                _products.value = list

                // Pehle item mein pehla product pehle se chun do
                val first = current.firstOrNull()
                if (first != null && first.product == null && list.isNotEmpty()) {
                    current[0] = first.copy(product = list[0], price = list[0].salePrice)
                }
                _lines.value = current.toList()
                recalculate()
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load products"
            }
        }
    }

    fun productOf(id: Long): Product? = current.firstOrNull { it.id == id }?.product

    fun addLine() {
        current.add(SaleLine(nextId++))
        _lines.value = current.toList()
        recalculate()
    }

    fun removeLine(id: Long) {
        if (current.size <= 1) return
        current.removeAll { it.id == id }
        _lines.value = current.toList()
        recalculate()
    }

    fun setProduct(id: Long, product: Product) =
        update(id) { it.copy(product = product, price = product.salePrice) }

    fun setQuantity(id: Long, text: String) =
        update(id) { it.copy(quantity = text.toIntOrNull() ?: 0) }

    fun setPrice(id: Long, text: String) =
        update(id) { it.copy(price = text.toDoubleOrNull() ?: 0.0) }

    private fun update(id: Long, change: (SaleLine) -> SaleLine) {
        val i = current.indexOfFirst { it.id == id }
        if (i == -1) return
        current[i] = change(current[i])
        recalculate()
    }

    private fun recalculate() {
        val valid = current.filter { it.product != null }
        _totals.value = SaleTotals(
            items = current.size,
            quantity = valid.sumOf { it.quantity },
            cost = valid.sumOf { it.quantity * it.product!!.purchasePrice },
            total = valid.sumOf { it.quantity * it.price },
            profit = valid.sumOf { (it.price - it.product!!.purchasePrice) * it.quantity }
        )
    }

    fun completeSale(dateIso: String, customer: String, note: String) {
        current.forEachIndexed { i, line ->
            val n = i + 1
            val p = line.product
            when {
                p == null -> return showMessage("Item $n: select a product")
                line.quantity <= 0 -> return showMessage("Item $n: enter a valid quantity")
                !line.price.isFinite() || line.price <= 0 ->
                    return showMessage("Item $n: enter a valid sale price")
            }
        }

        // Ek hi product do items mein ho to total quantity stock se zyada na ho
        val byProduct = current.groupBy { it.product!!.id }
        for ((_, group) in byProduct) {
            val product = group.first().product!!
            if (group.sumOf { it.quantity } > product.stock) {
                return showMessage("Only ${product.stock} units of ${product.name} available")
            }
        }

        _saveState.value = SaveState.Loading
        viewModelScope.launch {
            try {
                repository.completeSaleMulti(
                    items = current.map {
                        SaleItemParam(it.product!!.id, it.quantity, it.price)
                    },
                    dateIso = dateIso,
                    customer = customer.trim().ifEmpty { null },
                    note = note.trim().ifEmpty { null }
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
}
