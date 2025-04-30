package com.example.projet_poubheille

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.compose.rememberNavController
import com.example.projet_poubheille.features.products.list.Product
import com.example.projet_poubheille.core.utils.ui.theme.ProjetpoubheilleTheme
import com.example.projet_poubheille.navigation.Navigation
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class MainActivity : ComponentActivity() {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkTheme = rememberSaveable { mutableStateOf(loadThemePreference()) }
            val navController = rememberNavController()
            val scannedBarcode = rememberSaveable { mutableStateOf<String?>(null) }

            val trashNames = rememberSaveable(
                saver = listSaver(
                    save = { it.toList() },
                    restore = { mutableStateListOf(*it.toTypedArray()) }
                )
            ) { mutableStateListOf("Poubelle 1", "Poubelle 2", "Poubelle 3") }

            val trashTypes = rememberSaveable(
                saver = listSaver(
                    save = { it.toList() },
                    restore = { mutableStateListOf(*it.toTypedArray()) }
                )
            ) { mutableStateListOf(
                "Recyclable - Métal",
                "Recyclable - Verre",
                "Déchet Ménager"
            ) }

            val scannedProducts = rememberSaveable(
                saver = listSaver(
                    save = { list ->
                        saveScannedProducts(list)
                        list.map { "${it.barcode}|${it.name}|${it.description}|${it.type}|${it.imageUrl ?: ""}" }
                    },
                    restore = { items ->
                        val loadedProducts = loadScannedProducts()
                        mutableStateListOf<Product>().apply {
                            addAll(loadedProducts)
                            // Ajouter aussi les produits du state si nécessaire
                            addAll(items.map { item ->
                                val parts = item.split("|")
                                Product(
                                    barcode = parts[0],
                                    name = parts[1],
                                    description = parts[2],
                                    type = parts[3],
                                    imageUrl = if (parts.size > 4 && parts[4].isNotEmpty()) parts[4] else null
                                )
                            })
                        }
                    }
                )
            ) { mutableStateListOf<Product>().apply { addAll(loadScannedProducts()) } }

            val barcodeLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
                if (result.contents != null) {
                    val barcode = result.contents
                    Log.d("BarcodeScanner", "Barcode detected: $barcode")
                    Toast.makeText(this, "Code-barres scanné: $barcode", Toast.LENGTH_SHORT).show()
                    scannedBarcode.value = barcode
                    navController.navigate("ProductView/$barcode")
                } else {
                    Log.d("BarcodeScanner", "Scan annulé")
                    Toast.makeText(this, "Scan annulé", Toast.LENGTH_SHORT).show()
                }
            }

            ProjetpoubheilleTheme(darkTheme = isDarkTheme.value) {
                Navigation(
                    navController = navController,
                    isDarkTheme = isDarkTheme.value,
                    onThemeUpdated = { newTheme ->
                        isDarkTheme.value = newTheme
                        saveThemePreference(newTheme)
                    },
                    onScanClick = {
                        val options = ScanOptions()
                            .setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES)
                            .setPrompt("Centrez le code-barres dans le cadre")
                            .setBeepEnabled(true)
                            .setOrientationLocked(false)
                            .setCameraId(0)
                        barcodeLauncher.launch(options)
                    },
                    scannedProducts = scannedProducts,
                    onProductScanned = { product ->
                        scannedProducts.add(product)
                        saveScannedProducts(scannedProducts)
                    },
                    trashNames = trashNames,
                    trashTypes = trashTypes,
                    onTrashUpdated = { index, name, type ->
                        trashNames[index] = name
                        trashTypes[index] = type
                    },
                    saveScannedProducts = { products ->
                        saveScannedProducts(products)  // Passer la fonction de sauvegarde
                    }
                )
            }
        }
    }

    private fun saveThemePreference(isDarkMode: Boolean) {
        val prefs = getSharedPreferences("PoubellePrefs", MODE_PRIVATE)
        prefs.edit().putBoolean("darkmode", isDarkMode).apply()
    }

    private fun loadThemePreference(): Boolean {
        val prefs = getSharedPreferences("PoubellePrefs", MODE_PRIVATE)
        return prefs.getBoolean("darkmode", false)
    }

    private fun saveScannedProducts(products: List<Product>) {
        val prefs = getSharedPreferences("PoubellePrefs", MODE_PRIVATE)
        val productJson = products.joinToString("|") { product ->
            "${product.barcode}||${product.name}||${product.description}||${product.type}||${product.imageUrl ?: ""}"
        }
        prefs.edit().putString("scannedProducts", productJson).apply()
    }

    private fun loadScannedProducts(): List<Product> {
        val prefs = getSharedPreferences("PoubellePrefs", MODE_PRIVATE)
        val productJson = prefs.getString("scannedProducts", null) ?: return emptyList()

        return productJson.split("|").mapNotNull { productStr ->
            val parts = productStr.split("||")
            if (parts.size >= 4) {
                Product(
                    barcode = parts[0],
                    name = parts[1],
                    description = parts[2],
                    type = parts[3],
                    imageUrl = if (parts.size > 4 && parts[4].isNotEmpty()) parts[4] else null
                )
            } else null
        }
    }
}
