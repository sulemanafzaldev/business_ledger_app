package com.bkuc.businessledger.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE")
    suspend fun getAll(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ProductEntity?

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

    @Query("SELECT * FROM expenses WHERE expense_date >= :date ORDER BY expense_date")
    suspend fun getSince(date: String): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(expense: ExpenseEntity)
}
