package com.example.florafauna.data.model

import com.google.gson.annotations.SerializedName


data class User(
    @SerializedName("idUser")
    val idUser: Int?=null,


    @SerializedName("nombreUsuario")
    val nombreUsuario: String = "",
    @SerializedName("correo")
    val correo: String = "",
    @SerializedName("contrasena")
    val contrasena: String = "",

    @SerializedName("foto")

    val foto: String? = null
)
