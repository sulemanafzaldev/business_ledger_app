package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.ProductInput
import com.bkuc.businessledger.data.StockStatus
import com.bkuc.businessledger.repo.CategoriesRepository
import com.bkuc.businessledger.repo.ProductsRepository
import kotlinx.coroutines.launch

class ProductsViewModel : ViewModel() {

    private val repository = ProductsRepository()
    private val categoriesRepo = CategoriesRepository()

    private var all = listOf<Product>()
    private var query = ""
    private var status = StockStatus.ALL
    private var category: String? = null

    private val _items = MutableLiveData<List<Product>>(emptyList())
    val items: LiveData<List<Product>> = _items

    private val _categories = MutableLiveData<List<String>>(emptyList())
    val categories: LiveData<List<String>> = _categories

    private val _count = MutableLiveData("")
    val count: LiveData<String> = _count

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    init { load() }

    fun load() {
        viewModelScope.launch {
            try {
                all = repository.getProducts().sortedBy { it.name.lowercase() }
                _count.value = "${all.size} products in your inventory"

                val fromTable = runCatching { categoriesRepo.list().map { it.name } }
                    .getOrDefault(emptyList())
                val fromProducts = all.mapNotNull { it.category?.trim() }.filter { it.isNotEmpty() }
                _categories.value = (fromTable + fromProducts)
                    .distinctBy { it.lowercase() }
                    .sortedBy { it.lowercase() }

                applyFilter()
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load products"
            }
        }
    }

    fun onSearch(text: String) { query = text.trim(); applyFilter() }
    fun onStatusSelected(s: StockStatus) { status = s; applyFilter() }
    fun onCategorySelected(name: String?) { category = name; applyFilter() }

    private fun applyFilter() {
        _items.value = all.filter {
            (status == StockStatus.ALL || it.status == status) &&
                    (category == null || it.category.orEmpty().trim().equals(category, true)) &&
                    (query.isEmpty() ||
                            it.name.contains(query, true) ||
                            it.category.orEmpty().contains(query, true))
        }
    }

    fun save(id: String?, input: ProductInput) {
        viewModelScope.launch {
            try {
                if (id == null) repository.add(input) else repository.update(id, input)
                _message.value = if (id == null) "Product added" else "Product updated"
                load()
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not save product"
            }
        }
    }

    fun delete(product: Product) {
        viewModelScope.launch {
            try {
                repository.delete(product.id)
                _message.value = "Product deleted"
                load()
            } catch (e: Exception) {
                _message.value = "Cannot delete: this product may have sales. ${e.message ?: ""}"
            }
        }
    }

    fun messageShown() { _message.value = null }
}