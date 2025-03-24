package com.example.projet_poubheille

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.projet_poubheille.View.HomeView
import com.example.projet_poubheille.View.SettingsView

@Composable
fun Navigation(
    isDarkTheme: Boolean,
    onThemeUpdated: (Boolean) -> Unit,
    onScanClick: () -> Unit
) {
    val navController = rememberNavController()

    Scaffold() { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "HomePage",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("HomePage") {
                HomeView(navController = navController, isDarkTheme = isDarkTheme, onScanClick = onScanClick)
            }
            composable("SettingsPage") {
                SettingsView( navController = navController ,isDarkTheme = isDarkTheme, onThemeUpdated = onThemeUpdated)
            }
        }
    }
}