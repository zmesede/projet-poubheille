package com.example.projet_poubheille.features.products.list

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import java.time.LocalDate

data class Product(
    val barcode: String,
    val name: String,
    val description: String,
    val type: String,
    val imageUrl: String? = null,
    val date: LocalDate?=null
)

@Composable
fun ListProductView(
    navController: NavController,
    scannedProducts: List<Product>,
    trashIndex: Int,
    trashTypes: List<String>
) {
    // Filtrer les produits appartenant à cette poubelle
    val filteredProducts = scannedProducts.filter { product ->
        product.type == trashTypes[trashIndex]
    }

    if (filteredProducts.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Cette poubelle est vide",
                style = MaterialTheme.typography.titleMedium
            )
        }
    } else {
        LazyColumn {
            items(filteredProducts) { product ->
                ProductCard(product = product) {
                    navController.navigate("ProductView/${product.barcode}")
                }
            }
        }
    }
}

@Composable
fun ProductCard(product: Product, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = { onClick() }
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.weight(1f)) {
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

            if (!product.imageUrl.isNullOrEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = "Image du produit",
                    modifier = Modifier
                        .width(100.dp)
                        .height(100.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}
