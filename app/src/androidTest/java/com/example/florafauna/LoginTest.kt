package com.example.florafauna

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import com.example.florafauna.data.repository.UserRepository
import com.example.florafauna.viewmodel.UserViewModel
import com.example.florafauna.ui.screens.LoginScreen
import org.junit.Rule
import org.junit.Test

class LoginTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val repository = UserRepository()
    private val dummyViewModel = UserViewModel(repository)

    @Test
    fun testVistaLogin() {

        composeTestRule.setContent {
            val navController = rememberNavController()

            LoginScreen(
                navController = navController
            )


        }


        composeTestRule.onNodeWithText("Correo").assertIsDisplayed()
        composeTestRule.onNodeWithText("Contraseña").assertIsDisplayed()


        composeTestRule.onNodeWithText("Correo")
            .performTextInput("correo@example.com")

        composeTestRule.onNodeWithText("Contraseña")
            .performTextInput("Hola1234")

        composeTestRule.onNodeWithText("correo@example.com").assertIsDisplayed()

    }
}