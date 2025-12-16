package com.example.florafauna

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import com.example.florafauna.data.repository.UserRepository
import com.example.florafauna.viewmodel.MainViewModel
import com.example.florafauna.viewmodel.UserViewModel
import com.example.florafauna.ui.screens.Araucaria
import org.junit.Rule
import org.junit.Test

class AraucariaTest {
    @get:Rule
    val composeTestRule = createComposeRule()
    private val userRepo = UserRepository()
    private val dummyUserViewModel = UserViewModel(userRepo)
    private val dummyMainViewModel = MainViewModel()

    @Test
    fun testContenidoVisualAraucaria() {
        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            Araucaria(
                navController = navController,
                viewModel = dummyMainViewModel,
                userViewModel = dummyUserViewModel
            )
        }

        composeTestRule.onNodeWithText("Flora y Fauna").assertIsDisplayed()


        composeTestRule.onNodeWithText("Araucaria").assertIsDisplayed()

        composeTestRule.onNodeWithText("FLORA").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Foto de una araucaria").assertIsDisplayed()
    }


    @Test
    fun testBotonVolver() {
        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            Araucaria(
                navController = navController,
                viewModel = dummyMainViewModel,
                userViewModel = dummyUserViewModel
            )
        }


        composeTestRule.onNodeWithContentDescription("Volver").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Volver").performClick()
    }
}