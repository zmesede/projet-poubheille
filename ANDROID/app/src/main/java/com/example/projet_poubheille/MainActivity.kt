package com.example.projet_poubheille

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.example.projet_poubheille.View.ProductView
import com.example.projet_poubheille.ui.theme.ProjetpoubheilleTheme
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    // Use private property to track barcode state
    private var scannedBarcode by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val isDarkTheme = rememberSaveable { mutableStateOf(loadThemePreference()) }
            val navController = rememberNavController()
            val scannedBarcode= rememberSaveable() { mutableStateOf<String?>(null)}
            val barcodeLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
                if (result.contents != null) {
                    val barcode = result.contents
                    Log.d("BarcodeScanner", "Barcode detected: $barcode")
                    Toast.makeText(this, "Code-barres scanné: $barcode", Toast.LENGTH_SHORT).show()
                    scannedBarcode.value = barcode
                } else {
                    Log.d("BarcodeScanner", "Scan annulé")
                    Toast.makeText(this, "Scan annulé", Toast.LENGTH_SHORT).show()
                }
            }
            ProjetpoubheilleTheme(darkTheme = isDarkTheme.value) {
                if (scannedBarcode.value != null) {
                    ProductView(barcode = scannedBarcode.value!!, navController = navController, onBarcodeReset = { scannedBarcode.value = null })
                } else {
                    Navigation(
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
                        index = 1
                    )
                }
            }
        }
    }

    // Méthodes de gestion des préférences de thème
    private fun saveThemePreference(isDarkMode: Boolean) {
        val prefs = getSharedPreferences("PoubellePrefs", MODE_PRIVATE)
        prefs.edit().putBoolean("darkmode", isDarkMode).apply()
    }

    private fun loadThemePreference(): Boolean {
        val prefs = getSharedPreferences("PoubellePrefs", MODE_PRIVATE)
        return prefs.getBoolean("darkmode", false)
    }
}