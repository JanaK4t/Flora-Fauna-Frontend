package com.example.florafauna.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.florafauna.data.model.Articulo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.florafauna.data.model.Categoria
import com.example.florafauna.data.repository.ArticuloRepository

class ArticuloViewModel(private val repository: ArticuloRepository) : ViewModel() {

    private val _articulos = MutableStateFlow<List<Articulo>>(emptyList())
    val articulos = _articulos.asStateFlow()
    private val _articuloActual = MutableStateFlow<Articulo?>(null)
    val articuloActual = _articuloActual.asStateFlow()

    init {
        fetchArticulos()
    }

    fun fetchArticulos() {
        viewModelScope.launch {
            _articulos.value = repository.getAllArticulos()
        }
    }

    fun guardarArticulo(
        nombre: String,
        descripcion: String,
        categoria: Categoria,
        imagenUri: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val nuevoArticulo = Articulo(
                idArticulo = 0,
                nombre = nombre,
                descripcion = descripcion,
                categoria = categoria,
                imagenUri = ""
            )
            val exito = repository.createArticulo(nuevoArticulo)
            if (exito) onSuccess()
        }
    }

    fun cargarArticulo(idArticulo: Int) {
        viewModelScope.launch {
            _articuloActual.value = repository.getArticuloById(idArticulo)
        }
    }


}