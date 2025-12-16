package com.example.florafauna.ui.screens

import android.widget.Toast

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.florafauna.viewmodel.ArticuloViewModel
import com.example.florafauna.data.model.Categoria
import androidx.compose.ui.Alignment
import com.example.florafauna.navigation.Screen
import com.example.florafauna.ui.theme.Fondo
import kotlinx.coroutines.launch
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import coil.compose.AsyncImage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.runtime.LaunchedEffect
import com.example.florafauna.viewmodel.UserViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.florafauna.data.repository.UserRepository
import com.example.florafauna.data.repository.ArticuloRepository
import com.example.florafauna.data.session.getUserEmail

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Articulo(
    navController: NavController,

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




    var emailGuardado by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        emailGuardado = getUserEmail(context) ?: ""
    }

    val estaLogueado = emailGuardado.isNotBlank()

    val items = listOf(Screen.Home, Screen.Fauna, Screen.Flora)



    var selectedItem by remember { mutableIntStateOf(-1) }
    val scrollState = rememberScrollState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf(Categoria.FLORA) }
    var imagenSeleccionadaUri by remember { mutableStateOf<Uri?>(null) }

    var showImageSourceDialog by remember { mutableStateOf(false) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }

    fun createTempPictureUri(): Uri {
        val tempFile = File.createTempFile("articulo_", ".jpg", context.cacheDir).apply {
            createNewFile()
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            tempFile
        )
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempCameraUri != null) {
            imagenSeleccionadaUri = tempCameraUri
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val flag = Intent.FLAG_GRANT_READ_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flag)
            imagenSeleccionadaUri = uri
        }
    }

    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Agregar foto") },
            text = { Text("¿Desde dónde quieres subir la imagen?") },
            confirmButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    val uri = createTempPictureUri()
                    tempCameraUri = uri
                    cameraLauncher.launch(uri)
                }) { Text("Cámara") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Galería") }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Menú", modifier = Modifier.padding(16.dp))
                NavigationDrawerItem(
                    label = { Text("Registrarse") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("users")
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Añadir especie") },
                    selected = true,
                    onClick = {
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            containerColor = Fondo,
            topBar = {
                TopAppBar(
                    title = { Text("Nueva Especie") },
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
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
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
        ) { innerpadding ->
            Column(
                modifier = Modifier
                    .padding(innerpadding)
                    .verticalScroll(scrollState)
                    .padding(16.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {


                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .size(250.dp)
                        .padding(4.dp)
                        .background(Color.LightGray)
                        .clickable { showImageSourceDialog = true }
                ) {
                    if (imagenSeleccionadaUri != null) {
                        AsyncImage(
                            model = imagenSeleccionadaUri,
                            contentDescription = "Foto del artículo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color.Gray)
                            Text("Toca para agregar foto", color = Color.Gray)
                        }
                    }
                }

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre de la especie") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = { Text("Escribe el contenido aquí") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    maxLines = 10
                )

                Text("Selecciona Categoría:", style = MaterialTheme.typography.titleMedium)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = (categoriaSeleccionada == Categoria.FLORA),
                        onClick = { categoriaSeleccionada = Categoria.FLORA }
                    )
                    Text("Flora")
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = (categoriaSeleccionada == Categoria.FAUNA),
                        onClick = { categoriaSeleccionada = Categoria.FAUNA }
                    )
                    Text("Fauna")
                }
                Spacer(modifier = Modifier.height(16.dp))


                Button(
                    onClick = {
                        if (nombre.isNotBlank() && descripcion.isNotBlank() && imagenSeleccionadaUri != null) {
                            articuloViewModel.guardarArticulo(
                                nombre, descripcion, categoriaSeleccionada,imagenUri = imagenSeleccionadaUri.toString()
                            ) {
                                Toast.makeText(context, "Artículo guardado", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            }
                        } else {
                            if (imagenSeleccionadaUri == null) {
                                Toast.makeText(context, "Por favor, selecciona una imagen", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Llena todos los campos de texto", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Publicar Artículo")
            }
        }
    }
}}