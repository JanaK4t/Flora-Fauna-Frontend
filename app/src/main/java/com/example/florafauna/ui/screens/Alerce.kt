package com.example.florafauna.ui.screens

import android.widget.Toast
import androidx.compose.ui.Alignment
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.florafauna.R
import com.example.florafauna.navigation.Screen
import com.example.florafauna.ui.theme.Fondo
import com.example.florafauna.ui.theme.Verde
import com.example.florafauna.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.SuggestionChip
import androidx.compose.ui.graphics.Color
import com.example.florafauna.viewmodel.UserViewModel
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.florafauna.data.repository.UserRepository
import androidx.compose.runtime.LaunchedEffect
import com.example.florafauna.data.session.getUserEmail


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Alerce(
    navController: NavController,
    viewModel: MainViewModel = viewModel(),
    userViewModel: UserViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = UserRepository()
                @Suppress("UNCHECKED_CAST")
                return UserViewModel(repository) as T
            }
        }
    )

) {
    val context = LocalContext.current
    val userViewModel: UserViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {

                val repository = UserRepository()

                @Suppress("UNCHECKED_CAST")
                return UserViewModel(repository) as T
            }
        }
    )
    val items = listOf(Screen.Home,Screen.Fauna, Screen.Flora )
    var selectedItem by remember { mutableStateOf(-1) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    var emailGuardado by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        emailGuardado = getUserEmail(context) ?: ""
    }

    val estaLogueado = emailGuardado.isNotBlank()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Menú", modifier = Modifier.padding(16.dp))

               if (!estaLogueado) {
                   NavigationDrawerItem(
                       label = { Text("Registrarse") },
                       selected = false,
                       onClick = {
                           scope.launch { drawerState.close() }
                           navController.navigate("users")
                       }
                   )
               }
                if (!estaLogueado) {
                    NavigationDrawerItem(
                        label = { Text("Iniciar sesión") },
                        selected = false,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate("login")
                        }
                    )
                }
                NavigationDrawerItem(
                    label = { Text("Añadir especie") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }

                        if (estaLogueado){
                            navController.navigate("articulo")
                        }else {
                            Toast.makeText(context, "Debes iniciar sesión para publicar", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    ) {
        Scaffold(
            containerColor = Fondo,
            topBar = {
                TopAppBar(
                    title = { Text("Flora y Fauna") },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    items.forEachIndexed { index, screen ->
                        NavigationBarItem(
                            selected = selectedItem == index,
                            onClick = {
                                selectedItem = index
                                viewModel.navigateTo(screen)
                            },
                            label = { Text(if (screen == Screen.Home) "Inicio" else if (screen == Screen.Flora) "Flora" else "Fauna") },
                            icon = {
                                Icon(
                                    imageVector = if (screen == Screen.Home) Icons.Default.Home else if (screen == Screen.Flora) Icons.Default.Eco else Icons.Default.Pets,
                                    contentDescription = screen.route
                                )
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->


            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
                    .background(Fondo)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Alerce",
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Verde
                    )
                )


                Image(
                    painter = painterResource(R.drawable.alerce),
                    contentDescription = "Foto de un alerce",
                    modifier = Modifier
                        .size(250.dp)
                        .padding(4.dp),
                    contentScale = ContentScale.Fit
                )

                SuggestionChip(
                    onClick = { },
                    label = { Text("FLORA") }
                )


                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        text = "El Alerce (Fitzroya cupressoides), conocido como Lahuán, es un árbol nativo milenario y Monumento Natural de Chile. " +
                                "Es la segunda especie más longeva del planeta, pudiendo vivir más de 3.600 años. " +
                                "Crece en los bosques templados lluviosos del sur y destaca por su gran altura y su valiosa madera rojiza resistente al paso del tiempo.",
                        modifier = Modifier.padding(16.dp),
                        style = TextStyle(fontSize = 16.sp)
                    )
                }


        }

        }
    }
}