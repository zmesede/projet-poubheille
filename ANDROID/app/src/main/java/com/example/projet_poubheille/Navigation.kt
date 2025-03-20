package com.example.projet_poubheille

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.projet_poubheille.View.CameraView
//import com.example.projet_poubheille.View.FavouriteView
import com.example.projet_poubheille.View.HomeView
import com.example.projet_poubheille.View.SettingsView

//import com.example.projet_poubheille.View.SettingsView

@Composable
fun Navigation(
    isDarkTheme: Boolean,
    onThemeUpdated: (Boolean) -> Unit,
    onScanClick: () -> Unit
) {
    val navController = rememberNavController()

    Scaffold(
        /*bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color(ContextCompat.getColor(LocalContext.current, R.color.purple_700)))
            ) {
                BottomNavigation(
                    modifier = Modifier.height(80.dp),
                    backgroundColor = Color(ContextCompat.getColor(LocalContext.current, R.color.purple_700))
                ) {
                    BottomNavigationItem(
                        icon = { Icon(Icons.Default.Search,"Search", tint = Color.White)},
                        label = { Text("New", color = Color.White)},
                        selected = false,
                        onClick = { navController.navigate("NewPage")}
                    )
                    BottomNavigationItem(
                        icon = { Icon(Icons.Default.Home, "HomeMenu", tint = Color.White) },
                        label = { Text("Home", color = Color.White) },
                        selected = false,
                        onClick = { navController.navigate("HomePage") }
                    )
                    BottomNavigationItem(
                        icon = { Icon(Icons.Default.Favorite, "Favourite", tint = Color.White) },
                        label = { Text("Favourite", color = Color.White) },
                        selected = false,
                        onClick = { navController.navigate("FavouritePage") }
                    )
                    BottomNavigationItem(
                        icon = { Icon(Icons.Default.Settings, "Settings", tint = Color.White) },
                        label = { Text("Settings", color = Color.White) },
                        selected = false,
                        onClick = { navController.navigate("SettingsPage") }
                    )
                }
            }
        }*/
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "HomePage",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("HomePage") {
                HomeView(navController = navController, isDarkTheme = isDarkTheme, onScanClick = onScanClick)
            }
            /*composable("FavouritePage") {
                FavouriteView(navController = navController, isDarkTheme = isDarkTheme)
            }*/
            composable("SettingsPage") {
                SettingsView( navController = navController ,isDarkTheme = isDarkTheme, onThemeUpdated = onThemeUpdated)
            }
            /*composable("NewPage") {
                CameraView()
            }*/
        }
    }
}