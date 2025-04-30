package com.example.projet_poubheille

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.projet_poubheille.features.scanner.ScanBarcodeScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScanBarcodeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun scanBarcodeScreen_displaysScanTextAndButton() {
        composeTestRule.setContent {
            ScanBarcodeScreen(onScanClick = {})
        }

        composeTestRule
            .onNodeWithText("Scanner un code-barres pour obtenir les informations du produit")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Scanner un code-barres")
            .assertIsDisplayed()
    }
}