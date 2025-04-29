package com.example.projet_poubheille.View

import PoubelleViewModel
import androidx.compose.foundation.clickable
import androidx.navigation.NavController
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

data class HistoryItem(
    val date: String,
    val productName: String,
    val trashType: Int
)

@Composable
fun HistoryView(navController: NavController,viewModel: PoubelleViewModel = viewModel()) {
    val trashNames by viewModel.trashNames.collectAsState()
    val mockHistory = listOf(
        HistoryItem("28/04/2025", "Bouteille en plastique", 3),
        HistoryItem("27/04/2025", "Restes alimentaires", 2),
        HistoryItem("27/04/2025", "Canette", 3),
        HistoryItem("26/04/2025", "Papier", 3),
        HistoryItem("25/04/2025", "Peau de banane", 2),
        HistoryItem("24/04/2025", "Pile usagée", 1)
    )

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        LazyColumn {
            items(mockHistory) { item ->
                Card(
                    elevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clickable(onClick = {navController.navigate("ProductViewMock/")})
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Produit : ${item.productName}", style = MaterialTheme.typography.subtitle1)
                        Text(text = "Poubelle : ${trashNames[item.trashType-1]}", style = MaterialTheme.typography.body2)
                        Text(text = "Date : ${item.date}", style = MaterialTheme.typography.body2)
                    }
                }
            }
        }
    }
}
