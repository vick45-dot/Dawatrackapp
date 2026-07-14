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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.victor.dawatrack.DawaViewModel
import com.victor.dawatrack.data.ProductWithStock
import com.victor.dawatrack.ui.theme.Amber
import com.victor.dawatrack.ui.theme.AmberSoft
import com.victor.dawatrack.ui.theme.PineSoft
import com.victor.dawatrack.ui.theme.Pine
import androidx.compose.foundation.layout.Box

@Composable
fun ProductsScreen(vm: DawaViewModel, onBack: () -> Unit) {
    val products by vm.products.collectAsState()
    var editing by remember { mutableStateOf<ProductWithStock?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    DawaScaffold(title = "Products", onBack = onBack) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(products, key = { it.id }) { p ->
                    Card(
                        onClick = { editing = p; showDialog = true },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(p.name, fontWeight = FontWeight.SemiBold)
                                if (p.isLow) Pill("LOW STOCK", AmberSoft, Amber)
                                else Pill("OK", PineSoft, Pine)
                            }
                            if (p.category.isNotBlank())
                                Text(p.category, fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            LabeledRow("Stock on hand", "${qty(p.stockOnHand)} ${p.unit}",
                                valueColor = if (p.isLow) Amber else null)
                            LabeledRow("Selling price", kes(p.sellingPrice))
                            LabeledRow("Avg cost (weighted)", kes(p.avgCost))
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = { editing = null; showDialog = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
                containerColor = MaterialTheme.colorScheme.primary
            ) { Icon(Icons.Filled.Add, contentDescription = "Add product", tint = MaterialTheme.colorScheme.onPrimary) }
        }
    }

    if (showDialog) {
        ProductDialog(vm, editing) { showDialog = false }
    }
}

@Composable
private fun ProductDialog(vm: DawaViewModel, editing: ProductWithStock?, onClose: () -> Unit) {
    var name by remember { mutableStateOf(editing?.name ?: "") }
    var category by remember { mutableStateOf(editing?.category ?: "") }
    var unit by remember { mutableStateOf(editing?.unit ?: "pcs") }
    var price by remember { mutableStateOf(editing?.sellingPrice?.toString() ?: "") }
    var low by remember { mutableStateOf(editing?.lowStockLevel?.toString() ?: "10") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(if (editing == null) "Add product" else "Edit product") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it },
                    label = { Text("Name") }, singleLine = true)
                OutlinedTextField(value = category, onValueChange = { category = it },
                    label = { Text("Category (optional)") }, singleLine = true)
                OutlinedTextField(value = unit, onValueChange = { unit = it },
                    label = { Text("Unit (pcs, box, bottle...)") }, singleLine = true)
                OutlinedTextField(value = price, onValueChange = { price = it },
                    label = { Text("Selling price (KES)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = low, onValueChange = { low = it },
                    label = { Text("Low stock alert level") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
                if (editing != null) {
                    Text("Note: stock cannot be edited directly — it is always calculated from purchases minus sales. Use Stock In to add stock.",
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                vm.saveProduct(editing?.id, name, category, unit,
                    price.toDoubleOrNull() ?: 0.0, low.toDoubleOrNull() ?: 10.0) { err ->
                    if (err == null) onClose() else error = err
                }
            }) { Text("Save") }
        },
        dismissButton = {
            Row {
                if (editing != null) {
                    TextButton(onClick = { vm.deactivateProduct(editing.id); onClose() }) {
                        Text("Deactivate", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onClose) { Text("Cancel") }
            }
        }
    )
}
