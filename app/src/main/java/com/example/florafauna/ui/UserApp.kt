package com.example.florafauna.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.florafauna.ui.screens.UserScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserApp() {
    val nav = rememberNavController()


    Scaffold(topBar = {
        TopAppBar(title = { Text("Gestión de Usuarios") })
    }) { paddingValues ->

        NavHost(
            navController = nav,
            startDestination = "list",
            modifier = Modifier.padding(paddingValues)
        ) {



            composable("create") {
                UserScreen(navController = nav)
            }

            composable("edit/{id}") { back ->
                val id = back.arguments?.getString("id")?.toIntOrNull() ?: 0
                Text("Pantalla de edición para ID: $id (Pendiente)")
            }
        }
    }
}