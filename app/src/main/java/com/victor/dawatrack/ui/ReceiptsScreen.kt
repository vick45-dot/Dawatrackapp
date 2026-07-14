package com.victor.dawatrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.victor.dawatrack.DawaViewModel
import com.victor.dawatrack.data.Receipt
import com.victor.dawatrack.data.SaleItem
import com.victor.dawatrack.ui.theme.Loss
import com.victor.dawatrack.ui.theme.Pine
import com.victor.dawatrack.ui.theme.PineSoft
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val fmt = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")

private fun ts(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(fmt)

@Composable
fun ReceiptsScreen(vm: DawaViewModel, nav: NavController, onBack: () -> Unit) {
    val user by vm.currentUser.collectAsState()
    val all by vm.allReceipts.collectAsState()
    val isOwner = user?.role == "OWNER"
    val receipts = if (isOwner) all else all.filter { it.sellerId == user?.id }

    DawaScaffold(title = "Receipts", onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (isOwner) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Receipts", receipts.size.toString(), Modifier.weight(1f))
                    StatCard("Revenue", kes(receipts.sumOf { it.total }), Modifier.weight(1f))
                    StatCard("Profit", kes(receipts.sumOf { it.profit }), Modifier.weight(1f),
                        valueColor = Pine)
                }
                Spacer(Modifier.height(12.dp))
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(receipts, key = { it.id }) { r ->
                    Card(
                        onClick = { nav.navigate("receipt/${r.id}") },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(r.receiptNo, fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                                Pill(r.method, PineSoft, Pine)
                            }
                            Text("${ts(r.createdAt)} • ${r.sellerName}", fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(kes(r.total), fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold)
                                if (isOwner) {
                                    Text("profit ${kes(r.profit)}", fontFamily = FontFamily.Monospace,
                                        fontSize = 13.sp, color = if (r.profit >= 0) Pine else Loss)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptDetailScreen(vm: DawaViewModel, receiptId: Long, onBack: () -> Unit) {
    val user by vm.currentUser.collectAsState()
    val isOwner = user?.role == "OWNER"
    var receipt by remember { mutableStateOf<Receipt?>(null) }
    var items by remember { mutableStateOf<List<SaleItem>>(emptyList()) }

    LaunchedEffect(receiptId) {
        val (r, its) = vm.receiptDetail(receiptId)
        receipt = r; items = its
    }

    DawaScaffold(title = receipt?.receiptNo ?: "Receipt", onBack = onBack) { padding ->
        val r = receipt ?: return@DawaScaffold
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    LabeledRow("Date", ts(r.createdAt))
                    LabeledRow("Seller", r.sellerName)
                    LabeledRow("Method", r.method)
                    if (r.paymentRef.isNotBlank()) LabeledRow("Payment ref", r.paymentRef)
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    items.forEach { item ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${item.productName} × ${qty(item.qty)}", fontSize = 14.sp)
                            Text(kes(item.lineTotal), fontFamily = FontFamily.Monospace, fontSize = 14.sp)
                        }
                    }
                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                    LabeledRow("TOTAL", kes(r.total))
                    if (isOwner) {
                        LabeledRow("Cost (locked at sale)", kes(r.totalCost))
                        LabeledRow("Profit", kes(r.profit),
                            valueColor = if (r.profit >= 0) Pine else Loss)
                    }
                }
            }
        }
    }
}
