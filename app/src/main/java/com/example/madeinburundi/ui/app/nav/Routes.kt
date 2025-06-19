package com.example.vovota.ui.app.nav

sealed class Routes(val route: String){
	data object Auth: Routes("auth")
	data object Home: Routes("home")
}