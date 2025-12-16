package com.example.florafauna

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import com.example.florafauna.data.repository.UserRepository
import com.example.florafauna.ui.screens.Alerce
import com.example.florafauna.viewmodel.MainViewModel
import com.example.florafauna.viewmodel.UserViewModel
import org.junit.Rule
import org.junit.Test

class AlerceTest {

    @get:Rule
    val composeTestRule = createComposeRule()
    private val userRepo = UserRepository()
    private val dummyUserViewModel = UserViewModel(userRepo)
    private val dummyMainViewModel = MainViewModel()

    @Test
    fun testContenidoVisualAlerce() {
        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            Alerce(
                navController = navController,
                viewModel = dummyMainViewModel,
                userViewModel = dummyUserViewModel
            )
        }

        composeTestRule.onNodeWithText("Flora y Fauna").assertIsDisplayed()


        composeTestRule.onNodeWithText("Alerce").assertIsDisplayed()

        composeTestRule.onNodeWithText("FLORA").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Foto de un alerce").assertIsDisplayed()
    }


    @Test
    fun testBotonVolver() {
        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            Alerce(
                navController = navController,
                viewModel = dummyMainViewModel,
                userViewModel = dummyUserViewModel
            )
        }


        composeTestRule.onNodeWithContentDescription("Volver").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Volver").performClick()
    }
}