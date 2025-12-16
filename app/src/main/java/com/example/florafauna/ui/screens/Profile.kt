package com.example.florafauna.ui.screens

import android.app.Application
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.foundation.clickable
import java.io.File
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.content.Context
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.florafauna.data.session.clearSession
import com.example.florafauna.navigation.Screen
import com.example.florafauna.viewmodel.ProfileViewModel
import com.example.florafauna.viewmodel.ProfileViewModelFactory
import com.example.florafauna.viewmodel.UserViewModel
import kotlinx.coroutines.flow.firstOrNull
import androidx.core.content.FileProvider
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Home
import com.example.florafauna.ui.theme.Fondo
import com.example.florafauna.ui.theme.Verde
import com.example.florafauna.ui.theme.Rojo
import androidx.compose.foundation.background
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.florafauna.data.remote.ApiClient
import com.example.florafauna.data.repository.UserRepository
import com.example.florafauna.ui.utils.uriToBase64
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.graphics.asImageBitmap
import com.example.florafauna.data.session.getUserPhoto
import com.example.florafauna.data.session.getUserName
import com.example.florafauna.data.session.getUserEmail
import com.example.florafauna.data.session.setUserPhoto
import androidx.compose.material.icons.filled.Person
import androidx.compose.foundation.Image

import androidx.compose.foundation.verticalScroll
import android.widget.Toast
import androidx.compose.foundation.layout.height

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Profile(
    navController: NavController,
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
    val scope = rememberCoroutineScope()


    var nombreSesion by remember { mutableStateOf("") }
    var correoSesion by remember { mutableStateOf("") }
    var fotoBase64 by remember { mutableStateOf("") }
    var estaSubiendo by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        nombreSesion = getUserName(context) ?: ""
        correoSesion = getUserEmail(context) ?: ""
        fotoBase64 = getUserPhoto(context) ?: ""
    }

    var showImageSourceDialog by remember { mutableStateOf(false) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    val items = listOf(Screen.Home,Screen.Fauna, Screen.Flora )
    var selectedItem by remember { mutableStateOf(-1) }


    val estado by userViewModel.estado.collectAsState()
    val ctx = LocalContext.current
    val userEstado by userViewModel.estado.collectAsState()
    var showPass by remember { mutableStateOf(false) }






    val scrollState = rememberScrollState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)



    fun procesarNuevaImagen(uri: Uri) {
        val nuevoBase64 = uriToBase64(context, uri)

        if (nuevoBase64 != null && correoSesion.isNotEmpty()) {
            fotoBase64 = nuevoBase64

            scope.launch {
                estaSubiendo = true

                val exito = userViewModel.actualizarFotoPerfil(correoSesion, nuevoBase64)

                if (exito) {
                    setUserPhoto(context, nuevoBase64)
                    Toast.makeText(context, "Foto actualizada", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Error al subir foto al servidor", Toast.LENGTH_LONG).show()
                }
                estaSubiendo = false
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> uri?.let { procesarNuevaImagen(it) } }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success -> if (success && tempCameraUri != null) procesarNuevaImagen(tempCameraUri!!) }

    fun createTempPictureUri(context: Context): Uri {
        val tempFile = File.createTempFile("foto_perfil", ".jpg", context.cacheDir).apply { createNewFile() }
        return FileProvider.getUriForFile(context, "${context.packageName}.provider", tempFile)
    }

    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Cambiar foto de perfil") },
            text = { Text("Elige una opción") },
            confirmButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    val uri = createTempPictureUri(context)
                    tempCameraUri = uri
                    cameraLauncher.launch(uri)
                }) { Text("Cámara") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }) { Text("Galería") }
            }
        )
    }







    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Actualizar foto") },
            text = { Text("Selecciona el origen de la imagen") },
            confirmButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    val uri = createTempPictureUri(ctx)
                    tempCameraUri = uri
                    cameraLauncher.launch(uri)
                }) {
                    Text("Cámara")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showImageSourceDialog = false
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }) {
                    Text("Galería")
                }
            }
        )
    }

    Scaffold(
        containerColor = Fondo,
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") }
            )
        },
        bottomBar={
            NavigationBar {
                items.forEachIndexed { index, screen ->
                    NavigationBarItem(
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index
                            navController.navigate(screen.route) {
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        label = {Text(if (screen == Screen.Flora) "Flora" else if (screen == Screen.Home) "Inicio" else "Fauna")},
                        icon = {
                            Icon(
                                imageVector = if (screen == Screen.Flora) Icons.Default.Eco else if (screen == Screen.Fauna) Icons.Default.Pets   else Icons.Default.Home,
                                contentDescription = screen.route
                            )
                        }

                    )
                }
            }
        }
    ) { p ->
        Column(
            modifier = Modifier
                .padding(p)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Card(
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = Color.LightGray),
                    modifier = Modifier
                        .size(140.dp)
                        .clickable { showImageSourceDialog = true }
                ) {
                    val bitmap = remember(fotoBase64) {
                        if (fotoBase64.isNotEmpty()) {
                            try {
                                val imageBytes = Base64.decode(fotoBase64, Base64.DEFAULT)
                                BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                            } catch (e: Exception) {
                                null
                            }
                        } else null
                    }

                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Foto de perfil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(80.dp),
                                tint = Color.Gray
                            )
                        }
                    }}}


                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Verde),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Nombre",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(0.7f)
                            )
                            Text(nombreSesion, color = Color.White)


                            Text(
                                "Correo",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(0.7f)
                            )
                            Text(correoSesion, color = Color.White)
                        }
                    }






                    Button(
                        onClick = {
                            clearSession(context)
                            userViewModel.limpiarFormulario()
                            navController.navigate(Screen.Home.route) { popUpTo(0) }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Rojo),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Cerrar sesión", fontSize = 16.sp)
                    }
                }
            }
        }





