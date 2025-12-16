package com.example.florafauna.navigation

sealed class Screen(val route: String) {

    object Home : Screen("home")

    object Profile : Screen("profile")

    object Alerce : Screen("alerce")

    object Araucaria : Screen("araucaria")

    object Copihue : Screen("copihue")

    object Guina : Screen("guina")

    object Pinguino : Screen("pinguino")

    object Pudu : Screen("pudu")

    object Flora : Screen("flora")

    object Fauna : Screen("fauna")

    object Articulo : Screen("articulo")

    object Login : Screen("login")








}
