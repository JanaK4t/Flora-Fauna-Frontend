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
import com.example.florafauna.ui.screens.Pinguino
import org.junit.Rule
import org.junit.Test

class PinguinoTest {

    @get:Rule
    val composeTestRule = createComposeRule()
    private val userRepo = UserRepository()
    private val dummyUserViewModel = UserViewModel(userRepo)
    private val dummyMainViewModel = MainViewModel()

    @Test
    fun testContenidoVisualPinguino() {
        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            Pinguino(
                navController = navController,
                viewModel = dummyMainViewModel,
                userViewModel = dummyUserViewModel
            )
        }

        composeTestRule.onNodeWithText("Flora y Fauna").assertIsDisplayed()


        composeTestRule.onNodeWithText("Pinguino de Humboldt").assertIsDisplayed()

        composeTestRule.onNodeWithText("FAUNA").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Foto de unos pinguinos").assertIsDisplayed()
    }


    @Test
    fun testBotonVolver() {
        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            Pinguino(
                navController = navController,
                viewModel = dummyMainViewModel,
                userViewModel = dummyUserViewModel
            )
        }


        composeTestRule.onNodeWithContentDescription("Volver").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Volver").performClick()
    }
}