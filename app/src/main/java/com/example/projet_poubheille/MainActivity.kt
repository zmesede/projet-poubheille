package com.example.projet_poubheille

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.compose.rememberImagePainter
import com.example.projet_poubheille.api.ProductResponse
import com.example.projet_poubheille.api.RetrofitInstance
import kotlinx.coroutines.launch
import retrofit2.HttpException


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProductScreen("3017620422003")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductScreen(barcode: String) {
    val coroutineScope = rememberCoroutineScope()
    var productData by remember { mutableStateOf<ProductResponse?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(barcode) {
        coroutineScope.launch {
            try {
                Log.d("OpenFoodFacts", "Envoi de la requête vers l'API avec le barcode: $barcode")
                val response = RetrofitInstance.api.getProduct(barcode)
                Log.d("OpenFoodFacts", "Code de réponse : ${response.status}")
                Log.d("OpenFoodFacts", "Corps de la réponse : ${response.product}")

                if (response.status == 1) {
                    productData = response
                } else {
                    errorMessage = "Produit non trouvé"
                }
            } catch (e: Exception) {
                errorMessage = "Erreur lors de la récupération des données"
                Log.e("OpenFoodFacts", "Erreur : ", e)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Détails du produit") })
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            if (errorMessage != null) {
                Text(text = errorMessage!!, modifier = Modifier.padding(16.dp))
            } else if (productData != null) {
                LazyColumn(modifier = Modifier.padding(16.dp)) {
                    item {
                        // Affichage du nom du produit
                        Text(text = productData!!.product.product_name ?: "Nom du produit inconnu", style = MaterialTheme.typography.titleLarge)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Affichage du packaging
                        Text(text = "Packaging: ${productData!!.product.packaging ?: "Non spécifié"}", style = MaterialTheme.typography.bodyMedium)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Affichage des ingrédients en français
                        Text(text = "Ingrédients (en français): ${productData!!.product.ingredients_text_fr ?: "Non disponibles"}", style = MaterialTheme.typography.bodyMedium)

                        Spacer(modifier = Modifier.height(16.dp))

                        // Affichage de l'image du produit
                        val imageUrl = productData!!.product.image_url
                        if (imageUrl != null) {
                            val painter = rememberAsyncImagePainter(imageUrl)
                            Image(
                                painter = painter,
                                contentDescription = "Image du produit",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp) // Optionnel : ajuster la hauteur
                            )
                        }
                    }
                }
            } else {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }
        }
    }
}