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
fun ListProductView(navController: NavController) {
    val products = listOf(
        Product("Produit 1", "Description du produit 1", "10.99€"),
        Product("Produit 2", "Description du produit 2", "15.49€"),
        Product("Produit 3", "Description du produit 3", "8.99€"),
        Product("Produit 4", "Description du produit 4", "12.79€"),
        Product("Produit 5", "Description du produit 5", "19.99€"),
        Product("Produit 6", "Description du produit 6", "5.99€"),
        Product("Produit 7", "Description du produit 7", "14.99€"),
        Product("Produit 8", "Description du produit 8", "9.99€"),
        Product("Produit 9", "Description du produit 9", "17.49€"),
        Product("Produit 10", "Description du produit 10", "6.99€"),
        Product("Produit 11", "Description du produit 11", "11.49€"),
        Product("Produit 12", "Description du produit 12", "13.99€"),
        Product("Produit 13", "Description du produit 13", "16.79€"),
        Product("Produit 14", "Description du produit 14", "7.49€"),
        Product("Produit 15", "Description du produit 15", "18.99€")
    )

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
                text = product.price,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.Green
            )
        }
    }
}

data class Product(val name: String, val description: String, val price: String)