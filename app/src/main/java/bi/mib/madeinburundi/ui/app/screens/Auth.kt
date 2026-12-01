package bi.mib.madeinburundi.ui.app.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bi.mib.madeinburundi.BuildConfig
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.ui.theme.GreenMIB
import bi.mib.madeinburundi.ui.viewmodel.AuthViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import org.koin.androidx.compose.koinViewModel

@Composable
fun AuthScreen(
	modifier: Modifier = Modifier,
	onBackClick: () -> Unit,
	onLogin: () -> Unit
) {
	val context = LocalContext.current
	val authViewModel: AuthViewModel = koinViewModel()
	val authState by authViewModel.authState.collectAsState()

	val googleSignInClient: GoogleSignInClient = remember(context) {
		val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
			.requestIdToken(BuildConfig.GOOGLE_CLIENT_ID)
			.requestEmail()
			.build()
		GoogleSignIn.getClient(context, options)
	}

	val signInLauncher = rememberLauncherForActivityResult(
		ActivityResultContracts.StartActivityForResult()
	) { result ->
		if (result.resultCode == Activity.RESULT_OK) {
			try {
				val account = GoogleSignIn.getSignedInAccountFromIntent(result.data)
					.getResult(ApiException::class.java)
				val idToken = account.idToken
				if (idToken.isNullOrBlank()) {
					authViewModel.showAuthError("Impossible d'obtenir le jeton Google.")
				} else {
					authViewModel.googleLogin(idToken)
				}
			} catch (e: ApiException) {
				authViewModel.showAuthError(e.message ?: "Échec de la connexion Google.")
			}
		}
	}

	LaunchedEffect(authState.data?.token) {
		if (!authState.data?.token.isNullOrBlank()) onLogin()
	}

	Column(
		modifier = modifier
			.fillMaxSize()
			.background(Color.White)
			.padding(24.dp),
		verticalArrangement = Arrangement.Center,
		horizontalAlignment = Alignment.CenterHorizontally
	) {
		Image(
			painter = painterResource(id = R.drawable.logo),
			contentDescription = "Made In Burundi",
			modifier = Modifier.size(96.dp),
			contentScale = ContentScale.Fit
		)
		Spacer(modifier = Modifier.height(16.dp))
		Text(
			text = "Bienvenue sur Made In Burundi",
			color = GreenMIB,
			fontSize = 20.sp
		)
		Spacer(modifier = Modifier.height(8.dp))
		Text(
			text = "Connectez-vous avec votre compte Google pour acheter les produits fabriqués au Burundi.",
			style = MaterialTheme.typography.bodyMedium,
			textAlign = TextAlign.Center
		)

		val message = authState.error ?: authState.message
		if (!message.isNullOrBlank()) {
			Spacer(modifier = Modifier.height(12.dp))
			Text(
				text = message,
				color = if (authState.error != null) MaterialTheme.colorScheme.error else GreenMIB,
				textAlign = TextAlign.Center
			)
		}

		Spacer(modifier = Modifier.height(24.dp))
		Button(
			onClick = { signInLauncher.launch(googleSignInClient.signInIntent) },
			enabled = !authState.isLoading,
			modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
		) {
			if (authState.isLoading) {
				CircularProgressIndicator(
					color = Color.White,
					modifier = Modifier.size(20.dp),
					strokeWidth = 2.dp
				)
			} else {
				Text("Se connecter avec Google")
			}
		}
		Spacer(modifier = Modifier.height(8.dp))
		Button(onClick = onBackClick) {
			Text("Retour à l'accueil")
		}
	}
}
