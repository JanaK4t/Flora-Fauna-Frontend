package com.example.florafauna

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import com.example.florafauna.data.repository.UserRepository
import com.example.florafauna.ui.screens.UserScreen
import com.example.florafauna.viewmodel.UserViewModel
import org.junit.Rule
import org.junit.Test

class UserScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val repository = UserRepository()
    private val dummyViewModel = UserViewModel(repository)

    @Test
    fun testVistaCrearUsuario() {

        composeTestRule.setContent {
            val navController = rememberNavController()


            UserScreen(navController = navController)
        }


        composeTestRule.onNodeWithText("Nombre").assertIsDisplayed()
        composeTestRule.onNodeWithText("Correo").assertIsDisplayed()
        composeTestRule.onNodeWithText("Contraseña").assertIsDisplayed()

        composeTestRule.onNodeWithText("Nombre")
            .performTextInput("Juan")

        composeTestRule.onNodeWithText("Correo")
            .performTextInput("correo@example.com")

        composeTestRule.onNodeWithText("Juan").assertIsDisplayed()
        composeTestRule.onNodeWithText("correo@example.com").assertIsDisplayed()
    }
}