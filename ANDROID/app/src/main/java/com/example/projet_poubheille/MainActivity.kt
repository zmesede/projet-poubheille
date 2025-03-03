package com.example.projet_poubheille

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.projet_poubheille.api.ProductResponse
import com.example.projet_poubheille.api.RetrofitInstance
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    // Use private property to track barcode state
    private var scannedBarcode by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
            if (result.contents != null) {
                val barcode = result.contents
                Log.d("BarcodeScanner", "Barcode detected: $barcode")
                // Show toast instead of popup
                Toast.makeText(this, "Code-barres scanné: $barcode", Toast.LENGTH_SHORT).show()
                scannedBarcode = barcode
            } else {
                Log.d("BarcodeScanner", "Scan cancelled or failed")
                Toast.makeText(this, "Scan annulé", Toast.LENGTH_SHORT).show()
            }
        }

        setContent {
            MaterialTheme {
                if (scannedBarcode != null) {
                    ProductScreen(scannedBarcode!!) {
                        // Reset button to go back to scan screen
                        scannedBarcode = null
                    }
                } else {
                    ScanBarcodeScreen {
                        val options = ScanOptions()
                            .setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES)
                            .setPrompt("Centrez le code-barres dans le cadre")
                            .setBeepEnabled(true)
                            .setOrientationLocked(false)
                            .setCameraId(0)
                        barcodeLauncher.launch(options)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductScreen(barcode: String, onBackClick: () -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    var productData by remember { mutableStateOf<ProductResponse?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(barcode) {
        coroutineScope.launch {
            try {
                Log.d("OpenFoodFacts", "Envoi de la requête vers l'API avec le barcode: $barcode")
                isLoading = true
                val response = RetrofitInstance.api.getProduct(barcode)
                isLoading = false

                Log.d("OpenFoodFacts", "Code de réponse : ${response.status}")

                if (response.status == 1) {
                    productData = response
                } else {
                    errorMessage = "Produit non trouvé (code: ${response.status})"
                }
            } catch (e: Exception) {
                isLoading = false
                errorMessage = "Erreur lors de la récupération des données: ${e.message}"
                Log.e("OpenFoodFacts", "Erreur : ", e)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détails du produit") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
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
            if (isLoading) {
                CircularProgressIndicator()
            } else if (errorMessage != null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = errorMessage!!, style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Code-barres: $barcode", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onBackClick) {
                        Text("Retour")
                    }
                }
            } else if (productData != null) {
                LazyColumn(modifier = Modifier.padding(16.dp)) {
                    item {
                        // Affichage du nom du produit
                        Text(
                            text = productData!!.product.product_name ?: "Nom du produit inconnu",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Affichage du code-barres
                        Text(
                            text = "Code-barres: $barcode",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Affichage du packaging
                        Text(
                            text = "Packaging: ${productData!!.product.packaging ?: "Non spécifié"}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Affichage des ingrédients en français
                        Text(
                            text = "Ingrédients (en français): ${productData!!.product.ingredients_text_fr ?: "Non disponibles"}",
                            style = MaterialTheme.typography.bodyMedium
                        )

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
                                    .height(200.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Bouton de retour
                        Button(
                            onClick = onBackClick,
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

@Composable
fun ScanBarcodeScreen(onScanClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Scanner un code-barres pour obtenir les informations du produit",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            Button(
                onClick = onScanClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(text = "Scanner un code-barres")
                }
            }
        }
    }
}