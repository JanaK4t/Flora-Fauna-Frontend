package com.example.florafauna.data.session

import android.content.Context

private const val PREF_NAME = "user_session"
private const val KEY_USER_NAME = "user_name"
private const val KEY_USER_EMAIL = "user_email"
private const val KEY_USER_PHOTO = "user_photo"



fun setUserName(context: Context, name: String) {
    val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    with(sharedPref.edit()) {
        putString(KEY_USER_NAME, name)
        apply()
    }
}

fun getUserName(context: Context): String? {
    val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    return sharedPref.getString(KEY_USER_NAME, null)
}



fun setUserEmail(context: Context, email: String) {
    val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    with(sharedPref.edit()) {
        putString(KEY_USER_EMAIL, email)
        apply()
    }
}

fun getUserEmail(context: Context): String? {
    val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    return sharedPref.getString(KEY_USER_EMAIL, null)
}



fun setUserPhoto(context: Context, photoUri: String) {
    val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    with(sharedPref.edit()) {
        putString(KEY_USER_PHOTO, photoUri)
        apply()
    }
}

fun getUserPhoto(context: Context): String? {
    val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    return sharedPref.getString(KEY_USER_PHOTO, null)
}



fun clearSession(context: Context) {
    val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    with(sharedPref.edit()) {
        clear()
        apply()
    }
}