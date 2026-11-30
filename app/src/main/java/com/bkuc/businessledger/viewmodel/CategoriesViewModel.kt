package com.bkuc.businessledger.viewmodel


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bkuc.businessledger.data.Category
import com.bkuc.businessledger.data.CategoryInput
import com.bkuc.businessledger.repo.CategoriesRepository
import kotlinx.coroutines.launch

class CategoriesViewModel : ViewModel() {

    private val repo = CategoriesRepository()
    private var all = listOf<Category>()
    private var query = ""

    private val _items = MutableLiveData<List<Category>>(emptyList())
    val items: LiveData<List<Category>> = _items

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    init { load() }

    fun load() {
        viewModelScope.launch {
            try {
                all = repo.list()
                applyFilter()
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not load categories"
            }
        }
    }

    fun onSearch(text: String) { query = text.trim(); applyFilter() }

    private fun applyFilter() {
        _items.value = if (query.isEmpty()) all else all.filter {
            it.name.contains(query, true) || it.description.orEmpty().contains(query, true)
        }
    }

    fun save(id: String?, input: CategoryInput) {
        viewModelScope.launch {
            try {
                if (id == null) repo.add(input) else repo.update(id, input)
                _message.value = if (id == null) "Category added" else "Category updated"
                load()
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not save category"
            }
        }
    }

    fun delete(category: Category) {
        viewModelScope.launch {
            try {
                repo.delete(category.id)
                _message.value = "Category deleted"
                load()
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not delete category"
            }
        }
    }

    fun messageShown() { _message.value = null }
}