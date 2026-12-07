package bi.mib.madeinburundi.ui.app.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bi.mib.madeinburundi.BuildConfig
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.ui.theme.MibShape
import bi.mib.madeinburundi.ui.theme.MibSpace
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

	Box(
		modifier = modifier
			.fillMaxSize()
			.background(MaterialTheme.colorScheme.background)
	) {
		Column(
			modifier = Modifier
				.fillMaxSize()
				.verticalScroll(rememberScrollState())
				.padding(horizontal = MibSpace.lg, vertical = 36.dp),
			verticalArrangement = Arrangement.Center,
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Box(
				modifier = Modifier.size(112.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
				contentAlignment = Alignment.Center
			) {
				Image(
					painter = painterResource(id = R.drawable.logo),
					contentDescription = "Made In Burundi",
					modifier = Modifier.size(84.dp), contentScale = ContentScale.Fit
				)
			}
			Spacer(Modifier.height(30.dp))
			Text("Achetez local,\nvivez mieux.", color = MaterialTheme.colorScheme.onBackground,
				style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold,
				textAlign = TextAlign.Center)
			Spacer(Modifier.height(MibSpace.sm))
			Text(
				text = "Découvrez les produits fabriqués au Burundi et soutenez les entreprises locales.",
				style = MaterialTheme.typography.bodyLarge,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
				textAlign = TextAlign.Center
			)

			val message = authState.error ?: authState.message
			if (!message.isNullOrBlank()) {
				Spacer(Modifier.height(MibSpace.md))
				Text(text = message,
					color = if (authState.error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
					style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
			}

			Spacer(Modifier.height(34.dp))
			Button(
				onClick = { signInLauncher.launch(googleSignInClient.signInIntent) },
				enabled = !authState.isLoading,
				modifier = Modifier.fillMaxWidth().height(56.dp),
				shape = MibShape.button,
				colors = androidx.compose.material3.ButtonDefaults.buttonColors(
					containerColor = Color.White, contentColor = Color(0xFF202124)
				),
				border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
			) {
				if (authState.isLoading) {
					CircularProgressIndicator(color = MaterialTheme.colorScheme.primary,
						modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
				} else {
					Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.ExtraBold,
						style = MaterialTheme.typography.titleMedium)
					Spacer(Modifier.size(MibSpace.sm))
					Text("Continuer avec Google", style = MaterialTheme.typography.titleSmall,
						fontWeight = FontWeight.SemiBold)
				}
			}
			Spacer(Modifier.height(MibSpace.sm))
			TextButton(onClick = onBackClick) {
				Text("Retour à l'accueil", color = MaterialTheme.colorScheme.onSurfaceVariant)
			}
			Spacer(Modifier.height(40.dp))
			Text("Made in Burundi · Produits locaux", style = MaterialTheme.typography.labelSmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant)
		}
	}
}
