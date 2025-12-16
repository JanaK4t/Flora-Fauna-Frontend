package com.example.florafauna.data.repository

import android.util.Log
import com.example.florafauna.data.model.User
import com.example.florafauna.data.remote.ApiClient
import com.example.florafauna.data.remote.ApiService
import com.example.florafauna.data.model.LoginRequest


class UserRepository {


    private val apiService: ApiService = ApiClient.service

    suspend fun getAllUsers(): List<User> {
        return try {
            val response = apiService.getAllUsers()
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                Log.e("Repo", "Error: ${response.code()}")
                emptyList()
            }
        } catch (e: Exception) {
            Log.e("Repo", "Error de conexión: ${e.message}")
            emptyList()
        }
    }

    suspend fun createUser(user: User): Boolean {
        return try {
            val response = apiService.createUser(user)
            if (!response.isSuccessful) {
                Log.e("Repo", "Error createUser: ${response.code()} - ${response.errorBody()?.string()}")
            }
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("Repo", "Error al crear: ${e.message}")
            false
        }
    }

    suspend fun getUserById(idUser: Int): User? {
        return try {
            val response = apiService.getUserById(idUser)
            if (response.isSuccessful) {
                response.body()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun login(correo: String, contrasena: String): User? {
        return try {
            val request = LoginRequest(correo, contrasena)
            val response = apiService.login(request)

            if (response.isSuccessful) {
                response.body()
            } else {
                Log.e("LOGIN_ERROR", "Error API: ${response.code()} - ${response.errorBody()?.string()}")
                null
            }
        } catch (e: Exception) {
            Log.e("LOGIN_ERROR", "Excepción: ${e.message}")
            e.printStackTrace()
            null
        }
    }

    suspend fun subirFotoPerfil(correo: String, fotoBase64: String): Boolean {
        return try {
            val payload = mapOf(
                "correo" to correo,
                "foto" to fotoBase64
            )

            val response = apiService.updatePhoto(payload)

            if (!response.isSuccessful) {
                Log.e("Repo", "Error al subir foto: ${response.code()} - ${response.errorBody()?.string()}")
            }

            response.isSuccessful
        } catch (e: Exception) {
            Log.e("Repo", "Excepción subiendo foto: ${e.message}")
            false
        }
    }
}
