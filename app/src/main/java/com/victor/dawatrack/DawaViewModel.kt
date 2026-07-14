package com.victor.dawatrack

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.victor.dawatrack.data.AppDatabase
import com.victor.dawatrack.data.Product
import com.victor.dawatrack.data.ProductWithStock
import com.victor.dawatrack.data.Purchase
import com.victor.dawatrack.data.Receipt
import com.victor.dawatrack.data.SaleItem
import com.victor.dawatrack.data.Security
import com.victor.dawatrack.data.Setting
import com.victor.dawatrack.data.Shift
import com.victor.dawatrack.data.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale
import kotlin.random.Random

data class CartLine(
    val product: ProductWithStock,
    val qty: Double
) {
    val lineTotal: Double get() = product.sellingPrice * qty
}

data class PeriodRow(
    val label: String,
    val revenue: Double,
    val cost: Double,
    val profit: Double,
    val receipts: Int
)

class DawaViewModel(app: Application) : AndroidViewModel(app) {

    private val db = AppDatabase.get(app)
    private val userDao = db.userDao()
    private val productDao = db.productDao()
    private val purchaseDao = db.purchaseDao()
    private val saleDao = db.saleDao()
    private val shiftDao = db.shiftDao()
    private val settingsDao = db.settingsDao()

    private val zone: ZoneId = ZoneId.systemDefault()

    // ---------- session ----------
    val currentUser = MutableStateFlow<User?>(null)
    val needsSetup = MutableStateFlow<Boolean?>(null) // null = still checking

    init {
        viewModelScope.launch { needsSetup.value = userDao.count() == 0 }
    }

    fun isOwner(): Boolean = currentUser.value?.role == "OWNER"

    fun setupOwner(username: String, password: String, pharmacyName: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            if (username.isBlank() || password.length < 4) {
                onDone("Username required and password must be at least 4 characters."); return@launch
            }
            val owner = User(username = username.trim(), passwordHash = Security.hash(password), role = "OWNER")
            userDao.insert(owner)
            settingsDao.put(Setting("pharmacyName", pharmacyName.ifBlank { "DawaTrack Pharmacy" }))
            needsSetup.value = false
            currentUser.value = userDao.findByUsername(username.trim())
            onDone(null)
        }
    }

    fun login(username: String, password: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            val user = userDao.findByUsername(username.trim())
            if (user == null || !user.active || !Security.verify(password, user.passwordHash)) {
                onDone("Invalid username or password.")
            } else {
                currentUser.value = user
                onDone(null)
            }
        }
    }

    fun logout() { currentUser.value = null; cart.value = emptyList() }

    // ---------- users (owner) ----------
    val users = userDao.all().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addSeller(username: String, password: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            if (username.isBlank() || password.length < 4) { onDone("Username and a 4+ char password required."); return@launch }
            if (userDao.findByUsername(username.trim()) != null) { onDone("Username already exists."); return@launch }
            userDao.insert(User(username = username.trim(), passwordHash = Security.hash(password), role = "SELLER"))
            onDone(null)
        }
    }

    fun toggleUserActive(user: User) {
        viewModelScope.launch { userDao.update(user.copy(active = !user.active)) }
    }

    // ---------- products & stock ----------
    val products = productDao.productsWithStock()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lowStockCount = products.map { list -> list.count { it.isLow } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun saveProduct(existingId: Long?, name: String, category: String, unit: String,
                    sellingPrice: Double, lowStockLevel: Double, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            if (name.isBlank() || sellingPrice <= 0) { onDone("Name and a selling price above 0 are required."); return@launch }
            if (existingId == null) {
                productDao.insert(Product(name = name.trim(), category = category.trim(),
                    unit = unit.trim().ifBlank { "pcs" }, sellingPrice = sellingPrice, lowStockLevel = lowStockLevel))
            } else {
                val existing = productDao.byId(existingId) ?: return@launch onDone("Product not found.")
                productDao.update(existing.copy(name = name.trim(), category = category.trim(),
                    unit = unit.trim().ifBlank { "pcs" }, sellingPrice = sellingPrice, lowStockLevel = lowStockLevel))
            }
            onDone(null)
        }
    }

    fun deactivateProduct(id: Long) {
        viewModelScope.launch { productDao.byId(id)?.let { productDao.update(it.copy(active = false)) } }
    }

    fun recordPurchase(productId: Long, qty: Double, unitCost: Double, note: String, onDone: (String?) -> Unit) {
        viewModelScope.launch {
            if (qty <= 0 || unitCost < 0) { onDone("Quantity must be above 0 and cost cannot be negative."); return@launch }
            purchaseDao.insert(Purchase(productId = productId, qty = qty, unitCost = unitCost,
                note = note.trim(), createdAt = System.currentTimeMillis()))
            onDone(null)
        }
    }

    // ---------- shifts ----------
    val allShifts = shiftDao.all().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _myOpenShift = MutableStateFlow<Shift?>(null)
    val myOpenShift: StateFlow<Shift?> = _myOpenShift

    fun refreshMyShift() {
        val user = currentUser.value ?: return
        viewModelScope.launch { _myOpenShift.value = shiftDao.openShiftFor(user.id) }
    }

    fun openShift(openingFloat: Double, onDone: (String?) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            if (shiftDao.openShiftFor(user.id) != null) { onDone("You already have an open shift."); return@launch }
            if (openingFloat < 0) { onDone("Opening float cannot be negative."); return@launch }
            shiftDao.insert(Shift(sellerId = user.id, sellerName = user.username,
                openingFloat = openingFloat, openedAt = System.currentTimeMillis()))
            refreshMyShift()
            onDone(null)
        }
    }

    fun closeShift(declaredCash: Double, onDone: (String?, Shift?) -> Unit) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val shift = shiftDao.openShiftFor(user.id) ?: return@launch onDone("No open shift to close.", null)
            val cashSales = saleDao.cashTotalForShift(shift.id)
            val expected = shift.openingFloat + cashSales
            val variance = declaredCash - expected
            val closed = shift.copy(closedAt = System.currentTimeMillis(), declaredCash = declaredCash,
                expectedCash = expected, variance = variance, status = "CLOSED")
            shiftDao.update(closed)
            refreshMyShift()
            onDone(null, closed)
        }
    }

    // ---------- POS / cart ----------
    val cart = MutableStateFlow<List<CartLine>>(emptyList())

    fun addToCart(product: ProductWithStock) {
        val list = cart.value.toMutableList()
        val idx = list.indexOfFirst { it.product.id == product.id }
        if (idx >= 0) list[idx] = list[idx].copy(qty = list[idx].qty + 1)
        else list.add(CartLine(product, 1.0))
        cart.value = list
    }

    fun setCartQty(productId: Long, qty: Double) {
        cart.value = cart.value.mapNotNull { line ->
            if (line.product.id == productId) { if (qty <= 0) null else line.copy(qty = qty) } else line
        }
    }

    fun clearCart() { cart.value = emptyList() }

    /**
     * Checkout — mirrors the web app's transactional flow:
     * 1. Re-check live stock for every line (prevents overselling).
     * 2. CASH requires an open shift; receipt is stamped with the shift id.
     * 3. Weighted average cost is read NOW and locked into each sale item.
     * All inside a single Room transaction.
     */
    fun checkout(method: String, paymentRef: String, onDone: (String?, Receipt?) -> Unit) {
        val user = currentUser.value ?: return
        val lines = cart.value
        viewModelScope.launch {
            if (lines.isEmpty()) { onDone("Cart is empty.", null); return@launch }

            var shiftId: Long? = null
            if (method == "CASH") {
                val shift = shiftDao.openShiftFor(user.id)
                if (shift == null) { onDone("Open a shift with an opening float before taking cash.", null); return@launch }
                shiftId = shift.id
            }
            if (method == "BANK" && paymentRef.isBlank()) {
                onDone("A bank transaction reference is required before recording.", null); return@launch
            }

            try {
                val receipt = db.withTransaction {
                    // 1. stock check
                    for (line in lines) {
                        val onHand = productDao.stockOnHand(line.product.id)
                        if (onHand < line.qty) {
                            throw IllegalStateException("Not enough stock for ${line.product.name} (have ${trim(onHand)}, need ${trim(line.qty)}).")
                        }
                    }
                    // 2. receipt number R-yyyyMMdd-XXX
                    val today = LocalDate.now(zone)
                    val dayStart = today.atStartOfDay(zone).toInstant().toEpochMilli()
                    val dayEnd = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
                    val seq = saleDao.countForDay(dayStart, dayEnd) + 1
                    val receiptNo = "R-" + today.format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + seq.toString().padStart(3, '0')

                    // 3. lock costs and totals
                    var total = 0.0; var totalCost = 0.0
                    val prepared = lines.map { line ->
                        val avgCost = productDao.avgCost(line.product.id)
                        val lineTotal = line.product.sellingPrice * line.qty
                        val lineCost = avgCost * line.qty
                        total += lineTotal; totalCost += lineCost
                        Triple(line, avgCost, lineTotal)
                    }
                    val profit = total - totalCost

                    val ref = if (method == "MPESA" && paymentRef.isBlank()) simulatedMpesaRef() else paymentRef.trim()
                    val receiptId = saleDao.insertReceipt(
                        Receipt(receiptNo = receiptNo, sellerId = user.id, sellerName = user.username,
                            method = method, paymentRef = ref, total = total, totalCost = totalCost,
                            profit = profit, shiftId = shiftId, createdAt = System.currentTimeMillis())
                    )
                    prepared.forEach { (line, avgCost, lineTotal) ->
                        saleDao.insertItem(SaleItem(receiptId = receiptId, productId = line.product.id,
                            productName = line.product.name, qty = line.qty, unitPrice = line.product.sellingPrice,
                            unitCost = avgCost, lineTotal = lineTotal,
                            lineProfit = lineTotal - avgCost * line.qty))
                    }
                    saleDao.receiptById(receiptId)!!
                }
                cart.value = emptyList()
                onDone(null, receipt)
            } catch (e: IllegalStateException) {
                onDone(e.message ?: "Checkout failed.", null)
            }
        }
    }

    private fun simulatedMpesaRef(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ123456789"
        return "S" + (1..9).map { chars[Random.nextInt(chars.length)] }.joinToString("")
    }

    // ---------- receipts ----------
    val allReceipts = saleDao.allReceipts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun receiptDetail(id: Long): Pair<Receipt?, List<SaleItem>> {
        val r = saleDao.receiptById(id)
        return Pair(r, if (r != null) saleDao.itemsFor(id) else emptyList())
    }

    // ---------- analytics ----------
    suspend fun analytics(period: String): List<PeriodRow> {
        val now = LocalDate.now(zone)
        val from: Long = when (period) {
            "DAILY" -> now.minusDays(13).atStartOfDay(zone).toInstant().toEpochMilli()
            "WEEKLY" -> now.minusWeeks(11).atStartOfDay(zone).toInstant().toEpochMilli()
            "MONTHLY" -> now.minusMonths(11).withDayOfMonth(1).atStartOfDay(zone).toInstant().toEpochMilli()
            else -> 0L
        }
        val receipts = saleDao.receiptsSince(from)
        val wf = WeekFields.of(Locale.getDefault())
        // keep chronological order
        return receipts.sortedBy { it.createdAt }
            .groupBy { r ->
                val d = Instant.ofEpochMilli(r.createdAt).atZone(zone).toLocalDate()
                when (period) {
                    "DAILY" -> d.format(DateTimeFormatter.ofPattern("dd MMM"))
                    "WEEKLY" -> "Wk ${d.get(wf.weekOfWeekBasedYear())} '${d.format(DateTimeFormatter.ofPattern("yy"))}"
                    "MONTHLY" -> d.format(DateTimeFormatter.ofPattern("MMM yyyy"))
                    else -> d.year.toString()
                }
            }
            .map { (label, rs) ->
                PeriodRow(label,
                    revenue = rs.sumOf { it.total },
                    cost = rs.sumOf { it.totalCost },
                    profit = rs.sumOf { it.profit },
                    receipts = rs.size)
            }
    }

    // ---------- settings ----------
    val settings = settingsDao.all()
        .map { list -> list.associate { it.key to it.value } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun saveSetting(key: String, value: String) {
        viewModelScope.launch { settingsDao.put(Setting(key, value.trim())) }
    }

    private fun trim(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString() else String.format(Locale.US, "%.2f", v)
}
