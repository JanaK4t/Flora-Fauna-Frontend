package com.example.florafauna.ui.screens

import androidx.compose.foundation.layout.imePadding
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Checkbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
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
import com.example.florafauna.ui.theme.Blanco
import com.example.florafauna.ui.theme.Fondo
import com.example.florafauna.ui.theme.Rojo
import com.example.florafauna.ui.theme.Verde
import com.example.florafauna.viewmodel.UserViewModel
import android.widget.Toast
import kotlinx.coroutines.launch
import com.example.florafauna.data.session.setUserPhoto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScreen(navController: NavController) {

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

    val estado by userViewModel.estado.collectAsState()

    val seguridadContrasena = userViewModel.calcularSeguridadContrasena(estado.contrasena)
    val maxPasos = 4f
    val pasosCompletados = seguridadContrasena.toFloat()
    val targetProgress = pasosCompletados / maxPasos

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        label = "registro progreso"
    )

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    val items = listOf(Screen.Home, Screen.Flora, Screen.Fauna)
    var selectedItem by remember { mutableIntStateOf(-1) }

    Scaffold(
        containerColor = Fondo,
        topBar = { TopAppBar(title = { Text("Registro de Usuarios") }) },
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, screen ->
                    NavigationBarItem(
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index
                            navController.navigate(screen.route) { launchSingleTop = true }
                        },
                        label = {
                            Text(when (screen) {
                                Screen.Flora -> "Flora"
                                Screen.Fauna -> "Fauna"
                                else -> "Home"
                            })
                        },
                        icon = {
                            Icon(
                                imageVector = when (screen) {
                                    Screen.Home -> Icons.Default.Home
                                    Screen.Fauna -> Icons.Default.Pets
                                    else -> Icons.Default.Eco
                                },
                                contentDescription = screen.route
                            )
                        }
                    )
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState)
        ) {

            OutlinedTextField(
                value = estado.nombre,
                onValueChange = { userViewModel.onNombreChange(it) },
                label = { Text("Nombre") },
                isError = estado.error.nombre != null,
                supportingText = { estado.error.nombre?.let { Text(it, color = Rojo) } },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = estado.correo,
                onValueChange = { userViewModel.onCorreoChange(it) },
                label = { Text("Correo") },
                isError = estado.error.correo != null,
                supportingText = { estado.error.correo?.let { Text(it, color = Rojo) } },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            var claveVisible by remember { mutableStateOf(false) }

            OutlinedTextField(
                value = estado.contrasena,
                onValueChange = { userViewModel.onClaveChange(it) },
                label = { Text("Contraseña") },
                isError = estado.error.contrasena != null,
                supportingText = { estado.error.contrasena?.let { Text(it, color = Rojo) } },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (claveVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if (claveVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    val description = if (claveVisible) "Ocultar contraseña" else "Mostrar contraseña"
                    IconButton(onClick = { claveVisible = !claveVisible }) {
                        Icon(imageVector = image, contentDescription = description)
                    }
                }
            )

            Text(
                text = "- La contraseña debe tener al menos 8 caracteres.\n- La contraseña debe tener al menos una mayúscula\n- La contraseña debe tener al menos un número",
                style = TextStyle(color = Verde),
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = Verde,
                trackColor = Blanco,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = estado.aceptaTerminos,
                    onCheckedChange = { userViewModel.onAceptarTerminosChange(it) }
                )
                Text("Acepto los términos y condiciones")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (userViewModel.validarFormulario()) {
                        scope.launch {

                            val registroExitoso = userViewModel.createUser()

                            if (registroExitoso) {
                                setUserName(context, estado.nombre)
                                setUserEmail(context, estado.correo)
                                if (estado.foto.isNotEmpty()) {
                                    setUserPhoto(context, estado.foto)
                                }

                                userViewModel.limpiarFormulario()

                                navController.navigate(Screen.Profile.route) {
                                    popUpTo(Screen.Home.route)
                                }
                            } else {
                                Toast.makeText(context, "Error al registrar. Verifica los datos o la conexión.", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                },
                enabled = estado.aceptaTerminos,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Verde)
            ) {
                Text("Registrar")
            }
        }
    }
}