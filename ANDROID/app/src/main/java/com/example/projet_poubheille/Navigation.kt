package com.example.projet_poubheille

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.projet_poubheille.View.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Navigation(
    navController: NavHostController,
    isDarkTheme: Boolean,
    onThemeUpdated: (Boolean) -> Unit,
    onScanClick: () -> Unit,
    scannedProducts: List<Product>,
    onProductScanned: (Product) -> Unit,
    trashNames: List<String>,
    trashTypes: List<String>,
    onTrashUpdated: (Int, String, String) -> Unit
) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: "HomePage"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = getPageTitle(currentRoute), color = Color.Black) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.secondary)
            )
        },
        bottomBar = { BottomNavigationBar(navController) }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "HomePage",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("HomePage") {
                HomeView(
                    navController = navController,
                    isDarkTheme = isDarkTheme,
                    onScanClick = onScanClick,
                    scannedProducts = scannedProducts,
                    trashNames = trashNames,
                    trashTypes = trashTypes,
                    onTrashUpdated = onTrashUpdated
                )
            }
            composable("ProductView/{barcode}") { backStackEntry ->
                val barcode = backStackEntry.arguments?.getString("barcode") ?: ""
                ProductView(
                    barcode = barcode,
                    navController = navController,
                    onBarcodeReset = {
                        navController.popBackStack("HomePage", inclusive = false)
                    },
                    onProductScanned = onProductScanned,
                    onScanClick = onScanClick
                )
            }
            composable("StatisticsPage") {
                StatisticView(navController = navController)
            }
            composable("SettingsPage") {
                SettingsView(
                    isDarkTheme = isDarkTheme,
                    onThemeUpdated = onThemeUpdated
                )
            }
            composable("ListProductView/{trashIndex}") { backStackEntry ->
                val trashIndex = backStackEntry.arguments?.getString("trashIndex")?.toIntOrNull() ?: 0
                ListProductView(
                    navController = navController,
                    scannedProducts = scannedProducts,
                    trashIndex = trashIndex,
                    trashTypes = trashTypes
                )
            }
            composable("HistoryView") {
                HistoryView(navController)
            }
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    val currentDestination = navController.currentBackStackEntryAsState().value?.destination?.route

    NavigationBar {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Accueil") },
            label = { Text("Accueil") },
            selected = currentDestination == "HomePage",
            onClick = { navController.navigate("HomePage") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.BarChart, contentDescription = "Statistiques") },
            label = { Text("Statistiques") },
            selected = currentDestination == "StatisticsPage",
            onClick = { navController.navigate("StatisticsPage") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.AccessTime, contentDescription = "Historique") },
            label = { Text("Historique") },
            selected = currentDestination == "HistoryView",
            onClick = { navController.navigate("HistoryView") }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Settings, contentDescription = "Paramètres") },
            label = { Text("Paramètres") },
            selected = currentDestination == "SettingsPage",
            onClick = { navController.navigate("SettingsPage") }
        )
    }
}

fun getPageTitle(route: String): String {
    return when (route) {
        "HomePage" -> "Accueil"
        "StatisticsPage" -> "Statistiques"
        "SettingsPage" -> "Paramètres"
        "ListProductView" -> "Liste des produits"
        "ProductView/{barcode}" -> "Produit"
        "HistoryView" -> "Historique"
        else -> "Application"
    }
}
