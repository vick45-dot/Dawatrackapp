package com.victor.dawatrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.victor.dawatrack.DawaViewModel
import com.victor.dawatrack.ui.theme.Amber
import com.victor.dawatrack.ui.theme.AmberSoft

private data class MenuItem(val label: String, val route: String, val icon: ImageVector, val ownerOnly: Boolean = false)

private val menu = listOf(
    MenuItem("Sell (POS)", "pos", Icons.Filled.PointOfSale),
    MenuItem("Receipts", "receipts", Icons.AutoMirrored.Filled.ReceiptLong),
    MenuItem("My Shift", "shifts", Icons.Filled.Schedule),
    MenuItem("Products", "products", Icons.Filled.Inventory2, ownerOnly = true),
    MenuItem("Stock In", "stockin", Icons.Filled.AddShoppingCart, ownerOnly = true),
    MenuItem("Analytics", "analytics", Icons.Filled.BarChart, ownerOnly = true),
    MenuItem("Users", "users", Icons.Filled.Group, ownerOnly = true),
    MenuItem("Settings", "settings", Icons.Filled.Settings, ownerOnly = true)
)

@Composable
fun HomeScreen(vm: DawaViewModel, nav: NavController) {
    val user by vm.currentUser.collectAsState()
    val products by vm.products.collectAsState()
    val lowCount by vm.lowStockCount.collectAsState()
    val settings by vm.settings.collectAsState()
    val isOwner = user?.role == "OWNER"

    DawaScaffold(
        title = settings["pharmacyName"] ?: "DawaTrack",
        actions = {
            IconButton(onClick = { vm.logout() }) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Log out")
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Jambo, ${user?.username ?: ""}",
                fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(if (isOwner) "Owner — full access" else "Seller — POS access",
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            Spacer(Modifier.height(14.dp))

            if (isOwner) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Products", products.size.toString(), Modifier.weight(1f))
                    StatCard("Low stock", lowCount.toString(), Modifier.weight(1f),
                        valueColor = if (lowCount > 0) Amber else null)
                }
                if (lowCount > 0) {
                    Spacer(Modifier.height(10.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = AmberSoft)) {
                        Text("$lowCount product(s) at or below reorder level — check Products.",
                            Modifier.padding(12.dp), color = Amber, fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(menu.filter { isOwner || !it.ownerOnly }) { item ->
                    Card(
                        onClick = { nav.navigate(item.route) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(item.icon, contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary)
                            Text(item.label, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
