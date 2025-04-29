package com.example.projet_poubheille.View

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun ListProductView(navController: NavController, index: Int) {
    val products = when (index) {
        0 -> listOf(
            Product("Produit 1", "Description du produit 1", "Carton"),
            Product("Produit 2", "Description du produit 2", "Papier"),
            Product("Produit 3", "Description du produit 3", "Carton", ),
            Product("Produit 4", "Description du produit 4", "Papier", ),
            Product("Produit 5", "Description du produit 5", "Carton", ),
            Product("Produit 6", "Description du produit 6", "Papier", ),
            Product("Produit 7", "Description du produit 7", "Carton", ),
            Product("Produit 8", "Description du produit 8", "Papier", ),
            Product("Produit 9", "Description du produit 9", "Carton", ),
            Product("Produit 10", "Description du produit 10", "Papier", ),
            Product("Produit 11", "Description du produit 11", "Carton", ),
            Product("Produit 12", "Description du produit 12", "Papier", ),
            Product("Produit 13", "Description du produit 13", "Carton", ),
            Product("Produit 14", "Description du produit 14", "Papier", ),
            Product("Produit 15", "Description du produit 15", "Carton", )
        )
        1 -> listOf(
            Product("Produit 1", "Description du produit 1", "Verre", ),
            Product("Produit 2", "Description du produit 2", "Verre", ),
            Product("Produit 3", "Description du produit 3", "Verre", ),
            Product("Produit 4", "Description du produit 4", "Verre", ),
            Product("Produit 5", "Description du produit 5", "Verre", ),
            Product("Produit 6", "Description du produit 6", "Verre", ),
            Product("Produit 7", "Description du produit 7", "Verre", ),
            Product("Produit 8", "Description du produit 8", "Verre", ),
            Product("Produit 9", "Description du produit 9", "Verre", ),
            Product("Produit 10", "Description du produit 10", "Verre", ),
            Product("Produit 11", "Description du produit 11", "Verre", ),
            Product("Produit 12", "Description du produit 12", "Verre", ),
            Product("Produit 13", "Description du produit 13", "Verre", ),
            Product("Produit 14", "Description du produit 14", "Verre", ),
            Product("Produit 15", "Description du produit 15", "Verre", )
        )
        2 -> listOf(
            Product("Produit 1", "Description du produit 1", "Plastic", ),
            Product("Produit 2", "Description du produit 2", "Metal", ),
            Product("Produit 3", "Description du produit 3", "Plastic", ),
            Product("Produit 4", "Description du produit 4", "Metal", ),
            Product("Produit 5", "Description du produit 5", "Plastic", ),
            Product("Produit 6", "Description du produit 6", "Metal", ),
            Product("Produit 7", "Description du produit 7", "Plastic", ),
            Product("Produit 8", "Description du produit 8", "Metal", ),
            Product("Produit 9", "Description du produit 9", "Plastic", ),
            Product("Produit 10", "Description du produit 10", "Metal", ),
            Product("Produit 11", "Description du produit 11", "Plastic", ),
            Product("Produit 12", "Description du produit 12", "Metal", ),
            Product("Produit 13", "Description du produit 13", "Plastic", ),
            Product("Produit 14", "Description du produit 14", "Metal", ),
            Product("Produit 15", "Description du produit 15", "Plastic", )
        )
        else -> emptyList()
    }

    LazyColumn {
        items(products) { product ->
            ProductCard(product){navController.navigate("ProductViewMock/${product.name}")}
        }
    }
}

@Composable
fun ProductCard(product: Product, onClick:()-> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp).clickable{onClick()},
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = product.name, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = product.description, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = product.type,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Blue
            )
        }
    }
}

data class Product(val name: String, val description: String, val type: String)