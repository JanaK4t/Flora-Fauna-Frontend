package com.example.florafauna.data.model

import com.google.gson.annotations.SerializedName



data class Articulo (
    @SerializedName("idArticulo")
    val idArticulo: Int?=null,

    @SerializedName("nombre")
    val nombre: String,

    @SerializedName("descripcion")
    val descripcion: String,

    @SerializedName("categoria")
    val categoria: Categoria,

    @SerializedName("imagenUri")
    val imagenUri: String
)

    enum class Categoria {
        FLORA,
        FAUNA
    }