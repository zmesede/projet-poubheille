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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavController
import com.example.projet_poubheille.View.HomeView
import com.example.projet_poubheille.View.ProductView
import com.example.projet_poubheille.ui.theme.ProjetpoubheilleTheme
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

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
                Toast.makeText(this, "Code-barres scanné: $barcode", Toast.LENGTH_SHORT).show()
                scannedBarcode = barcode
            } else {
                Log.d("BarcodeScanner", "Scan cancelled or failed")
                Toast.makeText(this, "Scan annulé", Toast.LENGTH_SHORT).show()
            }
        }

        setContent {
            val isDarkTheme = rememberSaveable { mutableStateOf(loadThemePreference()) }
            ProjetpoubheilleTheme (darkTheme = isDarkTheme.value) {
                Navigation(
                    isDarkTheme = isDarkTheme.value,
                    onThemeUpdated = { newTheme ->
                        isDarkTheme.value = newTheme
                        saveThemePreference(newTheme)
                    }
                )
            }
            MaterialTheme {
                if (scannedBarcode != null) {
                    ProductView(scannedBarcode!!) {
                        // Reset button to go back to scan screen
                        scannedBarcode = null
                    }
                } else {
                    HomeView (navController = NavController(), isDarkTheme = isDarkTheme){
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

    private fun saveThemePreference(isDarkMode: Boolean) {
        val prefs = getSharedPreferences("PoubellePrefs", MODE_PRIVATE)
        prefs.edit().putBoolean("darkmode", isDarkMode).apply()
    }

    private fun loadThemePreference(): Boolean {
        val prefs = getSharedPreferences("PoubellePrefs", MODE_PRIVATE)
        return prefs.getBoolean("darkmode", false)
    }
}


