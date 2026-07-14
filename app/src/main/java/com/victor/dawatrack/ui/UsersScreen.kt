package com.victor.dawatrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.victor.dawatrack.DawaViewModel
import com.victor.dawatrack.ui.theme.Pine
import com.victor.dawatrack.ui.theme.PineSoft
import androidx.compose.foundation.layout.Box

@Composable
fun UsersScreen(vm: DawaViewModel, onBack: () -> Unit) {
    val users by vm.users.collectAsState()
    val me by vm.currentUser.collectAsState()
    var showAdd by remember { mutableStateOf(false) }

    DawaScaffold(title = "Users", onBack = onBack) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(users, key = { it.id }) { u ->
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(u.username, fontWeight = FontWeight.SemiBold)
                                Pill(u.role, PineSoft, Pine)
                            }
                            if (u.role == "SELLER") {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (u.active) "Active" else "Disabled", fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Switch(checked = u.active,
                                        onCheckedChange = { vm.toggleUserActive(u) },
                                        modifier = Modifier.padding(start = 8.dp))
                                }
                            } else if (u.id == me?.id) {
                                Text("You", fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = { showAdd = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
                containerColor = MaterialTheme.colorScheme.primary
            ) { Icon(Icons.Filled.PersonAdd, contentDescription = "Add seller",
                tint = MaterialTheme.colorScheme.onPrimary) }
        }
    }

    if (showAdd) {
        var username by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add seller") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sellers can only use the POS — they never see costs or profit.",
                        fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(value = username, onValueChange = { username = it },
                        label = { Text("Username") }, singleLine = true)
                    OutlinedTextField(value = password, onValueChange = { password = it },
                        label = { Text("Password (4+ chars)") }, singleLine = true,
                        visualTransformation = PasswordVisualTransformation())
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
                }
            },
            confirmButton = {
                Button(onClick = {
                    vm.addSeller(username, password) { err ->
                        if (err == null) showAdd = false else error = err
                    }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
