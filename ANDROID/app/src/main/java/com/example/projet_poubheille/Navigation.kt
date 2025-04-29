package com.example.projet_poubheille

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.projet_poubheille.View.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Navigation(
    isDarkTheme: Boolean,
    onThemeUpdated: (Boolean) -> Unit,
    onScanClick: () -> Unit,
    index: Int
) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: "HomePage"

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = getPageTitle(currentRoute),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSecondary
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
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
                HomeView(navController, isDarkTheme, onScanClick)
            }
            composable("SettingsPage") {
                SettingsView(isDarkTheme, onThemeUpdated)
            }
            composable("StatisticsPage") {
                StatisticView(navController)
            }
            composable("ProductViewMock/{productName}") { backStackEntry ->
                val productName = backStackEntry.arguments?.getString("productName") ?: "Produit inconnu"
                ProductViewMock(productName, navController, index)
            }
            composable("ListProductView/{index}") { backStackEntry ->
                val index = backStackEntry.arguments?.getString("index")?.toIntOrNull() ?: 0
                ListProductView(navController, index)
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

    BottomNavigation(
        modifier = Modifier.height(72.dp),
        backgroundColor = Color.LightGray,
        contentColor = Color.Black
    ) {
        BottomNavigationItem(
            icon = { Icon(Icons.Default.Home,modifier = Modifier.size(36.dp),  contentDescription = "Accueil", tint = Color.Black) },
            selected = currentDestination == "HomePage",
            onClick = { navController.navigate("HomePage") }
        )
        BottomNavigationItem(
            icon = { Icon(Icons.Default.BarChart,modifier = Modifier.size(36.dp),  contentDescription = "Statistiques", tint= Color.Black) },
            selected = currentDestination == "StatisticsPage",
            onClick = { navController.navigate("StatisticsPage") }
        )
        BottomNavigationItem(
            icon = { Icon(Icons.Default.AccessTime, modifier = Modifier.size(36.dp), contentDescription = "Historique",tint = Color.Black) },
            selected = currentDestination == "HistoryView",
            onClick = { navController.navigate("HistoryView") }
        )
        BottomNavigationItem(
            icon = { Icon(Icons.Default.Settings,modifier = Modifier.size(36.dp),  contentDescription = "Paramètres",tint = Color.Black) },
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
        "ProductViewMock" -> "Produit"
        "HistoryView" -> "Historique"
        else -> "Application"
    }
}