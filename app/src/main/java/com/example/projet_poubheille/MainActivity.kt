package com.example.projet_poubheille

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projet_poubheille.api.RetrofitInstance
import com.example.projet_poubheille.ui.theme.ProjetpoubheilleTheme
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults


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
    var productData by remember { mutableStateOf<Map<String, Any>?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(barcode) {
        coroutineScope.launch {
            try {
                val response = RetrofitInstance.api.getProduct(barcode)
                if (response.status == 1) {
                    productData = response.product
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
                    items(productData!!.entries.toList()) { entry: Map.Entry<String, Any> ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text(text = entry.key, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = entry.value.toString(),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }


            } else {
                CircularProgressIndicator(modifier = Modifier.padding(16.dp))
            }
        }
    }
}