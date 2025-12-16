package com.example.florafauna.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.florafauna.data.repository.ArticuloRepository

class ArticuloViewModelFactory(
    private val repository: ArticuloRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ArticuloViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")
            return ArticuloViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}