package com.example.projet_poubheille

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.projet_poubheille.features.settings.SettingsView
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsViewTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun settingsView_displaysDarkModeSwitch() {
        composeTestRule.setContent {
            SettingsView(isDarkTheme = false, onThemeUpdated = {})
        }

        composeTestRule
            .onNodeWithText("Mode sombre")
            .assertIsDisplayed()
    }
}
