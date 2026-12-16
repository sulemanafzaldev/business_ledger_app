package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.ProductInput
import com.bkuc.businessledger.data.StockStatus
import com.bkuc.businessledger.repo.CategoriesRepository
import com.bkuc.businessledger.repo.ProductsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProductsViewModel(
    private val repository: ProductsRepository,
    private val categoriesRepo: CategoriesRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val status = MutableStateFlow(StockStatus.ALL)
    private val category = MutableStateFlow<String?>(null)

    val items = combine(query, status, category) { search, stockStatus, selectedCategory ->
        Triple(search, stockStatus, selectedCategory)
    }.debounce(250).flatMapLatest { (search, stockStatus, selectedCategory) ->
        repository.pagedProducts(search, stockStatus, selectedCategory)
    }.cachedIn(viewModelScope)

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
                _count.value = "${repository.countProducts()} products in your inventory"
                _categories.value = repository.categoryOptions()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinctBy { it.lowercase() }
                    .sortedBy { it.lowercase() }
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load products"
            }
        }
    }

    fun onSearch(text: String) { query.value = text.trim() }
    fun onStatusSelected(selected: StockStatus) { status.value = selected }
    fun onCategorySelected(name: String?) { category.value = name }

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
