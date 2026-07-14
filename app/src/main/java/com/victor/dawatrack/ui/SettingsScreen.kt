package com.victor.dawatrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.victor.dawatrack.DawaViewModel

@Composable
fun SettingsScreen(vm: DawaViewModel, onBack: () -> Unit) {
    val settings by vm.settings.collectAsState()

    var pharmacyName by remember { mutableStateOf("") }
    var mpesaShortcode by remember { mutableStateOf("") }
    var bankName by remember { mutableStateOf("") }
    var bankAccount by remember { mutableStateOf("") }
    var bankAccountName by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(settings) {
        if (!loaded && settings.isNotEmpty()) {
            pharmacyName = settings["pharmacyName"] ?: ""
            mpesaShortcode = settings["mpesaShortcode"] ?: ""
            bankName = settings["bankName"] ?: ""
            bankAccount = settings["bankAccount"] ?: ""
            bankAccountName = settings["bankAccountName"] ?: ""
            loaded = true
        }
    }

    DawaScaffold(title = "Settings", onBack = onBack) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Business", fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(value = pharmacyName, onValueChange = { pharmacyName = it },
                        label = { Text("Pharmacy name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("M-Pesa", fontWeight = FontWeight.SemiBold)
                    Text("Shown to the seller at checkout. STK push runs in simulation mode offline — real Daraja integration needs an internet-facing server for the callback.",
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(value = mpesaShortcode, onValueChange = { mpesaShortcode = it },
                        label = { Text("Till / Paybill number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Bank payments", fontWeight = FontWeight.SemiBold)
                    Text("Displayed to customers; a transaction reference is required before a bank sale is recorded.",
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(value = bankName, onValueChange = { bankName = it },
                        label = { Text("Bank name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bankAccount, onValueChange = { bankAccount = it },
                        label = { Text("Account number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bankAccountName, onValueChange = { bankAccountName = it },
                        label = { Text("Account name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
            if (saved) Text("Settings saved ✔", color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold)
            Button(onClick = {
                vm.saveSetting("pharmacyName", pharmacyName)
                vm.saveSetting("mpesaShortcode", mpesaShortcode)
                vm.saveSetting("bankName", bankName)
                vm.saveSetting("bankAccount", bankAccount)
                vm.saveSetting("bankAccountName", bankAccountName)
                saved = true
            }, modifier = Modifier.fillMaxWidth()) { Text("Save settings") }
            Spacer(Modifier.height(8.dp))
        }
    }
}
