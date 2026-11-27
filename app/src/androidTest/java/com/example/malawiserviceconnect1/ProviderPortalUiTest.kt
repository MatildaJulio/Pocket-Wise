package com.example.malawiserviceconnect1

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.malawiserviceconnect1.ui.provider.ProviderMainScreen
import com.example.malawiserviceconnect1.ui.theme.MalawiServiceConnect1Theme
import org.junit.Rule
import org.junit.Test

class ProviderPortalUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun providerDashboard_displaysPendingBookingRequests() {
        composeTestRule.setContent {
            MalawiServiceConnect1Theme(darkTheme = false) {
                ProviderMainScreen(
                    onOpenChat = { _, _ -> },
                    onLogout = {},
                    isDarkMode = false,
                    onToggleTheme = {}
                )
            }
        }

        composeTestRule.onNodeWithText("John Banda").assertExists()
        composeTestRule.onNodeWithText("Pending Booking Requests").assertExists()
        composeTestRule.onNodeWithText("Mary Phiri").assertExists()
        composeTestRule.onNodeWithText("Accept").assertExists()
        composeTestRule.onNodeWithText("Decline").assertExists()
    }

    @Test
    fun providerPortal_availabilityTab_rendersWeeklyHoursAndBlockTime() {
        composeTestRule.setContent {
            MalawiServiceConnect1Theme(darkTheme = false) {
                ProviderMainScreen(
                    onOpenChat = { _, _ -> },
                    onLogout = {},
                    isDarkMode = false,
                    onToggleTheme = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Availability").performClick()
        composeTestRule.onNodeWithText("Manage Availability").assertExists()
        composeTestRule.onNodeWithText("Weekly Working Hours").assertExists()
        composeTestRule.onNodeWithText("Block Time for Private / External Work").assertExists()
    }
}
