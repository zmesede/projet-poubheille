package com.example.projet_poubheille

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.projet_poubheille.features.home.HomeView
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()


    @Test
    fun homeView_displaysScanButton() {
        composeTestRule.setContent {
            HomeView(
                navController = rememberNavController(),
                isDarkTheme = false,
                onScanClick = {},
                scannedProducts = emptyList(),
                trashNames = listOf("P1", "P2", "P3"),
                trashTypes = listOf("Plastique", "Verre", "Carton"),
                onTrashUpdated = { _, _, _ -> },
                onProductScanned = { _ -> }
            )
        }

        composeTestRule
            .onNodeWithText("Scanner un code-barres")
            .assertIsDisplayed()
    }
}
