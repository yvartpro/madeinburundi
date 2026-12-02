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
		Box(
			modifier = Modifier
				.align(Alignment.TopEnd)
				.padding(end = 24.dp, top = 24.dp)
				.size(140.dp)
				.background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
		)
		Box(
			modifier = Modifier
				.align(Alignment.BottomStart)
				.padding(start = 16.dp, bottom = 16.dp)
				.size(96.dp)
				.background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), CircleShape)
		)

		Column(
			modifier = Modifier
				.fillMaxSize()
				.verticalScroll(rememberScrollState())
				.padding(MibSpace.lg),
			verticalArrangement = Arrangement.Center,
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Surface(
				modifier = Modifier.fillMaxWidth(),
				shape = MibShape.cardLarge,
				color = MaterialTheme.colorScheme.surface,
				border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
			) {
				Column(
					modifier = Modifier.padding(MibSpace.lg),
					horizontalAlignment = Alignment.CenterHorizontally
				) {
					Box(
						modifier = Modifier
							.size(104.dp)
							.clip(CircleShape)
							.background(MaterialTheme.colorScheme.primaryContainer),
						contentAlignment = Alignment.Center
					) {
						Image(
							painter = painterResource(id = R.drawable.logo),
							contentDescription = "Made In Burundi",
							modifier = Modifier.size(76.dp),
							contentScale = ContentScale.Fit
						)
					}
					Spacer(Modifier.height(MibSpace.lg))
					Text(
						text = "Bienvenue sur\nMade In Burundi",
						color = MaterialTheme.colorScheme.onSurface,
						style = MaterialTheme.typography.headlineSmall,
						fontWeight = FontWeight.ExtraBold,
						textAlign = TextAlign.Center
					)
					Spacer(Modifier.height(MibSpace.sm))
					Text(
						text = "Connectez-vous avec votre compte Google pour acheter les produits fabriqués au Burundi.",
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						textAlign = TextAlign.Center
					)

					val message = authState.error ?: authState.message
					if (!message.isNullOrBlank()) {
						Spacer(Modifier.height(MibSpace.md))
						Text(
							text = message,
							color = if (authState.error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
							style = MaterialTheme.typography.bodySmall,
							textAlign = TextAlign.Center
						)
					}

					Spacer(Modifier.height(MibSpace.lg))
					Button(
						onClick = { signInLauncher.launch(googleSignInClient.signInIntent) },
						enabled = !authState.isLoading,
						modifier = Modifier
							.fillMaxWidth()
							.height(54.dp),
						shape = MibShape.pill
					) {
						if (authState.isLoading) {
							CircularProgressIndicator(
								color = MaterialTheme.colorScheme.onPrimary,
								modifier = Modifier.size(20.dp),
								strokeWidth = 2.dp
							)
						} else {
							Text(
								"Se connecter avec Google",
								style = MaterialTheme.typography.titleSmall,
								fontWeight = FontWeight.Bold
							)
						}
					}
					Spacer(Modifier.height(MibSpace.sm))
					TextButton(onClick = onBackClick) {
						Text("Retour à l'accueil", color = MaterialTheme.colorScheme.onSurfaceVariant)
					}
				}
			}
			Spacer(Modifier.height(MibSpace.lg))
			Text(
				text = "Made in Burundi · Produits locaux",
				style = MaterialTheme.typography.labelSmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant
			)
		}
	}
}
