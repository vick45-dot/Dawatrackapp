package com.victor.dawatrack.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT COUNT(*) FROM users") suspend fun count(): Int
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): User?
    @Query("SELECT * FROM users ORDER BY role, username")
    fun all(): Flow<List<User>>
    @Insert suspend fun insert(user: User): Long
    @Update suspend fun update(user: User)
}

@Dao
interface ProductDao {
    @Query(
        """
        SELECT p.id, p.name, p.category, p.unit, p.sellingPrice, p.lowStockLevel,
          IFNULL((SELECT SUM(qty) FROM purchases WHERE productId = p.id), 0) -
          IFNULL((SELECT SUM(qty) FROM sale_items WHERE productId = p.id), 0) AS stockOnHand,
          CASE WHEN IFNULL((SELECT SUM(qty) FROM purchases WHERE productId = p.id), 0) > 0
               THEN (SELECT SUM(qty * unitCost) FROM purchases WHERE productId = p.id) /
                    (SELECT SUM(qty) FROM purchases WHERE productId = p.id)
               ELSE 0 END AS avgCost
        FROM products p
        WHERE p.active = 1
        ORDER BY p.name
        """
    )
    fun productsWithStock(): Flow<List<ProductWithStock>>

    @Query(
        """
        SELECT IFNULL((SELECT SUM(qty) FROM purchases WHERE productId = :productId), 0) -
               IFNULL((SELECT SUM(qty) FROM sale_items WHERE productId = :productId), 0)
        """
    )
    suspend fun stockOnHand(productId: Long): Double

    @Query(
        """
        SELECT CASE WHEN IFNULL(SUM(qty), 0) > 0
               THEN SUM(qty * unitCost) / SUM(qty) ELSE 0 END
        FROM purchases WHERE productId = :productId
        """
    )
    suspend fun avgCost(productId: Long): Double

    @Query("SELECT * FROM products WHERE id = :id") suspend fun byId(id: Long): Product?
    @Insert suspend fun insert(product: Product): Long
    @Update suspend fun update(product: Product)
}

@Dao
interface PurchaseDao {
    @Insert suspend fun insert(purchase: Purchase): Long
    @Query(
        """
        SELECT pu.id, pu.productId, pu.qty, pu.unitCost, pu.note, pu.createdAt
        FROM purchases pu ORDER BY pu.createdAt DESC LIMIT 100
        """
    )
    fun recent(): Flow<List<Purchase>>
}

@Dao
interface SaleDao {
    @Insert suspend fun insertReceipt(receipt: Receipt): Long
    @Insert suspend fun insertItem(item: SaleItem): Long

    @Query("SELECT * FROM receipts ORDER BY createdAt DESC")
    fun allReceipts(): Flow<List<Receipt>>

    @Query("SELECT * FROM receipts WHERE sellerId = :sellerId ORDER BY createdAt DESC")
    fun receiptsBySeller(sellerId: Long): Flow<List<Receipt>>

    @Query("SELECT * FROM receipts WHERE id = :id") suspend fun receiptById(id: Long): Receipt?
    @Query("SELECT * FROM sale_items WHERE receiptId = :receiptId") suspend fun itemsFor(receiptId: Long): List<SaleItem>

    @Query("SELECT COUNT(*) FROM receipts WHERE createdAt >= :dayStart AND createdAt < :dayEnd")
    suspend fun countForDay(dayStart: Long, dayEnd: Long): Int

    @Query("SELECT IFNULL(SUM(total),0) FROM receipts WHERE shiftId = :shiftId AND method = 'CASH'")
    suspend fun cashTotalForShift(shiftId: Long): Double

    @Query("SELECT * FROM receipts WHERE createdAt >= :from ORDER BY createdAt")
    suspend fun receiptsSince(from: Long): List<Receipt>
}

@Dao
interface ShiftDao {
    @Query("SELECT * FROM shifts WHERE sellerId = :sellerId AND status = 'OPEN' LIMIT 1")
    suspend fun openShiftFor(sellerId: Long): Shift?

    @Query("SELECT * FROM shifts WHERE sellerId = :sellerId AND status = 'OPEN' LIMIT 1")
    fun openShiftFlow(sellerId: Long): Flow<Shift?>

    @Query("SELECT * FROM shifts ORDER BY openedAt DESC")
    fun all(): Flow<List<Shift>>

    @Insert suspend fun insert(shift: Shift): Long
    @Update suspend fun update(shift: Shift)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings") fun all(): Flow<List<Setting>>
    @Query("SELECT value FROM settings WHERE `key` = :key") suspend fun get(key: String): String?
    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun put(setting: Setting)
}
