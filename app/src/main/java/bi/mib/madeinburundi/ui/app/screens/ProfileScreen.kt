package bi.mib.madeinburundi.ui.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.data.ProfileUpdateRequest
import bi.mib.madeinburundi.ui.app.components.ProfileTextField
import bi.mib.madeinburundi.ui.viewmodel.AuthViewModel
import coil.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel

@Composable
fun ProfileScreen(
	onLogout: () -> Unit,
	onLoginNeeded: () -> Unit
) {
	val authViewModel: AuthViewModel = koinViewModel()
	val profile by authViewModel.currentUser.collectAsState()
	val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
	val state by authViewModel.profileState.collectAsState()

	var isEditMode by remember { mutableStateOf(false) }
	var firstName by remember { mutableStateOf("") }
	var lastName by remember { mutableStateOf("") }
	var phoneNumber by remember { mutableStateOf("") }
	var clientType by remember { mutableStateOf("INDIVIDUAL") }
	var businessName by remember { mutableStateOf("") }
	var businessRegistration by remember { mutableStateOf("") }
	var taxNumber by remember { mutableStateOf("") }

	LaunchedEffect(isLoggedIn) {
		if (isLoggedIn) authViewModel.fetchProfile()
	}

	LaunchedEffect(profile) {
		profile?.let {
			firstName = it.user.firstName
			lastName = it.user.lastName
			phoneNumber = it.user.phoneNumber
			clientType = it.clientType
			businessName = it.businessName
			businessRegistration = it.businessRegistration
			taxNumber = it.taxNumber
		}
	}

	if (!isLoggedIn) {
		Column(
			modifier = Modifier.fillMaxSize().padding(24.dp),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
		) {
			Text("Connectez-vous pour voir votre profil.", style = MaterialTheme.typography.bodyLarge)
			Spacer(Modifier.height(16.dp))
			Button(onClick = onLoginNeeded, modifier = Modifier.fillMaxWidth()) {
				Text("Se connecter")
			}
		}
		return
	}

	Column(
		modifier = Modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState())
			.padding(16.dp),
		horizontalAlignment = Alignment.CenterHorizontally
	) {
		val picture = profile?.user?.profilePicture
		AsyncImage(
			model = picture?.takeIf { it.isNotBlank() } ?: R.drawable.person,
			contentDescription = "Photo de profil",
			contentScale = ContentScale.Crop,
			placeholder = painterResource(R.drawable.person),
			error = painterResource(R.drawable.person),
			modifier = Modifier
				.size(120.dp)
				.clip(CircleShape)
				.background(MaterialTheme.colorScheme.surfaceVariant)
		)
		Spacer(Modifier.height(16.dp))
		Text(
			text = "${profile?.user?.firstName.orEmpty()} ${profile?.user?.lastName.orEmpty()}".trim(),
			style = MaterialTheme.typography.titleLarge,
			fontWeight = FontWeight.Bold
		)
		Text(text = profile?.user?.email.orEmpty(), style = MaterialTheme.typography.bodyMedium)

		state.error?.let {
			Spacer(Modifier.height(8.dp))
			Text(text = it, color = MaterialTheme.colorScheme.error)
		}
		if (state.isLoading) {
			Spacer(Modifier.height(8.dp))
			CircularProgressIndicator(modifier = Modifier.size(24.dp))
		}

		Spacer(Modifier.height(16.dp))
		if (isEditMode) {
			ProfileTextField(
				value = firstName,
				onValueChange = { firstName = it },
				label = "Prénom",
				leadingIconVector = Icons.Filled.Person,
				keyboardType = KeyboardType.Text,
				imeAction = ImeAction.Next
			)
			ProfileTextField(
				value = lastName,
				onValueChange = { lastName = it },
				label = "Nom",
				leadingIconVector = Icons.Filled.Person,
				keyboardType = KeyboardType.Text,
				imeAction = ImeAction.Next
			)
			ProfileTextField(
				value = phoneNumber,
				onValueChange = { phoneNumber = it },
				label = "Numéro de téléphone",
				leadingIconVector = Icons.Filled.Phone,
				keyboardType = KeyboardType.Phone,
				imeAction = ImeAction.Next
			)
			ProfileTextField(
				value = clientType,
				onValueChange = { clientType = it },
				label = "Type de client (INDIVIDUAL / BUSINESS)",
				leadingIconVector = Icons.Filled.Person,
				keyboardType = KeyboardType.Text,
				imeAction = ImeAction.Next
			)
			ProfileTextField(
				value = businessName,
				onValueChange = { businessName = it },
				label = "Nom de l'entreprise",
				leadingIconVector = Icons.Filled.Person,
				keyboardType = KeyboardType.Text,
				imeAction = ImeAction.Next
			)
			ProfileTextField(
				value = businessRegistration,
				onValueChange = { businessRegistration = it },
				label = "Numéro d'enregistrement",
				leadingIconVector = Icons.Filled.Person,
				keyboardType = KeyboardType.Text,
				imeAction = ImeAction.Next
			)
			ProfileTextField(
				value = taxNumber,
				onValueChange = { taxNumber = it },
				label = "Numéro fiscal",
				leadingIconVector = Icons.Filled.Person,
				keyboardType = KeyboardType.Text,
				imeAction = ImeAction.Done
			)
			Spacer(Modifier.height(16.dp))
			Button(
				onClick = {
					authViewModel.updateProfile(
						ProfileUpdateRequest(
							phoneNumber = phoneNumber.trim(),
							firstName = firstName.trim(),
							lastName = lastName.trim(),
							clientType = clientType.trim().ifBlank { "INDIVIDUAL" },
							businessName = businessName.trim(),
							businessRegistration = businessRegistration.trim(),
							taxNumber = taxNumber.trim()
						)
					)
					isEditMode = false
				},
				modifier = Modifier.fillMaxWidth()
			) {
				Text("Enregistrer")
			}
			OutlinedButton(
				onClick = { isEditMode = false },
				modifier = Modifier.fillMaxWidth()
			) {
				Text("Annuler")
			}
		} else {
			ProfileInfoItem(
				label = "Numéro de téléphone",
				value = profile?.user?.phoneNumber.orEmpty().ifBlank { "-" },
				icon = Icons.Filled.Phone
			)
			ProfileInfoItem(label = "Email", value = profile?.user?.email.orEmpty(), icon = Icons.Filled.Email)
			ProfileInfoItem(label = "Type de client", value = profile?.clientType.orEmpty(), icon = Icons.Filled.Person)
			if (profile?.businessName?.isNotBlank() == true) {
				ProfileInfoItem(label = "Entreprise", value = profile!!.businessName, icon = Icons.Filled.Person)
			}
			if (profile?.taxNumber?.isNotBlank() == true) {
				ProfileInfoItem(label = "Numéro fiscal", value = profile!!.taxNumber, icon = Icons.Filled.Person)
			}
			Spacer(Modifier.height(16.dp))
			Button(onClick = { isEditMode = true }, modifier = Modifier.fillMaxWidth()) {
				Text("Modifier le profil")
			}
		}
		Spacer(Modifier.height(24.dp))
		OutlinedButton(onClick = {
			authViewModel.logout()
			onLogout()
		}, modifier = Modifier.fillMaxWidth()) {
			Text("Se déconnecter")
		}
	}
}

@Composable
fun ProfileInfoItem(
	label: String,
	value: String,
	icon: ImageVector,
	modifier: Modifier = Modifier
) {
	Row(
		modifier = modifier.fillMaxWidth().padding(vertical = 12.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		 androidx.compose.material3.Icon(
			imageVector = icon,
			contentDescription = label,
			modifier = Modifier.size(28.dp),
			tint = MaterialTheme.colorScheme.primary
		)
		Spacer(modifier = Modifier.size(16.dp))
		Column {
			Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
			Text(
				text = value,
				style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
				fontWeight = FontWeight.SemiBold,
				color = MaterialTheme.colorScheme.onSurface
			)
		}
	}
	HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
}
