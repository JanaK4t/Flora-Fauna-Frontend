package com.example.florafauna.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.florafauna.data.repository.UserRepository
import com.example.florafauna.data.session.setUserName
import com.example.florafauna.data.session.setUserEmail
import com.example.florafauna.navigation.Screen
import com.example.florafauna.ui.theme.Fondo
import com.example.florafauna.ui.theme.Verde
import com.example.florafauna.viewmodel.UserViewModel
import kotlinx.coroutines.launch
import com.example.florafauna.data.session.setUserPhoto
import androidx.compose.material.icons.filled.Home

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavController) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val items = listOf(Screen.Home, Screen.Flora, Screen.Fauna)
    var selectedItem by remember { mutableIntStateOf(-1) }

    val userViewModel: UserViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = UserRepository()
                @Suppress("UNCHECKED_CAST")
                return UserViewModel(repository) as T
            }
        }
    )

    val estado by userViewModel.estado.collectAsState()

    Scaffold(
        containerColor = Fondo,
        topBar = { TopAppBar(title = { Text("Iniciar Sesión") }) },
                bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, screen ->
                    NavigationBarItem(
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index
                            navController.navigate(screen.route) { launchSingleTop = true }
                        },
                        label = { Text(if (screen == Screen.Flora) "Flora" else if (screen == Screen.Fauna) "Fauna" else "Home") },
                        icon = {
                            Icon(
                                imageVector = if (screen == Screen.Flora) Icons.Default.Eco else if (screen == Screen.Fauna) Icons.Default.Pets else Icons.Default.Home,
                                contentDescription = screen.route
                            )
                        }
                    )
                }
            }
        }
    )
    { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            OutlinedTextField(
                value = estado.correo,
                onValueChange = { userViewModel.onCorreoChange(it) },
                label = { Text("Correo") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            var claveVisible by remember { mutableStateOf(false) }
            OutlinedTextField(
                value = estado.contrasena,
                onValueChange = { userViewModel.onClaveChange(it) },
                label = { Text("Contraseña") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (claveVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if (claveVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { claveVisible = !claveVisible }) {
                        Icon(imageVector = image, contentDescription = null)
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (estado.correo.isNotBlank() && estado.contrasena.isNotBlank()) {
                        scope.launch {
                            val usuarioLogueado = userViewModel.loginUser()

                            if (usuarioLogueado != null) {
                                setUserName(context, usuarioLogueado.nombreUsuario)
                                setUserEmail(context, usuarioLogueado.correo)

                                setUserPhoto(context, usuarioLogueado.foto ?: "")

                                userViewModel.limpiarFormulario()
                                navController.navigate(Screen.Home.route) {
                                    popUpTo(Screen.Login.route) { inclusive = true }
                                }
                            } else {
                                Toast.makeText(context, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "Llena todos los campos", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Verde)
            ) {
                Text("Ingresar")
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = {
                navController.navigate("users")
            }) {
                Text("¿No tienes cuenta? Regístrate aquí", color = Verde)
            }
        }
    }
}