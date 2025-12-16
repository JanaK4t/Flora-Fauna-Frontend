package com.example.florafauna

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.florafauna.navigation.NavigationEvent
import com.example.florafauna.navigation.Screen
import com.example.florafauna.ui.screens.Alerce
import com.example.florafauna.ui.screens.Articulo
import com.example.florafauna.ui.screens.Araucaria
import com.example.florafauna.ui.screens.Fauna
import com.example.florafauna.ui.screens.Copihue
import com.example.florafauna.ui.screens.DetalleArticulo
import com.example.florafauna.ui.screens.Guina
import com.example.florafauna.ui.screens.Home
import com.example.florafauna.ui.screens.Pinguino
import com.example.florafauna.ui.screens.Pudu
import com.example.florafauna.ui.screens.Profile
import com.example.florafauna.ui.screens.UserScreen
import com.example.florafauna.ui.screens.Flora
import com.example.florafauna.viewmodel.MainViewModel
import kotlinx.coroutines.flow.collectLatest
import com.example.florafauna.ui.screens.LoginScreen


@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val navController = rememberNavController()

            LaunchedEffect(Unit) {
                mainViewModel.navigationEvents.collectLatest { event ->
                    when (event) {
                        is NavigationEvent.NavigateTo -> {
                            navController.navigate(event.route) {
                                event.popUpToRoute?.let {
                                    popUpTo(it) { inclusive = event.inclusive }
                                }
                                launchSingleTop = event.singleTop
                                restoreState = true
                            }
                        }
                        is NavigationEvent.PopBackStack -> navController.popBackStack()
                        is NavigationEvent.NavigateUp -> navController.navigateUp()
                    }
                }
            }

            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
            ) {

                composable(Screen.Profile.route) {
                    Profile(navController = navController)
                }

                composable(Screen.Home.route) {
                    Home(navController, mainViewModel)
                }

                composable(Screen.Flora.route) {
                    Flora(navController, mainViewModel)
                }
                composable(Screen.Fauna.route) {
                    Fauna(navController, mainViewModel)
                }

                composable("users") {
                    UserScreen(navController = navController)
                }

                composable(Screen.Alerce.route) {
                    Alerce(navController, mainViewModel)
                }
                composable(Screen.Araucaria.route) {
                    Araucaria(navController, mainViewModel)
                }
                composable(Screen.Copihue.route) {
                    Copihue(navController, mainViewModel)
                }
                composable(Screen.Guina.route) {
                    Guina(navController, mainViewModel)
                }
                composable(Screen.Pinguino.route) {
                    Pinguino(navController, mainViewModel)
                }
                composable(Screen.Pudu.route) {
                    Pudu(navController, mainViewModel)
                }

                composable(Screen.Articulo.route) {
                    Articulo(navController = navController)
                }

                composable(Screen.Login.route) {
                    LoginScreen(navController = navController)
                }


                composable(
                    route = "detalle_articulo/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getInt("id") ?: 0

                    DetalleArticulo(navController = navController, articuloId = id)
                }
            }
        }
    }
}