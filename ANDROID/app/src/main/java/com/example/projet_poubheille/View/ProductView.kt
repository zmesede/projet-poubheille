package com.example.projet_poubheille.View

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.projet_poubheille.api.LocalProductResponse
import com.example.projet_poubheille.api.RetrofitInstance
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductView(
    barcode: String,
    navController: NavController,
    onScanClick: () -> Unit,
    onBarcodeReset: () -> Unit,
    onProductScanned: (Product) -> Unit // Ajouter ce paramètre
) {
    val coroutineScope = rememberCoroutineScope()
    var localProductData by remember { mutableStateOf<LocalProductResponse?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var productAdded by remember { mutableStateOf(false) } // Suivre si le produit a été ajouté

    // Appel API dans LaunchedEffect
    LaunchedEffect(barcode) {
        coroutineScope.launch {
            try {
                Log.d("API", "Envoi de la requête avec barcode: $barcode")
                isLoading = true
                val response = RetrofitInstance.api.getLocalProduct(barcode)
                localProductData = response
                isLoading = false
                Log.d("API", "Produit reçu: ${response.name}, image: ${response.imageUrl}")

                val trashType = determineTrashType(response.packaging)

                // Ajouter automatiquement le produit aux poubelles
                onProductScanned(
                    Product(
                        barcode = barcode,
                        name = response.name,
                        description = response.description ?: "Produit scanné",
                        type = trashType,
                        imageUrl = response.imageUrl
                    )
                )
                productAdded = true
            } catch (e: Exception) {
                isLoading = false
                errorMessage = "Erreur: ${e.message}"
                Log.e("API", "Erreur : ", e)
            }
        }
    }

    // L'UI
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détails du produit") },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.popBackStack("HomePage", inclusive = false)
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> CircularProgressIndicator()

                errorMessage != null -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = errorMessage!!, style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = {
                        navController.popBackStack("HomePage", inclusive = false)
                    }) {
                        Text("Retour")
                    }
                }

                localProductData != null -> {
                    LazyColumn(modifier = Modifier.padding(16.dp)) {
                        item {
                            Text(
                                text = localProductData!!.name,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Code-barres: $barcode",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            if (productAdded) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Produit ajouté aux trois poubelles",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Green
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        val imageUrl = localProductData?.imageUrl
                        if (!imageUrl.isNullOrEmpty()) {
                            item {
                                AsyncImage(
                                    model = imageUrl,
                                    contentDescription = "Image du produit",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(400.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        onScanClick()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Scanner un autre produit")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
private fun determineTrashType(packaging: String?): String {
    return when {
        packaging == null -> "Inconnu"
        packaging.contains("plastique", ignoreCase = true) -> "Recyclable - Plastique"
        packaging.contains("carton", ignoreCase = true) -> "Recyclable - Carton/Papier"
        packaging.contains("conserve", ignoreCase = true) -> "Recyclable - Métal"
        packaging.contains("verre", ignoreCase = true) -> "Recyclable - Verre"
        packaging.contains("brique", ignoreCase = true) -> "Recyclable - Carton/Papier"
        packaging.contains("papier", ignoreCase = true) -> "Recyclable - Carton/Papier"
        packaging.contains("métal", ignoreCase = true) || packaging.contains("metal", ignoreCase = true) -> "Recyclable - Métal"
        packaging.contains("aluminium", ignoreCase = true) -> "Recyclable - Métal"
        packaging.contains("bouteille", ignoreCase = true) && packaging.contains("plastique", ignoreCase = true) -> "Recyclable - Plastique"
        packaging.contains("bouteille", ignoreCase = true) && packaging.contains("verre", ignoreCase = true) -> "Recyclable - Verre"
        packaging.contains("sachet", ignoreCase = true) -> "Déchet Ménager"
        packaging.contains("barquette", ignoreCase = true) -> "Recyclable - Plastique"
        packaging.contains("pot", ignoreCase = true) && packaging.contains("verre", ignoreCase = true) -> "Recyclable - Verre"
        packaging.contains("pot", ignoreCase = true) && packaging.contains("plastique", ignoreCase = true) -> "Recyclable - Plastique"
        packaging.contains("boîte", ignoreCase = true) || packaging.contains("boite", ignoreCase = true) -> "Recyclable - Carton/Papier"
        else -> "À Vérifier"
    }
}