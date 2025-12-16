package com.example.florafauna.data.model


data class UserState(
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val foto: String = "",
    val aceptaTerminos: Boolean = false,
    val error: UserError = UserError()
)
