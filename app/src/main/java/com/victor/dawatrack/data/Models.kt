package com.victor.dawatrack.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * DawaTrack Android — same two-ledger philosophy as the web version:
 * stock on hand is NEVER stored. It is always calculated as
 * (total purchased) - (total sold), so numbers can't drift.
 */

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val passwordHash: String,      // pbkdf2:iterations:saltB64:hashB64
    val role: String,              // "OWNER" or "SELLER"
    val active: Boolean = true
)

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = "",
    val unit: String = "pcs",      // pcs, box, bottle, strip...
    val sellingPrice: Double,
    val lowStockLevel: Double = 10.0,
    val active: Boolean = true
)

/** Stock IN ledger. Every restock is a new row; weighted avg cost derives from these. */
@Entity(tableName = "purchases")
data class Purchase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val qty: Double,
    val unitCost: Double,
    val note: String = "",
    val createdAt: Long
)

/** One checkout = one receipt. Profit is locked here at sale time. */
@Entity(tableName = "receipts")
data class Receipt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val receiptNo: String,
    val sellerId: Long,
    val sellerName: String,
    val method: String,            // CASH, MPESA, BANK
    val paymentRef: String = "",
    val total: Double,
    val totalCost: Double,         // weighted avg cost at sale time (owner-only)
    val profit: Double,
    val shiftId: Long? = null,     // cash receipts are tied to the open shift
    val createdAt: Long
)

/** Stock OUT ledger. unitCost is the weighted average cost LOCKED at sale time. */
@Entity(tableName = "sale_items")
data class SaleItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val receiptId: Long,
    val productId: Long,
    val productName: String,
    val qty: Double,
    val unitPrice: Double,
    val unitCost: Double,
    val lineTotal: Double,
    val lineProfit: Double
)

/** Cash shift accountability: variance is permanently stamped at close. */
@Entity(tableName = "shifts")
data class Shift(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sellerId: Long,
    val sellerName: String,
    val openingFloat: Double,
    val openedAt: Long,
    val closedAt: Long? = null,
    val declaredCash: Double? = null,
    val expectedCash: Double? = null,
    val variance: Double? = null,  // declared - expected, stamped forever
    val status: String = "OPEN"    // OPEN or CLOSED
)

/** Owner-controlled settings stored in DB (same as web v4). */
@Entity(tableName = "settings")
data class Setting(
    @PrimaryKey val key: String,
    val value: String
)

/** Query projection: product + live calculated stock + weighted avg cost. */
data class ProductWithStock(
    val id: Long,
    val name: String,
    val category: String,
    val unit: String,
    val sellingPrice: Double,
    val lowStockLevel: Double,
    val stockOnHand: Double,
    val avgCost: Double
) {
    val isLow: Boolean get() = stockOnHand <= lowStockLevel
}
