package com.example.florafauna.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.florafauna.data.model.User
import com.example.florafauna.data.model.UserError
import com.example.florafauna.data.model.UserState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

import kotlinx.coroutines.launch
import android.util.Log
import com.example.florafauna.data.repository.UserRepository
import kotlinx.coroutines.flow.asStateFlow


class UserViewModel(private val repository: UserRepository) : ViewModel() {

    private val _estado = MutableStateFlow(UserState())
    val estado: StateFlow<UserState> = _estado.asStateFlow()

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users = _users.asStateFlow()

    init {
        cargarUsuarios()
    }

    fun cargarUsuarios() {
        viewModelScope.launch {
            val lista = repository.getAllUsers()
            _users.value = lista
        }
    }
    fun onNombreChange(valor: String) {
        _estado.update { it.copy(nombre = valor, error = it.error.copy(nombre = null)) }
    }

    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, error = it.error.copy(correo = null)) }
    }

    fun onClaveChange(valor: String) {
        _estado.update { it.copy(contrasena = valor, error = it.error.copy(contrasena = null)) }
    }

    fun onAceptarTerminosChange(valor: Boolean) {
        _estado.update { it.copy(aceptaTerminos = valor) }
    }

    fun validarFormulario(): Boolean {
        val e = _estado.value

        val contrasenaError: String? = when {
            e.contrasena.length < 8 -> "Debe tener al menos 8 caracteres"
            !e.contrasena.contains(Regex("[A-Z]")) -> "Debe incluir al menos una mayúscula"
            !e.contrasena.contains(Regex("[a-z]")) -> "Debe incluir al menos una minúscula"
            !e.contrasena.contains(Regex("[0-9]")) -> "Debe incluir al menos un número"
            else -> null
        }

        val error = UserError(
            nombre = if (e.nombre.isBlank()) "Campo obligatorio" else null,
            correo = if (!Patterns.EMAIL_ADDRESS.matcher(e.correo)
                    .matches()
            ) "Correo inválido" else null,
            contrasena = contrasenaError
        )

        _estado.update { it.copy(error = error) }

        return listOf(error.nombre, error.correo, error.contrasena).all { it == null }
    }

    fun limpiarFormulario() {
        _estado.value = UserState()
    }

    fun calcularSeguridadContrasena(contrasena: String): Int {
        var puntos = 0
        if (contrasena.length >= 8) puntos++
        if (contrasena.contains(Regex("[A-Z]"))) puntos++
        if (contrasena.contains(Regex("[a-z]"))) puntos++
        if (contrasena.contains(Regex("[0-9]"))) puntos++
        return puntos
    }

    fun obtenerEstadoRequisitos(contrasena: String): Map<String, Boolean> {
        return mapOf(
            "Debe tener al menos 8 caracteres" to (contrasena.length >= 8),
            "Debe incluir una mayúscula" to contrasena.contains(Regex("[A-Z]")),
            "Debe incluir una minúscula" to contrasena.contains(Regex("[a-z]")),
            "Debe incluir un número" to contrasena.contains(Regex("[0-9]"))
        )
    }

    suspend fun createUser(): Boolean {
        return try {
            val user = User(
                idUser = null,
                nombreUsuario = _estado.value.nombre.trim(),
                correo = _estado.value.correo.trim(),
                contrasena = _estado.value.contrasena.trim(),
                foto = ""
            )

            val exito = repository.createUser(user)

            if (exito) {
                Log.d("API", "Usuario registrado exitosamente")
                cargarUsuarios()
                true
            } else {
                Log.e("API", "El servidor rechazó el registro")
                false
            }

        } catch (e: Exception) {
            Log.e("API", "Error de conexión o cancelación: ${e.message}")
            false
        }
    }


    suspend fun loginUser(): User? {
        return try {
            val usuarioRecibido = repository.login(
                correo = _estado.value.correo.trim(),
                contrasena = _estado.value.contrasena.trim()
            )
            usuarioRecibido
        } catch (e: Exception) {
            null
        }
    }


    suspend fun actualizarFotoPerfil(correo: String, fotoBase64: String): Boolean {
        return repository.subirFotoPerfil(correo, fotoBase64)
    }



}