package com.example.florafauna

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import com.example.florafauna.data.repository.ArticuloRepository
import com.example.florafauna.ui.screens.DetalleArticulo
import com.example.florafauna.viewmodel.ArticuloViewModel
import org.junit.Rule
import org.junit.Test

class DetalleArticuloTest {

    @get:Rule
    val composeTestRule = createComposeRule()
    private val repository = ArticuloRepository()
    private val dummyViewModel = ArticuloViewModel(repository)


    @Test
    fun testBotonVolver() {
        composeTestRule.setContent {
            val navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())

            DetalleArticulo(
                navController = navController,
                articuloId = 1,
                articuloViewModel = dummyViewModel
            )
        }

        composeTestRule.onNodeWithContentDescription("Volver").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Volver").performClick()
    }
}