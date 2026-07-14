package com.victor.dawatrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Box
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.victor.dawatrack.ui.AnalyticsScreen
import com.victor.dawatrack.ui.HomeScreen
import com.victor.dawatrack.ui.LoginScreen
import com.victor.dawatrack.ui.PosScreen
import com.victor.dawatrack.ui.ProductsScreen
import com.victor.dawatrack.ui.ReceiptDetailScreen
import com.victor.dawatrack.ui.ReceiptsScreen
import com.victor.dawatrack.ui.SettingsScreen
import com.victor.dawatrack.ui.SetupScreen
import com.victor.dawatrack.ui.ShiftsScreen
import com.victor.dawatrack.ui.StockInScreen
import com.victor.dawatrack.ui.UsersScreen
import com.victor.dawatrack.ui.theme.DawaTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DawaTrackTheme {
                Surface(Modifier.fillMaxSize()) { DawaApp() }
            }
        }
    }
}

@Composable
fun DawaApp(vm: DawaViewModel = viewModel()) {
    val nav = rememberNavController()
    val needsSetup by vm.needsSetup.collectAsState()
    val user by vm.currentUser.collectAsState()

    when {
        needsSetup == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        needsSetup == true -> SetupScreen(vm)
        user == null -> LoginScreen(vm)
        else -> NavHost(navController = nav, startDestination = "home") {
            composable("home") { HomeScreen(vm, nav) }
            composable("products") { ProductsScreen(vm) { nav.popBackStack() } }
            composable("stockin") { StockInScreen(vm) { nav.popBackStack() } }
            composable("pos") { PosScreen(vm, nav) { nav.popBackStack() } }
            composable("receipts") { ReceiptsScreen(vm, nav) { nav.popBackStack() } }
            composable("receipt/{id}") { entry ->
                val id = entry.arguments?.getString("id")?.toLongOrNull() ?: 0L
                ReceiptDetailScreen(vm, id) { nav.popBackStack() }
            }
            composable("shifts") { ShiftsScreen(vm) { nav.popBackStack() } }
            composable("analytics") { AnalyticsScreen(vm) { nav.popBackStack() } }
            composable("users") { UsersScreen(vm) { nav.popBackStack() } }
            composable("settings") { SettingsScreen(vm) { nav.popBackStack() } }
        }
    }
}
