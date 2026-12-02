package bi.mib.madeinburundi

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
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
		// The app always uses the light brand theme, so force dark system-bar icons
		// regardless of the device's dark-mode setting, and keep both bars transparent
		// so they take on the app background for a uniform, edge-to-edge look.
		enableEdgeToEdge(
			statusBarStyle = SystemBarStyle.light(
				Color.TRANSPARENT,
				Color.TRANSPARENT
			),
			navigationBarStyle = SystemBarStyle.light(
				Color.TRANSPARENT,
				Color.argb(0x66, 0x00, 0x00, 0x00)
			)
		)
		setContent {
			MadeInBurundiTheme {
				EcommerceApp()
			}
		}
	}
}
