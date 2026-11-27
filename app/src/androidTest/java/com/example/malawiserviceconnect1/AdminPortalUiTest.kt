package com.example.malawiserviceconnect1

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.malawiserviceconnect1.ui.admin.AdminMainScreen
import com.example.malawiserviceconnect1.ui.theme.MalawiServiceConnect1Theme
import org.junit.Rule
import org.junit.Test

class AdminPortalUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun adminPortal_vettingTab_displaysPendingProviders() {
        composeTestRule.setContent {
            MalawiServiceConnect1Theme(darkTheme = false) {
                AdminMainScreen(
                    onLogout = {},
                    isDarkMode = false,
                    onToggleTheme = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Welcome, Admin").assertExists()
        composeTestRule.onNodeWithText("Blessings Phiri").assertExists()
        composeTestRule.onNodeWithText("Inspect Certifications").assertExists()
    }

    @Test
    fun adminPortal_usersTab_displaysUsersAndBanButtons() {
        composeTestRule.setContent {
            MalawiServiceConnect1Theme(darkTheme = false) {
                AdminMainScreen(
                    onLogout = {},
                    isDarkMode = false,
                    onToggleTheme = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Users").performClick()
        composeTestRule.onNodeWithText("User Accounts & Reports Management").assertExists()
        composeTestRule.onNodeWithText("Mary Phiri").assertExists()
        composeTestRule.onNodeWithText("John Banda").assertExists()
    }
}
