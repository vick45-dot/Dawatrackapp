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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.victor.dawatrack.DawaViewModel
import com.victor.dawatrack.data.ProductWithStock

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockInScreen(vm: DawaViewModel, onBack: () -> Unit) {
    val products by vm.products.collectAsState()
    var selected by remember { mutableStateOf<ProductWithStock?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var qtyText by remember { mutableStateOf("") }
    var costText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    DawaScaffold(title = "Stock In (Purchases)", onBack = onBack) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(1) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Record incoming stock", fontWeight = FontWeight.SemiBold)
                        Text("Each restock updates the weighted average cost used for profit.",
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                            OutlinedTextField(
                                value = selected?.name ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Product") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor()
                            )
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                products.forEach { p ->
                                    DropdownMenuItem(
                                        text = { Text("${p.name}  (${qty(p.stockOnHand)} ${p.unit} on hand)") },
                                        onClick = { selected = p; expanded = false }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(value = qtyText, onValueChange = { qtyText = it },
                            label = { Text("Quantity received") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                        OutlinedTextField(value = costText, onValueChange = { costText = it },
                            label = { Text("Buying cost per unit (KES)") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                        OutlinedTextField(value = note, onValueChange = { note = it },
                            label = { Text("Note / supplier (optional)") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth())

                        selected?.let { p ->
                            LabeledRow("Current avg cost", kes(p.avgCost))
                        }

                        message?.let {
                            Text(it, color = if (isError) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary, fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = {
                                val p = selected
                                if (p == null) { message = "Select a product first."; isError = true }
                                else vm.recordPurchase(p.id, qtyText.toDoubleOrNull() ?: 0.0,
                                    costText.toDoubleOrNull() ?: -1.0, note) { err ->
                                    if (err == null) {
                                        message = "Stock recorded for ${p.name}."; isError = false
                                        qtyText = ""; costText = ""; note = ""
                                    } else { message = err; isError = true }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Record purchase") }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text("Tip: stock on hand is always calculated as purchases minus sales — it can never drift.",
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
