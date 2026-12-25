package com.bkuc.businessledger.repo

import com.bkuc.businessledger.data.Category
import com.bkuc.businessledger.data.CategoryInput
import com.bkuc.businessledger.data.local.BusinessLedgerDatabase
import com.bkuc.businessledger.data.local.toDomain
import com.bkuc.businessledger.data.local.toEntity
import androidx.room.withTransaction
import androidx.paging.Pager
import com.bkuc.businessledger.data.local.LocalPaging
import kotlinx.coroutines.flow.map
import androidx.paging.map
import java.util.UUID

class CategoriesRepository(private val database: BusinessLedgerDatabase) {

    suspend fun list(): List<Category> =
        database.categoryDao().getAll().map { it.toDomain() }

    fun pagedCategories(query: String) = Pager(LocalPaging.config) {
        database.categoryDao().page(query.trim())
    }.flow.map { page -> page.map { it.toDomain() } }

    suspend fun add(input: CategoryInput) {
        validate(input)
        database.withTransaction {
            val category = input.toEntity(UUID.randomUUID().toString())
            require(!database.categoryDao().hasDuplicate(category.name, "")) {
                "A category with this name already exists"
            }
            database.categoryDao().insert(category)
        }
    }

    suspend fun update(id: String, input: CategoryInput) {
        validate(input)
        database.withTransaction {
            val current = database.categoryDao().getById(id)
                ?: throw IllegalArgumentException("Category no longer exists")
            val category = input.toEntity(id)
            require(!database.categoryDao().hasDuplicate(category.name, id)) {
                "A category with this name already exists"
            }
            database.productDao().renameCategoryReferences(current.name, category.name)
            database.categoryDao().update(category)
        }
    }

    suspend fun delete(id: String) = database.withTransaction {
        val category = database.categoryDao().getById(id) ?: return@withTransaction
        database.productDao().clearCategoryReferences(category.name)
        database.categoryDao().deleteById(id)
    }

    private fun validate(input: CategoryInput) {
        require(input.name.isNotBlank()) { "Category name cannot be empty" }
    }
}
