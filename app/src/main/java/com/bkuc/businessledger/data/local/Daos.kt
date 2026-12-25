package com.bkuc.businessledger.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.paging.PagingSource

data class SalesAggregate(val total: Double, val profit: Double, val units: Long)
data class PurchasesAggregate(val total: Double, val count: Long, val units: Long)
data class ExpensesAggregate(val total: Double, val count: Long)

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE")
    suspend fun getAll(): List<ProductEntity>

    @Query("""
        SELECT * FROM products
        WHERE (:query = '' OR LOWER(name) LIKE '%' || LOWER(:query) || '%'
            OR LOWER(COALESCE(category, '')) LIKE '%' || LOWER(:query) || '%')
          AND (:category IS NULL OR LOWER(TRIM(COALESCE(category, ''))) = LOWER(TRIM(:category)))
          AND (
            :status = 0
            OR (:status = 1 AND stock > low_stock_level)
            OR (:status = 2 AND stock > 0 AND stock <= low_stock_level)
            OR (:status = 3 AND stock <= 0)
          )
        ORDER BY name COLLATE NOCASE
    """)
    fun page(
        query: String,
        status: Int,
        category: String?
    ): PagingSource<Int, ProductEntity>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun countAll(): Int

    @Query("""
        SELECT name FROM categories
        UNION
        SELECT category AS name FROM products
            WHERE category IS NOT NULL AND TRIM(category) != ''
        ORDER BY name COLLATE NOCASE
    """)
    suspend fun getCategoryOptions(): List<String>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProductEntity?

    @Query("""
        UPDATE products SET category = :newName
        WHERE LOWER(TRIM(COALESCE(category, ''))) = LOWER(TRIM(:oldName))
    """)
    suspend fun renameCategoryReferences(oldName: String, newName: String)

    @Query("""
        UPDATE products SET category = NULL
        WHERE LOWER(TRIM(COALESCE(category, ''))) = LOWER(TRIM(:categoryName))
    """)
    suspend fun clearCategoryReferences(categoryName: String)

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM products
            WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name))
              AND LOWER(TRIM(COALESCE(unit, ''))) = LOWER(TRIM(COALESCE(:unit, '')))
              AND LOWER(TRIM(COALESCE(category, ''))) = LOWER(TRIM(COALESCE(:category, '')))
              AND id != :excludedId
        )
    """)
    suspend fun hasDuplicate(
        name: String,
        unit: String?,
        category: String?,
        excludedId: String
    ): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(product: ProductEntity)

    @Update
    suspend fun update(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name COLLATE NOCASE")
    suspend fun getAll(): List<CategoryEntity>

    @Query("""
        SELECT * FROM categories
        WHERE (:query = '' OR LOWER(name) LIKE '%' || LOWER(:query) || '%'
            OR LOWER(COALESCE(description, '')) LIKE '%' || LOWER(:query) || '%')
        ORDER BY name COLLATE NOCASE
    """)
    fun page(query: String): PagingSource<Int, CategoryEntity>

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CategoryEntity?

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM categories
            WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name))
              AND id != :excludedId
        )
    """)
    suspend fun hasDuplicate(name: String, excludedId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(category: CategoryEntity)

    @Update
    suspend fun update(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface SaleDao {
    @Query("""
        SELECT sales.*, products.name AS product_name, products.unit AS product_unit
        FROM sales INNER JOIN products ON sales.product_id = products.id
        ORDER BY sales.sale_date DESC, sales.created_at DESC
    """)
    suspend fun getAllWithProduct(): List<SaleWithProduct>

    @Query("""
        SELECT sales.*, products.name AS product_name, products.unit AS product_unit
        FROM sales INNER JOIN products ON sales.product_id = products.id
        WHERE (:query = '' OR LOWER(products.name) LIKE '%' || LOWER(:query) || '%'
            OR LOWER(COALESCE(products.unit, '')) LIKE '%' || LOWER(:query) || '%'
            OR LOWER(COALESCE(sales.customer_name, '')) LIKE '%' || LOWER(:query) || '%')
        ORDER BY sales.sale_date DESC, sales.created_at DESC
    """)
    fun page(query: String): PagingSource<Int, SaleWithProduct>

    @Query("""
        SELECT COALESCE(SUM(total), 0) AS total,
               COALESCE(SUM(profit), 0) AS profit,
               COALESCE(SUM(quantity), 0) AS units
        FROM sales
    """)
    suspend fun getAggregate(): SalesAggregate

    @Query("""
        SELECT sales.*, products.name AS product_name, products.unit AS product_unit
        FROM sales INNER JOIN products ON sales.product_id = products.id
        ORDER BY sales.sale_date DESC, sales.created_at DESC
        LIMIT :limit
    """)
    suspend fun getRecentWithProduct(limit: Int): List<SaleWithProduct>

    @Query("""
        SELECT sales.*, products.name AS product_name, products.unit AS product_unit
        FROM sales INNER JOIN products ON sales.product_id = products.id
        WHERE sales.product_id = :productId
        ORDER BY sales.sale_date DESC, sales.created_at DESC
    """)
    suspend fun getForProduct(productId: String): List<SaleWithProduct>

    @Query("SELECT * FROM sales WHERE sale_date >= :date ORDER BY sale_date")
    suspend fun getSince(date: String): List<SaleEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(sales: List<SaleEntity>)
}

@Dao
interface PurchaseDao {
    @Query("""
        SELECT purchases.*, products.name AS product_name, products.unit AS product_unit
        FROM purchases INNER JOIN products ON purchases.product_id = products.id
        ORDER BY purchases.purchase_date DESC, purchases.created_at DESC
    """)
    suspend fun getAllWithProduct(): List<PurchaseWithProduct>

    @Query("""
        SELECT purchases.*, products.name AS product_name, products.unit AS product_unit
        FROM purchases INNER JOIN products ON purchases.product_id = products.id
        WHERE (:query = '' OR LOWER(products.name) LIKE '%' || LOWER(:query) || '%'
            OR LOWER(COALESCE(products.unit, '')) LIKE '%' || LOWER(:query) || '%'
            OR LOWER(COALESCE(purchases.supplier, '')) LIKE '%' || LOWER(:query) || '%')
        ORDER BY purchases.purchase_date DESC, purchases.created_at DESC
    """)
    fun page(query: String): PagingSource<Int, PurchaseWithProduct>

    @Query("""
        SELECT COALESCE(SUM(total), 0) AS total,
               COUNT(*) AS count,
               COALESCE(SUM(quantity), 0) AS units
        FROM purchases
    """)
    suspend fun getAggregate(): PurchasesAggregate

    @Query("""
        SELECT purchases.*, products.name AS product_name, products.unit AS product_unit
        FROM purchases INNER JOIN products ON purchases.product_id = products.id
        WHERE purchases.product_id = :productId
        ORDER BY purchases.purchase_date DESC, purchases.created_at DESC
    """)
    suspend fun getForProduct(productId: String): List<PurchaseWithProduct>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(purchase: PurchaseEntity)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY expense_date DESC, created_at DESC")
    suspend fun getAll(): List<ExpenseEntity>

    @Query("""
        SELECT * FROM expenses
        WHERE (:query = '' OR LOWER(COALESCE(title, '')) LIKE '%' || LOWER(:query) || '%')
        ORDER BY expense_date DESC, created_at DESC
    """)
    fun page(query: String): PagingSource<Int, ExpenseEntity>

    @Query("""
        SELECT COALESCE(SUM(amount), 0) AS total, COUNT(*) AS count
        FROM expenses
    """)
    suspend fun getAggregate(): ExpensesAggregate

    @Query("SELECT * FROM expenses WHERE expense_date >= :date ORDER BY expense_date")
    suspend fun getSince(date: String): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(expense: ExpenseEntity)
}
