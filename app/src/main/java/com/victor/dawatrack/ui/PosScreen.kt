package com.victor.dawatrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.victor.dawatrack.DawaViewModel
import com.victor.dawatrack.data.Receipt
import kotlinx.coroutines.delay

@Composable
fun PosScreen(vm: DawaViewModel, nav: NavController, onBack: () -> Unit) {
    val products by vm.products.collectAsState()
    val cart by vm.cart.collectAsState()
    var search by remember { mutableStateOf("") }
    var showCheckout by remember { mutableStateOf(false) }
    var lastReceipt by remember { mutableStateOf<Receipt?>(null) }

    LaunchedEffect(Unit) { vm.refreshMyShift() }

    val filtered = products.filter {
        it.stockOnHand > 0 && (search.isBlank() || it.name.contains(search, ignoreCase = true))
    }
    val cartTotal = cart.sumOf { it.lineTotal }

    DawaScaffold(title = "Sell (POS)", onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            OutlinedTextField(value = search, onValueChange = { search = it },
                label = { Text("Search product") }, singleLine = true,
                modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))

            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.id }) { p ->
                    Card(
                        onClick = { vm.addToCart(p) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(p.name, fontWeight = FontWeight.SemiBold)
                                Text("${qty(p.stockOnHand)} ${p.unit} available", fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(kes(p.sellingPrice), fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (cart.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp)) {
                        Text("Cart", fontWeight = FontWeight.Bold)
                        cart.forEach { line ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(line.product.name, Modifier.weight(1f), fontSize = 14.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { vm.setCartQty(line.product.id, line.qty - 1) }) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Less")
                                    }
                                    Text(qty(line.qty), fontFamily = FontFamily.Monospace)
                                    IconButton(onClick = {
                                        if (line.qty + 1 <= line.product.stockOnHand)
                                            vm.setCartQty(line.product.id, line.qty + 1)
                                    }) { Icon(Icons.Filled.Add, contentDescription = "More") }
                                    Spacer(Modifier.width(6.dp))
                                    Text(kes(line.lineTotal), fontFamily = FontFamily.Monospace,
                                        fontSize = 13.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(onClick = { vm.clearCart() }) { Text("Clear") }
                            Button(onClick = { showCheckout = true }) {
                                Text("Checkout  •  ${kes(cartTotal)}")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCheckout) {
        CheckoutDialog(vm, cartTotal,
            onClose = { showCheckout = false },
            onSuccess = { receipt -> showCheckout = false; lastReceipt = receipt })
    }

    lastReceipt?.let { r ->
        AlertDialog(
            onDismissRequest = { lastReceipt = null },
            title = { Text("Sale recorded ✔") },
            text = {
                Column {
                    LabeledRow("Receipt", r.receiptNo)
                    LabeledRow("Method", r.method)
                    if (r.paymentRef.isNotBlank()) LabeledRow("Ref", r.paymentRef)
                    LabeledRow("Total", kes(r.total))
                }
            },
            confirmButton = {
                Button(onClick = { lastReceipt = null; nav.navigate("receipt/${r.id}") }) { Text("View receipt") }
            },
            dismissButton = { TextButton(onClick = { lastReceipt = null }) { Text("New sale") } }
        )
    }
}

@Composable
private fun CheckoutDialog(
    vm: DawaViewModel,
    total: Double,
    onClose: () -> Unit,
    onSuccess: (Receipt) -> Unit
) {
    val settings by vm.settings.collectAsState()
    var method by remember { mutableStateOf("CASH") }
    var phone by remember { mutableStateOf("") }
    var bankRef by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var stkSending by remember { mutableStateOf(false) }

    // Simulated STK push (same demo mode as the web app)
    LaunchedEffect(stkSending) {
        if (stkSending) {
            delay(2200)
            vm.checkout("MPESA", "") { err, receipt ->
                stkSending = false
                if (err == null && receipt != null) onSuccess(receipt) else error = err
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!stkSending) onClose() },
        title = { Text("Checkout — ${kes(total)}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("CASH", "MPESA", "BANK").forEach { m ->
                        FilterChip(selected = method == m, onClick = { if (!stkSending) method = m },
                            label = { Text(m) })
                    }
                }
                when (method) {
                    "CASH" -> Text("Cash sales require an open shift. The receipt is tied to your shift for reconciliation.",
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    "MPESA" -> {
                        val shortcode = settings["mpesaShortcode"] ?: ""
                        Text(if (shortcode.isBlank())
                            "Simulation mode: an STK push will be simulated for the demo."
                        else "Till/Paybill: $shortcode — STK push is simulated offline; enter the customer's number for the record.",
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(value = phone, onValueChange = { phone = it },
                            label = { Text("Customer phone (07XX...)") }, singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                        if (stkSending) {
                            Row(verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CircularProgressIndicator(Modifier.height(22.dp).width(22.dp), strokeWidth = 2.dp)
                                Text("STK push sent to ${phone.ifBlank { "customer" }}… waiting", fontSize = 13.sp)
                            }
                        }
                    }
                    "BANK" -> {
                        val bank = settings["bankName"] ?: ""
                        val acc = settings["bankAccount"] ?: ""
                        val accName = settings["bankAccountName"] ?: ""
                        if (bank.isNotBlank() || acc.isNotBlank()) {
                            Text("Customer pays to: $bank  $acc  ${if (accName.isNotBlank()) "($accName)" else ""}",
                                fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedTextField(value = bankRef, onValueChange = { bankRef = it },
                            label = { Text("Bank transaction reference (required)") }, singleLine = true)
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
            }
        },
        confirmButton = {
            Button(
                enabled = !stkSending,
                onClick = {
                    error = null
                    when (method) {
                        "MPESA" -> stkSending = true
                        else -> vm.checkout(method, if (method == "BANK") bankRef else "") { err, receipt ->
                            if (err == null && receipt != null) onSuccess(receipt) else error = err
                        }
                    }
                }
            ) { Text(if (method == "MPESA") "Send STK push" else "Record sale") }
        },
        dismissButton = { TextButton(onClick = onClose, enabled = !stkSending) { Text("Cancel") } }
    )
}
