package bi.mib.madeinburundi

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import org.koin.android.ext.koin.androidContext
import bi.mib.madeinburundi.data.TokenStorage
import bi.mib.madeinburundi.di.initKoin
import bi.mib.madeinburundi.ui.app.nav.EcommerceApp
import bi.mib.madeinburundi.ui.theme.MadeInBurundiTheme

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
					.withEndAction {
						splashViewProvider.remove()
					}
					.start()
			}
		}
		TokenStorage.init(applicationContext)
		initKoin { androidContext(this@MainActivity) }
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
		setContent {
			MadeInBurundiTheme {
				Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
					EcommerceApp(modifier = Modifier.padding(innerPadding))
				}
			}
		}
	}
}


