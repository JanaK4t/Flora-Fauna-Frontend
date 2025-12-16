package com.example.florafauna

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import androidx.test.platform.app.InstrumentationRegistry
import com.example.florafauna.data.repository.UserRepository
import com.example.florafauna.data.session.setUserName
import com.example.florafauna.data.session.setUserEmail
import com.example.florafauna.data.session.clearSession
import com.example.florafauna.ui.screens.Profile
import com.example.florafauna.viewmodel.UserViewModel
import junit.framework.TestCase.assertEquals
import androidx.navigation.createGraph
import androidx.navigation.compose.composable
import com.example.florafauna.navigation.Screen
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ProfileScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val repository = UserRepository()
    private val dummyViewModel = UserViewModel(repository)

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        clearSession(context)
        setUserName(context, "Usuario De Prueba")
        setUserEmail(context, "prueba@test.com")
    }

    @Test
    fun testDatosDeUsuario() {
        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            Profile(
                navController = navController,
                userViewModel = dummyViewModel
            )
        }

        composeTestRule.onNodeWithText("Usuario De Prueba").assertIsDisplayed()
        composeTestRule.onNodeWithText("prueba@test.com").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nombre").assertIsDisplayed()
    }

    @Test
    fun testBotonCerrarSesion() {
        lateinit var navController: TestNavHostController

        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            navController.graph = navController.createGraph(startDestination = "perfil") {

                composable("perfil") {
                    Profile(
                        navController = navController,
                        userViewModel = dummyViewModel
                    )
                }

                composable(Screen.Home.route) {
                }
            }

            Profile(
                navController = navController,
                userViewModel = dummyViewModel
            )
        }

        composeTestRule.onNodeWithText("Cerrar sesión").performScrollTo()
        composeTestRule.onNodeWithText("Cerrar sesión").performClick()

        val rutaActual = navController.currentBackStackEntry?.destination?.route
        assertEquals(Screen.Home.route, rutaActual)
    }
}