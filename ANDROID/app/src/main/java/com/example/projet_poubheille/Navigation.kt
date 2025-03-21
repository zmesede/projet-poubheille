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