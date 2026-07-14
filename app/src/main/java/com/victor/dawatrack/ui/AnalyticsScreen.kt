package com.victor.dawatrack.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.victor.dawatrack.DawaViewModel
import com.victor.dawatrack.PeriodRow
import com.victor.dawatrack.ui.theme.Loss
import com.victor.dawatrack.ui.theme.Pine
import com.victor.dawatrack.ui.theme.PineSoft

private val periods = listOf("DAILY", "WEEKLY", "MONTHLY", "YEARLY")

@Composable
fun AnalyticsScreen(vm: DawaViewModel, onBack: () -> Unit) {
    var period by remember { mutableStateOf("DAILY") }
    var rows by remember { mutableStateOf<List<PeriodRow>>(emptyList()) }

    LaunchedEffect(period) { rows = vm.analytics(period) }

    val totalRevenue = rows.sumOf { it.revenue }
    val totalProfit = rows.sumOf { it.profit }
    val margin = if (totalRevenue > 0) totalProfit / totalRevenue * 100 else 0.0

    DawaScaffold(title = "Profit & Loss", onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                periods.forEachIndexed { i, p ->
                    SegmentedButton(
                        selected = period == p,
                        onClick = { period = p },
                        shape = SegmentedButtonDefaults.itemShape(index = i, count = periods.size)
                    ) { Text(p.lowercase().replaceFirstChar { it.uppercase() }, fontSize = 12.sp) }
                }
            }
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Revenue", kes(totalRevenue), Modifier.weight(1f))
                StatCard("Profit", kes(totalProfit), Modifier.weight(1f),
                    valueColor = if (totalProfit >= 0) Pine else Loss)
                StatCard("Margin", String.format("%.1f%%", margin), Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))

            if (rows.isEmpty()) {
                Text("No sales recorded for this period yet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                // Revenue vs Profit bar chart (Compose Canvas — no library needed)
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            LegendDot(PineSoft, "Revenue")
                            LegendDot(Pine, "Profit")
                        }
                        Spacer(Modifier.height(8.dp))
                        val maxVal = rows.maxOf { maxOf(it.revenue, it.profit) }.coerceAtLeast(1.0)
                        Canvas(Modifier.fillMaxWidth().height(160.dp)) {
                            val n = rows.size
                            val group = size.width / n
                            val barW = (group * 0.32f).coerceAtMost(40f)
                            rows.forEachIndexed { i, r ->
                                val x = i * group + group / 2
                                val revH = (r.revenue / maxVal * size.height).toFloat()
                                val proH = (r.profit.coerceAtLeast(0.0) / maxVal * size.height).toFloat()
                                drawRect(color = PineSoft,
                                    topLeft = Offset(x - barW, size.height - revH),
                                    size = Size(barW, revH))
                                drawRect(color = Pine,
                                    topLeft = Offset(x, size.height - proH),
                                    size = Size(barW, proH))
                            }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            rows.forEach {
                                Text(it.label, fontSize = 9.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))

                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(rows.reversed()) { r ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(r.label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("${r.receipts} receipt(s)", fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(kes(r.revenue), fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                                    Text("profit ${kes(r.profit)}", fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp, color = if (r.profit >= 0) Pine else Loss)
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
private fun LegendDot(color: androidx.compose.ui.graphics.Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Text(label, fontSize = 12.sp)
    }
}
