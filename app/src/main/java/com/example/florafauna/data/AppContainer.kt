package com.example.florafauna.data


import com.example.florafauna.data.repository.UserRepository
import com.example.florafauna.data.repository.ArticuloRepository

class AppContainer {


    val userRepository: UserRepository by lazy {
        UserRepository()
    }

    val articuloRepository: ArticuloRepository by lazy {
        ArticuloRepository()
    }
}