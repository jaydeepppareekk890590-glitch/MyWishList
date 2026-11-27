package com.example.mywishlist

sealed class Screen(val route : String) {
    object HomeScreen : Screen("home_screen")
    object addScreen : Screen ("add_screen")
}
