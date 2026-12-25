package com.bkuc.businessledger.data.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.bkuc.businessledger.data.CategoryInput
import com.bkuc.businessledger.data.ExpenseInput
import com.bkuc.businessledger.data.ExpenseRow
import com.bkuc.businessledger.data.Product
import com.bkuc.businessledger.data.ProductInput

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val unit: String?,
    val category: String?,
    val description: String?,
    val stock: Int,
    @ColumnInfo(name = "low_stock_level") val lowStockLevel: Int,
    @ColumnInfo(name = "purchase_price") val purchasePrice: Double,
    @ColumnInfo(name = "sale_price") val salePrice: Double
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String?
)

@Entity(
    tableName = "sales",
    indices = [Index(value = ["product_id"], name = "index_sales_product_id")],
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class SaleEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "product_id") val productId: String,
    val quantity: Int,
    @ColumnInfo(name = "unit_price") val unitPrice: Double,
    @ColumnInfo(name = "unit_cost") val unitCost: Double,
    val total: Double,
    val profit: Double,
    @ColumnInfo(name = "customer_name") val customerName: String?,
    val note: String?,
    @ColumnInfo(name = "sale_date") val saleDate: String,
    @ColumnInfo(name = "created_at") val createdAt: Long
)

@Entity(
    tableName = "purchases",
    indices = [Index(value = ["product_id"], name = "index_purchases_product_id")],
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class PurchaseEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "product_id") val productId: String,
    val supplier: String?,
    val quantity: Int,
    @ColumnInfo(name = "unit_cost") val unitCost: Double,
    val total: Double,
    @ColumnInfo(name = "purchase_date") val purchaseDate: String,
    @ColumnInfo(name = "created_at") val createdAt: Long
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val title: String?,
    val amount: Double,
    @ColumnInfo(name = "expense_date") val expenseDate: String,
    @ColumnInfo(name = "created_at") val createdAt: Long
)

data class SaleWithProduct(
    @Embedded val sale: SaleEntity,
    @ColumnInfo(name = "product_name") val productName: String,
    @ColumnInfo(name = "product_unit") val productUnit: String?
)

data class PurchaseWithProduct(
    @Embedded val purchase: PurchaseEntity,
    @ColumnInfo(name = "product_name") val productName: String,
    @ColumnInfo(name = "product_unit") val productUnit: String?
)

fun ProductEntity.toDomain() = Product(
    id = id,
    name = name,
    unit = unit,
    category = category,
    description = description,
    stock = stock,
    lowStockLevel = lowStockLevel,
    purchasePrice = purchasePrice,
    salePrice = salePrice
)

fun Product.toEntity() = ProductEntity(
    id = id,
    name = name,
    unit = unit,
    category = category,
    description = description,
    stock = stock,
    lowStockLevel = lowStockLevel,
    purchasePrice = purchasePrice,
    salePrice = salePrice
)

fun ProductInput.toEntity(id: String) = ProductEntity(
    id = id,
    name = name.trim(),
    unit = unit?.trim()?.ifEmpty { null },
    category = category?.trim()?.ifEmpty { null },
    description = null,
    stock = stock,
    lowStockLevel = lowStockLevel,
    purchasePrice = purchasePrice,
    salePrice = salePrice
)

fun CategoryEntity.toDomain() = com.bkuc.businessledger.data.Category(
    id = id,
    name = name,
    description = description
)

fun CategoryInput.toEntity(id: String) = CategoryEntity(
    id = id,
    name = name.trim(),
    description = description?.trim()?.ifEmpty { null }
)

fun SaleWithProduct.toDomain() = com.bkuc.businessledger.data.Sale(
    id = sale.id,
    quantity = sale.quantity,
    unitPrice = sale.unitPrice,
    total = sale.total,
    profit = sale.profit,
    customerName = sale.customerName,
    saleDate = sale.saleDate,
    products = com.bkuc.businessledger.data.ProductRef(productName, productUnit),
    note = sale.note
)

fun PurchaseWithProduct.toDomain() = com.bkuc.businessledger.data.Purchase(
    id = purchase.id,
    supplier = purchase.supplier,
    quantity = purchase.quantity,
    unitCost = purchase.unitCost,
    total = purchase.total,
    purchaseDate = purchase.purchaseDate,
    products = com.bkuc.businessledger.data.ProductRef(productName, productUnit)
)

fun ExpenseEntity.toDomain() = ExpenseRow(
    id = id,
    title = title,
    amount = amount,
    expenseDate = expenseDate
)

fun ExpenseInput.toEntity(id: String, createdAt: Long) = ExpenseEntity(
    id = id,
    title = title?.trim()?.ifEmpty { null },
    amount = amount,
    expenseDate = expenseDate,
    createdAt = createdAt
)
