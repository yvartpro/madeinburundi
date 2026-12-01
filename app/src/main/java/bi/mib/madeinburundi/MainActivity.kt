package bi.mib.madeinburundi

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import bi.mib.madeinburundi.di.initKoin
import bi.mib.madeinburundi.ui.app.nav.EcommerceApp
import bi.mib.madeinburundi.ui.theme.MadeInBurundiTheme
import org.koin.android.ext.koin.androidContext

class MainActivity : ComponentActivity() {
	@RequiresApi(Build.VERSION_CODES.N)
	override fun onCreate(savedInstanceState: Bundle?) {
		val splashScreen = installSplashScreen()
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			splashScreen.setOnExitAnimationListener { splashViewProvider ->
				splashViewProvider.view
					.animate()
					.alpha(0f)
					.setDuration(500)
					.withEndAction { splashViewProvider.remove() }
					.start()
			}
		}

		initKoin { androidContext(this@MainActivity) }
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
		setContent {
			MadeInBurundiTheme {
				EcommerceApp()
			}
		}
	}
}
