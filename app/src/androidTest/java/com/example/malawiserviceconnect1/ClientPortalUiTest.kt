package com.example.malawiserviceconnect1

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.malawiserviceconnect1.ui.customer.CustomerMainScreen
import com.example.malawiserviceconnect1.ui.theme.MalawiServiceConnect1Theme
import org.junit.Rule
import org.junit.Test

class ClientPortalUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun clientDashboard_rendersWelcomeMessageAndCategories() {
        composeTestRule.setContent {
            MalawiServiceConnect1Theme(darkTheme = false) {
                CustomerMainScreen(
                    onNavigateToCategory = {},
                    onNavigateToProviderProfile = {},
                    onNavigateToBooking = { _, _ -> },
                    onOpenChat = { _, _ -> },
                    onLogout = {},
                    isDarkMode = false,
                    onToggleTheme = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Welcome back, Mary Phiri!").assertExists()
        composeTestRule.onNodeWithText("Service Categories").assertExists()
        composeTestRule.onNodeWithText("Plumbing").assertExists()
        composeTestRule.onNodeWithText("Electrical").assertExists()
    }

    @Test
    fun clientDashboard_navigationBar_switchesTabs() {
        composeTestRule.setContent {
            MalawiServiceConnect1Theme(darkTheme = false) {
                CustomerMainScreen(
                    onNavigateToCategory = {},
                    onNavigateToProviderProfile = {},
                    onNavigateToBooking = { _, _ -> },
                    onOpenChat = { _, _ -> },
                    onLogout = {},
                    isDarkMode = false,
                    onToggleTheme = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Bookings").performClick()
        composeTestRule.onNodeWithText("My Bookings").assertExists()

        composeTestRule.onNodeWithText("Profile").performClick()
        composeTestRule.onNodeWithText("Client Profile & Settings").assertExists()
    }
}
