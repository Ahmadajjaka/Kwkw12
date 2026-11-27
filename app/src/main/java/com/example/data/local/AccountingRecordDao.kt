package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO providing standard CRUD operations and reactive Flow queries
 * for Purchases ([PurchaseEntity]), Sales ([SaleEntity]), and Products ([ProductEntity]).
 */
@Dao
interface AccountingRecordDao {

    // ─────────────────────────── Purchases CRUD ───────────────────────────

    @Query("SELECT * FROM purchases ORDER BY purchaseDateMs DESC, id DESC")
    fun observeAllPurchases(): Flow<List<PurchaseEntity>>

    @Query("SELECT * FROM purchases WHERE id = :id LIMIT 1")
    fun observePurchaseById(id: Long): Flow<PurchaseEntity?>

    @Query("SELECT COALESCE(SUM(totalAmount), 0.0) FROM purchases")
    fun observeTotalPurchasesAmount(): Flow<Double>

    @Query("SELECT * FROM purchases ORDER BY purchaseDateMs DESC, id DESC")
    suspend fun getAllPurchases(): List<PurchaseEntity>

    @Query("SELECT * FROM purchases WHERE id = :id LIMIT 1")
    suspend fun getPurchaseById(id: Long): PurchaseEntity?

    @Query("SELECT * FROM purchases WHERE syncId = :syncId LIMIT 1")
    suspend fun getPurchaseBySyncId(syncId: String): PurchaseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchase(purchase: PurchaseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchases(purchases: List<PurchaseEntity>): List<Long>

    @Update
    suspend fun updatePurchase(purchase: PurchaseEntity): Int

    @Delete
    suspend fun deletePurchase(purchase: PurchaseEntity): Int

    @Query("DELETE FROM purchases WHERE id = :id")
    suspend fun deletePurchaseById(id: Long): Int

    @Query("DELETE FROM purchases")
    suspend fun clearPurchases()

    // ─────────────────────────── Sales CRUD ───────────────────────────

    @Query("SELECT * FROM sales ORDER BY saleDateMs DESC, id DESC")
    fun observeAllSales(): Flow<List<SaleEntity>>

    @Query("SELECT * FROM sales WHERE id = :id LIMIT 1")
    fun observeSaleById(id: Long): Flow<SaleEntity?>

    @Query("SELECT COALESCE(SUM(netTotal), 0.0) FROM sales")
    fun observeTotalSalesAmount(): Flow<Double>

    @Query("SELECT * FROM sales ORDER BY saleDateMs DESC, id DESC")
    suspend fun getAllSales(): List<SaleEntity>

    @Query("SELECT * FROM sales WHERE id = :id LIMIT 1")
    suspend fun getSaleById(id: Long): SaleEntity?

    @Query("SELECT * FROM sales WHERE syncId = :syncId LIMIT 1")
    suspend fun getSaleBySyncId(syncId: String): SaleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: SaleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSales(sales: List<SaleEntity>): List<Long>

    @Update
    suspend fun updateSale(sale: SaleEntity): Int

    @Delete
    suspend fun deleteSale(sale: SaleEntity): Int

    @Query("DELETE FROM sales WHERE id = :id")
    suspend fun deleteSaleById(id: Long): Int

    @Query("DELETE FROM sales")
    suspend fun clearSales()

    // ─────────────────────────── Products CRUD ───────────────────────────

    @Query("SELECT * FROM products WHERE isArchived = 0 ORDER BY name ASC")
    fun observeActiveProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products ORDER BY id ASC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    fun observeProductById(id: Long): Flow<ProductEntity?>

    @Query("SELECT * FROM products ORDER BY name ASC")
    suspend fun getAllProducts(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Long): ProductEntity?

    @Query("SELECT * FROM products WHERE syncId = :syncId LIMIT 1")
    suspend fun getProductBySyncId(syncId: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>): List<Long>

    @Update
    suspend fun updateProduct(product: ProductEntity): Int

    @Delete
    suspend fun deleteProduct(product: ProductEntity): Int

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: Long): Int
}
