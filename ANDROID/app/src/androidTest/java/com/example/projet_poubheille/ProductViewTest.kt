package com.example.projet_poubheille

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.projet_poubheille.features.products.details.ProductView
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProductViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun productView_showsLoadingIndicator() {
        composeTestRule.setContent {
            ProductView(
                barcode = "1234567890",
                navController = rememberNavController(),
                onScanClick = {},
                onBarcodeReset = {},
                onProductScanned = {}
            )
        }

        // Ce test suppose que CircularProgressIndicator a un testTag dans ta vue
        composeTestRule
            .onNodeWithTag("LoadingIndicator")
            .assertIsDisplayed()
    }
}
