package com.example.florafauna.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow



class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val _foto = MutableStateFlow<Uri?>(null)
    val foto: StateFlow<Uri?> = _foto

    private val appCtx = application


    fun setFotoUri(uri: Uri) {
        _foto.value = uri
    }
}
