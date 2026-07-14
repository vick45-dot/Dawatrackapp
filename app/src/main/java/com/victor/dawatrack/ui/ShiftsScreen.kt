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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.victor.dawatrack.DawaViewModel
import com.victor.dawatrack.data.Shift
import com.victor.dawatrack.ui.theme.Amber
import com.victor.dawatrack.ui.theme.AmberSoft
import com.victor.dawatrack.ui.theme.Loss
import com.victor.dawatrack.ui.theme.Pine
import com.victor.dawatrack.ui.theme.PineSoft
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.abs

private val fmt = DateTimeFormatter.ofPattern("dd MMM, HH:mm")
private fun ts(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(fmt)

@Composable
fun ShiftsScreen(vm: DawaViewModel, onBack: () -> Unit) {
    val user by vm.currentUser.collectAsState()
    val isOwner = user?.role == "OWNER"
    val myShift by vm.myOpenShift.collectAsState()
    val allShifts by vm.allShifts.collectAsState()
    var showOpen by remember { mutableStateOf(false) }
    var showClose by remember { mutableStateOf(false) }
    var closedResult by remember { mutableStateOf<Shift?>(null) }

    LaunchedEffect(Unit) { vm.refreshMyShift() }

    DawaScaffold(title = if (isOwner) "Shifts (all sellers)" else "My Shift", onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {

            // my current shift card
            Card(colors = CardDefaults.cardColors(
                containerColor = if (myShift != null) PineSoft else MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    if (myShift == null) {
                        Text("No open shift", fontWeight = FontWeight.SemiBold)
                        Text("You must open a shift with an opening float before taking cash payments.",
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { showOpen = true }) { Text("Open shift") }
                    } else {
                        val s = myShift!!
                        Text("Shift OPEN", fontWeight = FontWeight.Bold, color = Pine)
                        LabeledRow("Opened", ts(s.openedAt))
                        LabeledRow("Opening float", kes(s.openingFloat))
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { showClose = true }) { Text("Close shift & count cash") }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(if (isOwner) "All shifts" else "History is kept by the owner",
                fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))

            if (isOwner) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allShifts, key = { it.id }) { s ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                Row(Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Text(s.sellerName, fontWeight = FontWeight.SemiBold)
                                    if (s.status == "OPEN") Pill("OPEN", PineSoft, Pine)
                                    else {
                                        val v = s.variance ?: 0.0
                                        when {
                                            abs(v) < 0.01 -> Pill("BALANCED", PineSoft, Pine)
                                            v < 0 -> Pill("SHORT ${kes(abs(v))}", AmberSoft, Loss)
                                            else -> Pill("OVER ${kes(v)}", AmberSoft, Amber)
                                        }
                                    }
                                }
                                LabeledRow("Opened", ts(s.openedAt))
                                s.closedAt?.let { LabeledRow("Closed", ts(it)) }
                                LabeledRow("Opening float", kes(s.openingFloat))
                                s.expectedCash?.let { LabeledRow("Expected cash", kes(it)) }
                                s.declaredCash?.let { LabeledRow("Declared cash", kes(it)) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showOpen) {
        var floatText by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showOpen = false },
            title = { Text("Open shift") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Count the cash in the drawer before you start selling.", fontSize = 13.sp)
                    OutlinedTextField(value = floatText, onValueChange = { floatText = it },
                        label = { Text("Opening float (KES)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.openShift(floatText.toDoubleOrNull() ?: -1.0) { err ->
                        if (err == null) showOpen = false else error = err
                    }
                }) { Text("Open") }
            },
            dismissButton = { TextButton(onClick = { showOpen = false }) { Text("Cancel") } }
        )
    }

    if (showClose) {
        var cashText by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showClose = false },
            title = { Text("Close shift") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Count ALL cash in the drawer now (including the float). The variance is stamped permanently.",
                        fontSize = 13.sp)
                    OutlinedTextField(value = cashText, onValueChange = { cashText = it },
                        label = { Text("Cash counted (KES)") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.closeShift(cashText.toDoubleOrNull() ?: 0.0) { err, closed ->
                        if (err == null) { showClose = false; closedResult = closed } else error = err
                    }
                }) { Text("Close shift") }
            },
            dismissButton = { TextButton(onClick = { showClose = false }) { Text("Cancel") } }
        )
    }

    closedResult?.let { s ->
        val v = s.variance ?: 0.0
        AlertDialog(
            onDismissRequest = { closedResult = null },
            title = { Text("Shift closed") },
            text = {
                Column {
                    LabeledRow("Expected cash", kes(s.expectedCash ?: 0.0))
                    LabeledRow("Declared cash", kes(s.declaredCash ?: 0.0))
                    LabeledRow("Variance", kes(v),
                        valueColor = when { abs(v) < 0.01 -> Pine; v < 0 -> Loss; else -> Amber })
                }
            },
            confirmButton = { Button(onClick = { closedResult = null }) { Text("Done") } }
        )
    }
}
