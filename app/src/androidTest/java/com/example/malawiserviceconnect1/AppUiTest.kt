package com.example.malawiserviceconnect1

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.malawiserviceconnect1.ui.auth.LoginScreen
import com.example.malawiserviceconnect1.ui.theme.MalawiServiceConnect1Theme
import org.junit.Rule
import org.junit.Test

class AppUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun loginScreen_displaysAppNameAndLoginButton() {
        composeTestRule.setContent {
            MalawiServiceConnect1Theme(darkTheme = false) {
                LoginScreen(
                    onLoginSuccess = {},
                    onNavigateRegister = {},
                    isDarkMode = false
                )
            }
        }

        composeTestRule.onNodeWithText("Malawi Service Connect").assertExists()
        composeTestRule.onNodeWithText("Login").assertExists()
        composeTestRule.onNodeWithText("Don't have an account? Sign Up").assertExists()
    }

    @Test
    fun loginScreen_emptyClick_showsErrorMessage() {
        composeTestRule.setContent {
            MalawiServiceConnect1Theme(darkTheme = false) {
                LoginScreen(
                    onLoginSuccess = {},
                    onNavigateRegister = {},
                    isDarkMode = false
                )
            }
        }

        composeTestRule.onNodeWithText("Login").performClick()
        composeTestRule.onNodeWithText("Username and password cannot be empty!").assertExists()
    }
}
