package com.example.florafauna.ui.screens

import android.widget.Toast
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.filled.Pets
import com.example.florafauna.R
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Menu
import androidx.compose.runtime.LaunchedEffect
import com.example.florafauna.viewmodel.MainViewModel
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.florafauna.navigation.Screen
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import com.example.florafauna.ui.theme.Fondo
import com.example.florafauna.ui.theme.Verde
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import com.example.florafauna.viewmodel.UserViewModel
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import coil.compose.AsyncImage
import com.example.florafauna.data.model.Categoria
import com.example.florafauna.data.remote.ApiClient
import com.example.florafauna.data.repository.ArticuloRepository
import com.example.florafauna.data.repository.UserRepository
import com.example.florafauna.data.session.getUserEmail
import com.example.florafauna.viewmodel.ArticuloViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Flora(
    navController: NavController,
    viewModel: MainViewModel = viewModel(),
    articuloViewModel: ArticuloViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = ArticuloRepository()
                @Suppress("UNCHECKED_CAST")
                return ArticuloViewModel(repository) as T
            }
        }
    ),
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
    val articuloViewModel: ArticuloViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = ArticuloRepository()
                @Suppress("UNCHECKED_CAST")
                return ArticuloViewModel(repository) as T
            }
        }
    )
    val items = listOf(Screen.Home,Screen.Fauna,Screen.Profile)
    var selectedItem by remember { mutableStateOf(-1) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val userEstado by userViewModel.estado.collectAsState()

    var emailGuardado by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        emailGuardado = getUserEmail(context) ?: ""
    }

    val estaLogueado = emailGuardado.isNotBlank()

    val listaArticulos by articuloViewModel.articulos.collectAsState()
    val listaFlora = listaArticulos.filter { it.categoria == Categoria.FLORA }

    ModalNavigationDrawer( drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet{
                Text("Menú",modifier = Modifier.padding(16.dp))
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
    ){

        Scaffold(
            containerColor = Fondo,
            topBar = {
                TopAppBar(
                    title = { Text("Flora y Fauna") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú")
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
                            label = {Text(if (screen == Screen.Home) "Inicio" else if (screen == Screen.Fauna) "Fauna" else "Perfil")},
                            icon = {
                                Icon(
                                    imageVector = if (screen == Screen.Home) Icons.Default.Home else if (screen == Screen.Fauna) Icons.Default.Pets else Icons.Default.Person,
                                    contentDescription = screen.route
                                )
                            }
                        )
                    }
                }
            }
        ) {innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
                .background(Fondo)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(20.dp)

        ){
            Text(text="Flora",modifier = Modifier.padding(16.dp), style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Verde))




                listaFlora.forEach { articulo ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = articulo.imagenUri,
                            contentDescription = null,
                            modifier = Modifier.size(140.dp),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                articulo.nombre,
                                style = TextStyle(
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Verde
                                )
                            )
                            Text(
                                text = articulo.descripcion,
                                maxLines = 3,
                                style = TextStyle(fontSize = 14.sp)
                            )
                            Button(
                                onClick = { navController.navigate("detalle_articulo/${articulo.idArticulo}") },
                                colors = ButtonDefaults.buttonColors(containerColor = Verde)
                            ) { Text("Ver más") }
                        }
                    }

                }




            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.alerce),
                    contentDescription = null,
                    modifier = Modifier.size(140.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Alerce", style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Verde))
                    Text("El Alerce (Fitzroya cupressoides), conocido como Lahuán, es un árbol nativo milenario y Monumento Natural de Chile." +
                            "Es la segunda especie más longeva del planeta, pudiendo vivir más de 3.600 años." +
                            "Crece en los bosques templados lluviosos del sur y destaca por su gran altura y su valiosa madera rojiza resistente al paso del tiempo.", maxLines = 3)
                    Button(
                        onClick = { navController.navigate("alerce") },
                        colors = ButtonDefaults.buttonColors(containerColor = Verde)
                    ) { Text("Ver más") }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.araucaria),
                    contentDescription = null,
                    modifier = Modifier.size(140.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Araucaria", style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Verde))
                    Text( "La Araucaria o Pehuén (Araucaria araucana) es una conífera milenaria y símbolo de los Andes del sur de Chile. " +
                            "Considerada un fósil viviente, destaca por su forma de paraguas y sus hojas duras y punzantes. " +
                            "Su semilla, el piñón, es un alimento sagrado y fundamental para el pueblo Pehuenche. " +
                            "Actualmente es Monumento Natural y se encuentra protegida por ley.", maxLines = 3)
                    Button(
                        onClick = { navController.navigate("araucaria") },
                        colors = ButtonDefaults.buttonColors(containerColor = Verde)
                    ) { Text("Ver más") }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.copihue),
                    contentDescription = null,
                    modifier = Modifier.size(140.dp),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Copihue", style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Verde))
                    Text("El Copihue (Lapageria rosea) es la Flor Nacional de Chile. " +
                            "Es una enredadera endémica de los bosques templados del centro y sur del país. " +
                            "Se caracteriza por sus bellas flores en forma de campana, de textura cerosa y colores que varían entre el rojo intenso, rosado y blanco. " +
                            "Crece lentamente bajo la sombra de grandes árboles y simboliza la identidad y el patrimonio natural chileno.", maxLines = 3)
                    Button(
                        onClick = { navController.navigate("copihue") },
                        colors = ButtonDefaults.buttonColors(containerColor = Verde)
                    ) { Text("Ver más") }
                }
            }

            }
        }
    }
}




