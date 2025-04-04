package com.example.projet_poubheille.View

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductViewMock(productName: String, navController: NavController) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = productName) },
                navigationIcon = {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Retour",
                        modifier = Modifier.clickable { navController.navigate("ListProductView") }
                    )
                }
            )
        }
    ) { paddingValues ->
        Icon(Icons.Default.ArrowBack,"Retour", Modifier.clickable { navController.navigate("ListProductView") }
        )
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
            Text(text = "Détails du produit : $productName", style = MaterialTheme.typography.headlineMedium)
        }
    }
}