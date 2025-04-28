package com.example.projet_poubheille

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation.compose.rememberNavController
import com.example.projet_poubheille.View.Product
import com.example.projet_poubheille.ui.theme.ProjetpoubheilleTheme
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkTheme = rememberSaveable { mutableStateOf(loadThemePreference()) }
            val navController = rememberNavController()
            val scannedBarcode = rememberSaveable { mutableStateOf<String?>(null) }
            val scannedProducts = rememberSaveable(
                saver = listSaver(
                    save = { list -> list.map { "${it.name}|${it.barcode}" } },
                    restore = { items ->
                        mutableStateListOf<Product>().apply {
                            addAll(items.map { item ->
                                val (name, barcode) = item.split("|")
                                Product(name, barcode,type= TODO(), description = TODO())
                            })
                        }
                    }
                )
            ) { mutableStateListOf<Product>() }

            val barcodeLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
                if (result.contents != null) {
                    val barcode = result.contents
                    Log.d("BarcodeScanner", "Barcode detected: $barcode")
                    Toast.makeText(this, "Code-barres scanné: $barcode", Toast.LENGTH_SHORT).show()
                    scannedBarcode.value = barcode
                    // 🔥 navigation directe vers ProductView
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
}
