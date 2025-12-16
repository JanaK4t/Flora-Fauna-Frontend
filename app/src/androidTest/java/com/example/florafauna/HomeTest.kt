package com.example.florafauna

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.compose.ui.test.performScrollTo
import androidx.test.platform.app.InstrumentationRegistry
import com.example.florafauna.data.repository.ArticuloRepository
import com.example.florafauna.data.repository.UserRepository
import com.example.florafauna.data.session.setUserEmail
import com.example.florafauna.ui.screens.Home
import com.example.florafauna.viewmodel.ArticuloViewModel
import com.example.florafauna.viewmodel.MainViewModel
import com.example.florafauna.viewmodel.UserViewModel
import com.example.florafauna.data.session.clearSession
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val userRepo = UserRepository()
    private val articuloRepo = ArticuloRepository()

    private val dummyUserViewModel = UserViewModel(userRepo)
    private val dummyArticuloViewModel = ArticuloViewModel(articuloRepo)
    private val dummyMainViewModel = MainViewModel()


    @Test
    fun testElementos() {
        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            Home(
                navController = navController,
                viewModel = dummyMainViewModel,
                userViewModel = dummyUserViewModel,
                articuloViewModel = dummyArticuloViewModel
            )
        }

        composeTestRule.onNodeWithText("Flora y Fauna").assertIsDisplayed()
        composeTestRule.onNodeWithText("¡Bienvenido!").assertIsDisplayed()


        composeTestRule.onNodeWithText("Alerce").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Araucaria").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Copihue").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Pudú").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Pingüino").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Güiña").performScrollTo().assertIsDisplayed()


    }

    @Test
    fun testMenuInvitado() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        clearSession(context)

        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            Home(
                navController = navController,
                viewModel = dummyMainViewModel,
                userViewModel = dummyUserViewModel,
                articuloViewModel = dummyArticuloViewModel
            )
        }

        composeTestRule.onNodeWithContentDescription("Menú").performClick()

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Menú").assertIsDisplayed()
        composeTestRule.onNodeWithText("Registrarse").assertIsDisplayed()
        composeTestRule.onNodeWithText("Iniciar sesión").assertIsDisplayed()
    }

    @Test
    fun testMenuUsuarioLogueado() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        setUserEmail(context, "correo@example.com")

        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            Home(
                navController = navController,
                viewModel = dummyMainViewModel,
                userViewModel = dummyUserViewModel,
                articuloViewModel = dummyArticuloViewModel
            )
        }

        composeTestRule.onNodeWithContentDescription("Menú").performClick()

        composeTestRule.waitForIdle()


        composeTestRule.onNodeWithText("Registrarse").assertDoesNotExist()
        composeTestRule.onNodeWithText("Iniciar sesión").assertDoesNotExist()

        composeTestRule.onNodeWithText("Añadir especie").assertIsDisplayed()
    }
}