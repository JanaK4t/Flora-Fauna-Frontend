package com.example.florafauna

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput

import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import com.example.florafauna.data.repository.ArticuloRepository
import com.example.florafauna.data.repository.UserRepository
import com.example.florafauna.ui.screens.Articulo
import com.example.florafauna.viewmodel.ArticuloViewModel
import com.example.florafauna.viewmodel.UserViewModel
import org.junit.Rule
import org.junit.Test

class ArticuloScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()
    private val userRepo = UserRepository()
    private val articuloRepo = ArticuloRepository()

    private val dummyUserViewModel = UserViewModel(userRepo)
    private val dummyArticuloViewModel = ArticuloViewModel(articuloRepo)

    @Test
    fun testFormularioVacioYTitulos() {
        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            Articulo(
                navController = navController,
                userViewModel = dummyUserViewModel,
                articuloViewModel = dummyArticuloViewModel
            )
        }

        composeTestRule.onNodeWithText("Nueva Especie").assertIsDisplayed()
        composeTestRule.onNodeWithText("Nombre de la especie").assertIsDisplayed()
        composeTestRule.onNodeWithText("Escribe el contenido aquí").assertIsDisplayed()
        composeTestRule.onNodeWithText("Publicar Artículo").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun testEscribirEnElFormulario() {
        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            Articulo(
                navController = navController,
                userViewModel = dummyUserViewModel,
                articuloViewModel = dummyArticuloViewModel
            )
        }

        composeTestRule.onNodeWithText("Nombre de la especie")
            .performTextInput("Animal")

        composeTestRule.onNodeWithText("Escribe el contenido aquí")
            .performTextInput("Es un animal")

        composeTestRule.onNodeWithText("Animal").assertIsDisplayed()
        composeTestRule.onNodeWithText("Es un animal").assertIsDisplayed()
    }


    @Test
    fun testAbrirDialogoDeFoto() {
        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            Articulo(
                navController = navController,
                userViewModel = dummyUserViewModel,
                articuloViewModel = dummyArticuloViewModel
            )
        }

        composeTestRule.onNodeWithText("Toca para agregar foto").performClick()
        composeTestRule.onNodeWithText("Agregar foto").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cámara").assertIsDisplayed()
        composeTestRule.onNodeWithText("Galería").assertIsDisplayed()
    }
}