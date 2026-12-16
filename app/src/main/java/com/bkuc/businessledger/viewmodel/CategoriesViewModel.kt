package com.bkuc.businessledger.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.bkuc.businessledger.data.Category
import com.bkuc.businessledger.data.CategoryInput
import com.bkuc.businessledger.repo.CategoriesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CategoriesViewModel(private val repo: CategoriesRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    val items = query.debounce(250).flatMapLatest(repo::pagedCategories).cachedIn(viewModelScope)

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    fun onSearch(text: String) { query.value = text.trim() }

    fun save(id: String?, input: CategoryInput) {
        viewModelScope.launch {
            try {
                if (id == null) repo.add(input) else repo.update(id, input)
                _message.value = if (id == null) "Category added" else "Category updated"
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
            } catch (e: Exception) {
                _message.value = e.message ?: "Could not delete category"
            }
        }
    }

    fun messageShown() { _message.value = null }
}
