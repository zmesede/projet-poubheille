package com.example.projet_poubheille

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.projet_poubheille.View.HistoryView
import com.example.projet_poubheille.View.HomeView
import com.example.projet_poubheille.View.ListProductView
import com.example.projet_poubheille.View.ProductViewMock
import com.example.projet_poubheille.View.SettingsView
import com.example.projet_poubheille.View.StatisticView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Navigation(
    isDarkTheme: Boolean,
    onThemeUpdated: (Boolean) -> Unit,
    onScanClick: () -> Unit,
    index: Int
) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: "Accueil"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = getPageTitle(currentRoute),color = Color.Black) },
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
                HomeView(navController, isDarkTheme, onScanClick)
            }
            composable("SettingsPage") {
                SettingsView(isDarkTheme, onThemeUpdated)
            }
            composable("StatisticsPage") {
                StatisticView(navController)
            }
            composable("ListProductView"){ ListProductView(navController,index)
            }
            composable("ProductViewMock/{productName}") { backStackEntry ->
                val productName = backStackEntry.arguments?.getString("productName") ?: "Produit inconnu"
                ProductViewMock(productName, navController)
            }
            composable("ListProductView/{index}") { backStackEntry ->
                val index = backStackEntry.arguments?.getString("index")?.toIntOrNull() ?: 0
                ListProductView(navController, index)
            }
            composable("HistoryView"){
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
            icon = { Icon(Icons.Default.AccessTime,"Historique")},
            label = { Text("Historique")},
            selected = currentDestination == "HistoryView",
            onClick = { navController.navigate("HistoryView")}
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
        "ProductViewMock" -> "Produit"
        "HistoryView" -> "Historique"
        else -> "Application"
    }
}

