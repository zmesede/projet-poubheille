package com.example.poubelle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.poubelle.ui.theme.PoubelleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val isDarkTheme = rememberSaveable { mutableStateOf(loadThemePreference()) }

            PoubelleTheme(darkTheme = isDarkTheme.value) {
                Navigation(
                    isDarkTheme = isDarkTheme.value,
                    onThemeUpdated = { newTheme ->
                        isDarkTheme.value = newTheme
                        saveThemePreference(newTheme)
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


