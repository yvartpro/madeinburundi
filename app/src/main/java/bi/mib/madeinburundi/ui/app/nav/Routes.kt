package bi.mib.vovota.madeinburundi.ui.app.nav

sealed class Routes(val route: String){
	data object Auth: Routes("auth")
	data object Home: Routes("home")
}