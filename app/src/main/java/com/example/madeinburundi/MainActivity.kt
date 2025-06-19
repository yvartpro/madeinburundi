package com.example.madeinburundi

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
import com.example.madeinburundi.ui.app.nav.EcommerceApp
import com.example.madeinburundi.ui.theme.MadeInBurundiTheme

class MainActivity : ComponentActivity() {
	@RequiresApi(Build.VERSION_CODES.N)
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()
		setContent {
			MadeInBurundiTheme {
				Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//					AuthScreen(modifier = Modifier.padding(innerPadding))
					//EcommerceApp(modifier = Modifier.padding(innerPadding))
					EcommerceApp(modifier = Modifier.padding(innerPadding))
				}
			}
		}
	}
}


