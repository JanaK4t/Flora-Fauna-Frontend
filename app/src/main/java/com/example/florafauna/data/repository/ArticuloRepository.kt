package com.example.florafauna.data.repository

import android.util.Log
import com.example.florafauna.data.model.Articulo
import com.example.florafauna.data.remote.ApiClient

class ArticuloRepository {

    private val api = ApiClient.service

    suspend fun getAllArticulos(): List<Articulo> {
        return try {
            val response = api.getAllArticulos()
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                Log.e("Repo", "Error API: ${response.code()}")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("Repo", "Error Conexión: ${e.message}")
            emptyList()
        }
    }

    suspend fun createArticulo(articulo: Articulo): Boolean {
        return try {
            val response = api.createArticulo(articulo)
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("Repo", "Error al crear: ${e.message}")
            false
        }
    }

    suspend fun getArticuloById(id: Int): Articulo? {
        return try {
            val response = api.getArticuloById(id)
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}