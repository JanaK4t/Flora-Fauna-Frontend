package com.example.florafauna.ui.screens

import android.widget.Toast

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Divider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.florafauna.R
import com.example.florafauna.navigation.Screen
import com.example.florafauna.ui.theme.Fondo
import com.example.florafauna.ui.theme.Verde
import com.example.florafauna.viewmodel.MainViewModel
import com.example.florafauna.viewmodel.UserViewModel
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import com.example.florafauna.data.remote.ApiClient
import com.example.florafauna.data.repository.UserRepository
import com.example.florafauna.viewmodel.ArticuloViewModel
import com.example.florafauna.data.repository.ArticuloRepository
import com.example.florafauna.data.session.getUserEmail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Home(
    navController: NavController,
    viewModel: MainViewModel,
    userViewModel: UserViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = UserRepository()
                @Suppress("UNCHECKED_CAST")
                return UserViewModel(repository) as T
            }
        }
    ),
    articuloViewModel: ArticuloViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = ArticuloRepository()
                @Suppress("UNCHECKED_CAST")
                return ArticuloViewModel(repository) as T
            }
        }
    )

) {
    val context = LocalContext.current



    val articuloViewModel: ArticuloViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {

                val repository = ArticuloRepository()

                @Suppress("UNCHECKED_CAST")
                return ArticuloViewModel(repository) as T
            }
        }
    )

    val listaArticulos by articuloViewModel.articulos.collectAsState()
    val userEstado by userViewModel.estado.collectAsState()
    var emailGuardado by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        emailGuardado = getUserEmail(context) ?: ""
    }

    val estaLogueado = emailGuardado.isNotBlank()
    val items = listOf(Screen.Fauna, Screen.Flora, Screen.Profile)
    var selectedItem by remember { mutableIntStateOf(-1) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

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
                        if (estaLogueado) {
                            navController.navigate("articulo")
                        } else {
                            Toast.makeText(context, "Debes iniciar sesión para publicar", Toast.LENGTH_SHORT).show()
                            navController.navigate("users")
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
                            label = { Text(if (screen == Screen.Flora) "Flora" else if (screen == Screen.Fauna) "Fauna" else "Perfil") },
                            icon = {
                                Icon(
                                    imageVector = if (screen == Screen.Flora) Icons.Default.Eco else if (screen == Screen.Fauna) Icons.Default.Pets else Icons.Default.Person,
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
                    .padding(16.dp)
                    .background(Fondo)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    "¡Bienvenido!",
                    modifier = Modifier.padding(bottom = 8.dp),
                    style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Verde)
                )

                if (listaArticulos.isEmpty()) {
                    Text("No hay especies nuevas agregadas.")
                } else {
                    Text("Agregados Recientemente:", style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Verde))

                    listaArticulos.forEach { articulo ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            AsyncImage(
                                model = articulo.imagenUri,
                                contentDescription = null,
                                modifier = Modifier.size(140.dp),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(articulo.nombre, style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Verde))
                                Text(text = articulo.descripcion, maxLines = 3, style = TextStyle(fontSize = 14.sp))
                                Button(
                                    onClick = { navController.navigate("detalle_articulo/${articulo.idArticulo}") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Verde)
                                ) { Text("Ver más") }
                            }
                        }

                    }
                    Divider()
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

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.guina),
                        contentDescription = null,
                        modifier = Modifier.size(140.dp),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Güiña", style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Verde))
                        Text("La Guiña (Leopardus guigna) es el felino salvaje más pequeño de América. " +
                                "Habita los bosques templados de Chile y Argentina. " +
                                "Es un experto trepador que pasa gran parte de su vida en los árboles. " +
                                "Su pelaje es manchado, aunque existen ejemplares totalmente negros (melánicos). " +
                                "A pesar de su fama de 'ladrón' en la cultura popular, cumple un rol vital controlando plagas de roedores.", maxLines = 3)
                        Button(
                            onClick = { navController.navigate("guina") },
                            colors = ButtonDefaults.buttonColors(containerColor = Verde)
                        ) { Text("Ver más") }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.pinguino),
                        contentDescription = null,
                        modifier = Modifier.size(140.dp),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pingüino", style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Verde))
                        Text("El Pingüino de Humboldt (Spheniscus humboldti) es un ave marina endémica de las costas de Chile y Perú. " +
                                "A diferencia de sus parientes polares, habita en islotes rocosos y zonas templadas. " +
                                "Se distingue fácilmente por la mancha rosada en su rostro, que le ayuda a regular la temperatura corporal. " +
                                "Es un excelente nadador que nidifica en cuevas o agujeros excavados en el suelo. " +
                                "Actualmente se encuentra en estado Vulnerable.", maxLines = 3)
                        Button(
                            onClick = { navController.navigate("pinguino") },
                            colors = ButtonDefaults.buttonColors(containerColor = Verde)
                        ) { Text("Ver más") }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.pudu),
                        contentDescription = null,
                        modifier = Modifier.size(140.dp),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Pudú", style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Verde))
                        Text( "El Pudú (Pudu puda) ostenta el título de ser el ciervo más pequeño del mundo. " +
                                "Habita en los densos bosques templados del sur de Chile y Argentina. " +
                                "Mide apenas 40 cm de altura y se caracteriza por su timidez. " +
                                "Para escapar de los depredadores, corre en zig-zag a través de la vegetación espesa donde animales más grandes no pueden entrar. " +
                                "Lamentablemente, su población está amenazada por ataques de perros y la fragmentación de su hábitat.", maxLines = 3)
                        Button(
                            onClick = { navController.navigate("pudu") },
                            colors = ButtonDefaults.buttonColors(containerColor = Verde)
                        ) { Text("Ver más") }
                    }
                }
            }
        }
    }
}