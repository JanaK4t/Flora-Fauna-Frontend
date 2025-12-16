package com.example.florafauna.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.POST
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.Part
import retrofit2.http.PUT
import retrofit2.http.DELETE
import com.example.florafauna.data.model.Articulo
import com.example.florafauna.data.model.User
import com.example.florafauna.data.model.LoginRequest

interface ApiService {

    @GET("/api/v1/usuarios")
    suspend fun getAllUsers(): Response<List<User>>

    @GET("/api/v1/usuarios/{idUser}")
    suspend fun getUserById(@Path("idUser") id: Int): Response<User>


    @POST("/api/v1/usuarios")
    suspend fun createUser(@Body user: User): Response<User>

    @Multipart
    @POST("/api/v1/usuarios")
    suspend fun partialUpdateUser(
        @Part("nombre") nombreUsuario: RequestBody,
        @Part("correo") correo: RequestBody,
        @Part("contrasena") contrasena: RequestBody,
        @Part foto: MultipartBody.Part
    ): Response<User>

    @PUT("/api/v1/usuarios/{idUser}")
    suspend fun updateUser(@Path("id") id: Int, @Body user: User): Response<User>

    @DELETE("/api/v1/usuarios/{idUser}")
    suspend fun deleteUser(@Path("id") id: Int): Response<Unit>

    @PUT("/api/v1/usuarios/update-photo")
    suspend fun updatePhoto(@Body payload: Map<String, String>): Response<User>

    //Articulos
    @GET("/api/v1/articulos")
    suspend fun getAllArticulos(): Response<List<Articulo>>

    @GET("/api/v1/articulos/{idArticulo}")
    suspend fun getArticuloById(@Path("idArticulo") id: Int): Response<Articulo>

    @POST("/api/v1/articulos")
    suspend fun createArticulo(@Body articulo: Articulo): Response<Articulo>


    @Multipart
    @POST("/api/v1/articulos")
    suspend fun partialUpdateArticulo(
        @Part("nombre") nombre: RequestBody,
        @Part("descripcion") descripcion: RequestBody,
        @Part("categoria") categoria: RequestBody,
        @Part imageUri: MultipartBody.Part
    ): Response<Articulo>

    @PUT("/api/v1/articulos/{idArticulo}")
    suspend fun updateArticulo(@Path("idArticulo") id: Int, @Body articulo: Articulo): Response<Articulo>

    @DELETE("/api/v1/articulos/{idArticulo}")
    suspend fun deleteArticulo(@Path("idArticulo") id: Int): Response<Unit>

    @PUT("/api/v1/articulos/update-photo")
    suspend fun updatePhotoArticulo(@Body payload: Map<String, String>): Response<Articulo>

    //Login

    @POST("/api/v1/usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<User>





}