package com.example.projet_poubheille

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.projet_poubheille.features.products.list.ListProductView
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ListProductViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun listProductView_displaysEmptyTextWhenNoProducts() {
        composeTestRule.setContent {
            ListProductView(
                navController = rememberNavController(),
                scannedProducts = emptyList(),
                trashIndex = 0,
                trashTypes = listOf("Plastique")
            )
        }

        composeTestRule
            .onNodeWithText("Cette poubelle est vide")
            .assertIsDisplayed()
    }
}
