package bi.mib.madeinburundi.ui.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.data.ProfileUpdateRequest
import bi.mib.madeinburundi.data.AddressRequest
import bi.mib.madeinburundi.ui.app.components.ProfileTextField
import bi.mib.madeinburundi.ui.theme.MibShape
import bi.mib.madeinburundi.ui.theme.MibSpace
import bi.mib.madeinburundi.ui.viewmodel.AuthViewModel
import bi.mib.madeinburundi.ui.viewmodel.AddressViewModel
import coil.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel

@Composable
@OptIn(ExperimentalMaterial3Api::class)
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

	LaunchedEffect(profile, isEditMode) {
		if (!isEditMode) profile?.let {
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
		Box(
			modifier = Modifier
				.fillMaxSize()
				.padding(MibSpace.lg),
			contentAlignment = Alignment.Center
		) {
			Surface(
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
							.size(84.dp)
							.background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
						contentAlignment = Alignment.Center
					) {
						Icon(
							imageVector = Icons.Filled.Person,
							contentDescription = null,
							tint = MaterialTheme.colorScheme.primary,
							modifier = Modifier.size(42.dp)
						)
					}
					Spacer(Modifier.height(MibSpace.md))
					Text(
						text = "Votre profil vous attend",
						style = MaterialTheme.typography.titleLarge,
						fontWeight = FontWeight.Bold,
						color = MaterialTheme.colorScheme.onSurface,
						textAlign = TextAlign.Center
					)
					Spacer(Modifier.height(6.dp))
					Text(
						text = "Connectez-vous pour suivre vos commandes et gérer vos informations.",
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						textAlign = TextAlign.Center
					)
					Spacer(Modifier.height(MibSpace.lg))
					Button(
						onClick = onLoginNeeded,
						modifier = Modifier
							.fillMaxWidth()
							.height(52.dp),
						shape = MibShape.button
					) {
						Text("Se connecter", fontWeight = FontWeight.Bold)
					}
				}
			}
		}
		return
	}

	Column(
		modifier = Modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState())
			.padding(horizontal = MibSpace.lg, vertical = MibSpace.md)
	) {
		ProfileHeader(
			firstName = profile?.user?.firstName.orEmpty(),
			lastName = profile?.user?.lastName.orEmpty(),
			email = profile?.user?.email.orEmpty(),
			picture = profile?.user?.profilePicture,
			clientType = profile?.clientType.orEmpty()
		)

		state.error?.let {
			Spacer(Modifier.height(MibSpace.md))
			Surface(
				modifier = Modifier.fillMaxWidth(),
				shape = MibShape.card,
				color = MaterialTheme.colorScheme.errorContainer
			) {
				Text(
					text = it,
					color = MaterialTheme.colorScheme.onErrorContainer,
					style = MaterialTheme.typography.bodySmall,
					modifier = Modifier.padding(MibSpace.md)
				)
			}
		}
		Spacer(Modifier.height(MibSpace.lg))

		if (isEditMode) {
			ModalBottomSheet(
				onDismissRequest = { isEditMode = false },
				sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
				containerColor = MaterialTheme.colorScheme.surface,
				contentColor = MaterialTheme.colorScheme.onSurface,
				tonalElevation = 0.dp
			) {
			Column(
				modifier = Modifier.fillMaxWidth().imePadding()
					.verticalScroll(rememberScrollState())
					.padding(horizontal = MibSpace.lg)
			) {
			Text(
				text = "Modifier mes informations",
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.Bold,
				color = MaterialTheme.colorScheme.onBackground
			)
			Spacer(Modifier.height(MibSpace.sm))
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
			Spacer(Modifier.height(MibSpace.md))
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
						),
						onSuccess = { isEditMode = false }
					)
				},
				enabled = !state.isLoading,
				modifier = Modifier
					.fillMaxWidth()
					.height(52.dp),
				shape = MibShape.button
			) {
				Text(if (state.isLoading) "Enregistrement…" else "Enregistrer", fontWeight = FontWeight.Bold)
			}
			Spacer(Modifier.height(MibSpace.sm))
			OutlinedButton(
				onClick = { isEditMode = false },
				modifier = Modifier
					.fillMaxWidth()
					.height(52.dp),
				shape = MibShape.button
			) {
				Text("Annuler")
			}
			Spacer(Modifier.height(MibSpace.lg))
			}
			}
		} else {
			Surface(
				modifier = Modifier.fillMaxWidth(),
				shape = MibShape.cardLarge,
				color = MaterialTheme.colorScheme.surface,
				border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
			) {
				Column(modifier = Modifier.padding(horizontal = MibSpace.md, vertical = MibSpace.xs)) {
					ProfileInfoItem(
						label = "Numéro de téléphone",
						value = profile?.user?.phoneNumber.orEmpty().ifBlank { "-" },
						icon = Icons.Filled.Phone
					)
					ProfileInfoItem(
						label = "Email",
						value = profile?.user?.email.orEmpty(),
						icon = Icons.Filled.Email
					)
					ProfileInfoItem(
						label = "Type de client",
						value = profile?.clientType.orEmpty(),
						icon = Icons.Filled.Person
					)
					if (profile?.businessName?.isNotBlank() == true) {
						ProfileInfoItem(
							label = "Entreprise",
							value = profile!!.businessName,
							icon = Icons.Filled.Person
						)
					}
					if (profile?.taxNumber?.isNotBlank() == true) {
						ProfileInfoItem(
							label = "Numéro fiscal",
							value = profile!!.taxNumber,
							icon = Icons.Filled.Person
						)
					}
				}
			}
			Spacer(Modifier.height(MibSpace.md))
			Button(
				onClick = { isEditMode = true },
				modifier = Modifier
					.fillMaxWidth()
					.height(52.dp),
				shape = MibShape.button
			) {
				Text("Modifier le profil", fontWeight = FontWeight.Bold)
			}
		}

		Spacer(Modifier.height(MibSpace.md))
		ProfileAddresses(
			recipientName = listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" "),
			phoneNumber = phoneNumber
		)

		Spacer(Modifier.height(MibSpace.lg))
		OutlinedButton(
			onClick = {
				authViewModel.logout()
				onLogout()
			},
			modifier = Modifier
				.fillMaxWidth()
				.height(52.dp),
			shape = MibShape.button,
			border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
		) {
			Text("Se déconnecter", color = MaterialTheme.colorScheme.error)
		}
		Spacer(Modifier.height(MibSpace.lg))
	}
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun ProfileAddresses(recipientName: String, phoneNumber: String) {
	val addressViewModel: AddressViewModel = koinViewModel()
	val addressState by addressViewModel.addressesState.collectAsState()
	val createState by addressViewModel.createState.collectAsState()
	var showForm by remember { mutableStateOf(false) }
	var label by remember { mutableStateOf("") }
	var addressRecipient by remember { mutableStateOf(recipientName) }
	var addressPhone by remember { mutableStateOf(phoneNumber) }
	var province by remember { mutableStateOf("") }
	var commune by remember { mutableStateOf("") }
	var zone by remember { mutableStateOf("") }
	var colline by remember { mutableStateOf("") }
	var details by remember { mutableStateOf("") }
	val focusManager = LocalFocusManager.current
	val nextKeyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
	val nextKeyboardActions = androidx.compose.foundation.text.KeyboardActions(
		onNext = { focusManager.moveFocus(FocusDirection.Down) }
	)
	val addressFieldColors = OutlinedTextFieldDefaults.colors(
		focusedTextColor = MaterialTheme.colorScheme.onSurface,
		unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
		focusedContainerColor = MaterialTheme.colorScheme.surface,
		unfocusedContainerColor = MaterialTheme.colorScheme.surface,
		focusedLabelColor = MaterialTheme.colorScheme.primary,
		unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
		focusedBorderColor = MaterialTheme.colorScheme.primary,
		unfocusedBorderColor = MaterialTheme.colorScheme.outline,
		cursorColor = MaterialTheme.colorScheme.primary
	)

	LaunchedEffect(Unit) { addressViewModel.loadAddresses() }

	Row(
		modifier = Modifier.fillMaxWidth(),
		verticalAlignment = Alignment.CenterVertically
	) {
		Column(modifier = Modifier.weight(1f)) {
			Text("Mes adresses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
			Text("Enregistrez vos lieux de livraison", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
		}
		OutlinedButton(
			onClick = {
				addressRecipient = recipientName
				addressPhone = phoneNumber
				showForm = true
			},
			shape = MibShape.button
		) {
			Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
			Text("Ajouter")
		}
	}
	Spacer(Modifier.height(MibSpace.sm))

	addressState.error?.let { message ->
		Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
	}
	createState.error?.let { message ->
		Spacer(Modifier.height(MibSpace.xs))
		Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
	}
	addressState.data.orEmpty().forEach { address ->
		Surface(
			modifier = Modifier.fillMaxWidth().padding(bottom = MibSpace.sm),
			shape = MibShape.card,
			color = MaterialTheme.colorScheme.surface,
			border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
		) {
			Row(modifier = Modifier.padding(MibSpace.md), verticalAlignment = Alignment.Top) {
				Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
				Spacer(Modifier.size(MibSpace.sm))
				Column {
					Text(address.label.ifBlank { "Adresse" }, fontWeight = FontWeight.Bold)
					Text(
						listOf(address.province, address.commune, address.zone, address.colline, address.details)
							.filter { it.isNotBlank() }.joinToString(", "),
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
				}
			}
		}
	}
	if (addressState.isLoading && addressState.data == null) {
		Text(
			"Chargement des adresses…",
			style = MaterialTheme.typography.bodySmall,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)
	}
	if (showForm) {
		ModalBottomSheet(
			onDismissRequest = { showForm = false },
			sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
			containerColor = MaterialTheme.colorScheme.surface,
			contentColor = MaterialTheme.colorScheme.onSurface,
			tonalElevation = 0.dp
		) {
			Column(
				modifier = Modifier.fillMaxWidth().imePadding()
					.verticalScroll(rememberScrollState())
					.padding(horizontal = MibSpace.lg)
			) {
				Text("Nouvelle adresse", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
				Spacer(Modifier.height(MibSpace.sm))
				OutlinedTextField(
					value = label, onValueChange = { label = it },
					modifier = Modifier.fillMaxWidth(), label = { Text("Nom, par ex. Maison") },
					shape = MibShape.card, singleLine = true,
					keyboardOptions = nextKeyboardOptions, keyboardActions = nextKeyboardActions,
					colors = addressFieldColors
				)
				Spacer(Modifier.height(MibSpace.xs))
				OutlinedTextField(
					value = addressRecipient, onValueChange = { addressRecipient = it },
					modifier = Modifier.fillMaxWidth(), label = { Text("Nom du destinataire") },
					shape = MibShape.card, singleLine = true,
					keyboardOptions = nextKeyboardOptions, keyboardActions = nextKeyboardActions,
					colors = addressFieldColors
				)
				Spacer(Modifier.height(MibSpace.xs))
				OutlinedTextField(
					value = addressPhone, onValueChange = { addressPhone = it },
					modifier = Modifier.fillMaxWidth(), label = { Text("Téléphone de contact") },
					shape = MibShape.card, singleLine = true,
					keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
					keyboardActions = nextKeyboardActions, colors = addressFieldColors
				)
				Spacer(Modifier.height(MibSpace.xs))
				OutlinedTextField(
					value = province, onValueChange = { province = it }, modifier = Modifier.fillMaxWidth(),
					label = { Text("Province") }, shape = MibShape.card, singleLine = true,
					keyboardOptions = nextKeyboardOptions, keyboardActions = nextKeyboardActions,
					colors = addressFieldColors
				)
				Spacer(Modifier.height(MibSpace.xs))
				OutlinedTextField(
					value = commune, onValueChange = { commune = it }, modifier = Modifier.fillMaxWidth(),
					label = { Text("Commune") }, shape = MibShape.card, singleLine = true,
					keyboardOptions = nextKeyboardOptions, keyboardActions = nextKeyboardActions,
					colors = addressFieldColors
				)
				Spacer(Modifier.height(MibSpace.xs))
				OutlinedTextField(
					value = zone, onValueChange = { zone = it }, modifier = Modifier.fillMaxWidth(),
					label = { Text("Quartier / zone") }, placeholder = { Text("Nyakabiga II") },
					shape = MibShape.card, singleLine = true,
					keyboardOptions = nextKeyboardOptions, keyboardActions = nextKeyboardActions,
					colors = addressFieldColors
				)
				Spacer(Modifier.height(MibSpace.xs))
				OutlinedTextField(
					value = colline, onValueChange = { colline = it }, modifier = Modifier.fillMaxWidth(),
					label = { Text("Colline / avenue") }, placeholder = { Text("8e avenue") },
					shape = MibShape.card, singleLine = true,
					keyboardOptions = nextKeyboardOptions, keyboardActions = nextKeyboardActions,
					colors = addressFieldColors
				)
				Spacer(Modifier.height(MibSpace.xs))
				OutlinedTextField(
					value = details, onValueChange = { details = it }, modifier = Modifier.fillMaxWidth(),
					label = { Text("Complément / numéro") }, placeholder = { Text("No 8") },
					shape = MibShape.card, singleLine = true,
					keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
					keyboardActions = androidx.compose.foundation.text.KeyboardActions(
						onDone = { focusManager.clearFocus() }
					),
					colors = addressFieldColors
				)
				Spacer(Modifier.height(MibSpace.sm))
				Button(
					onClick = {
						addressViewModel.createAddress(
							AddressRequest(
								label = label.trim(), recipientName = addressRecipient.trim(),
								phoneNumber = addressPhone.trim(), province = province.trim(), commune = commune.trim(),
								zone = zone.trim(), colline = colline.trim(), details = details.trim(),
								isDefault = addressState.data.orEmpty().isEmpty()
							)
						) {
							showForm = false
							label = ""
							addressRecipient = recipientName
							addressPhone = phoneNumber
							province = ""
							commune = ""
							zone = ""
							colline = ""
							details = ""
						}
					},
					enabled = label.isNotBlank() && addressRecipient.isNotBlank() && addressPhone.isNotBlank() &&
						province.isNotBlank() && commune.isNotBlank() &&
						zone.isNotBlank() && colline.isNotBlank() && details.isNotBlank() &&
						!addressState.isLoading && !createState.isLoading,
					modifier = Modifier.fillMaxWidth().height(50.dp), shape = MibShape.button
				) {
					if (createState.isLoading) {
						Text("Enregistrement…", fontWeight = FontWeight.Bold)
					} else {
						Text("Enregistrer l'adresse", fontWeight = FontWeight.Bold)
					}
				}
				Spacer(Modifier.height(MibSpace.lg))
			}
		}
	}
}

@Composable
private fun ProfileHeader(
	firstName: String,
	lastName: String,
	email: String,
	picture: String?,
	clientType: String
) {
	Surface(
		modifier = Modifier.fillMaxWidth(),
		shape = MibShape.cardLarge,
		color = MaterialTheme.colorScheme.surface,
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
	) {
		Row(
			modifier = Modifier.padding(MibSpace.md),
			verticalAlignment = Alignment.CenterVertically
		) {
			AsyncImage(
				model = picture?.takeIf { it.isNotBlank() } ?: R.drawable.person,
				contentDescription = "Photo de profil",
				contentScale = ContentScale.Crop,
				placeholder = painterResource(R.drawable.person),
				error = painterResource(R.drawable.person),
				modifier = Modifier
					.size(72.dp)
					.clip(CircleShape)
					.background(MaterialTheme.colorScheme.surfaceVariant)
			)
			Spacer(Modifier.size(MibSpace.md))
			Column(modifier = Modifier.weight(1f)) {
				Text(
					text = "$firstName $lastName".trim().ifBlank { "Mon profil" },
					style = MaterialTheme.typography.titleMedium,
					fontWeight = FontWeight.Bold,
					color = MaterialTheme.colorScheme.onSurface
				)
				if (email.isNotBlank()) {
					Spacer(Modifier.height(2.dp))
					Text(
						text = email,
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
				}
				if (clientType.isNotBlank()) {
					Spacer(Modifier.height(8.dp))
					Surface(
						shape = MibShape.pill,
						color = MaterialTheme.colorScheme.primaryContainer,
						contentColor = MaterialTheme.colorScheme.onPrimaryContainer
					) {
						Text(
							text = if (clientType == "BUSINESS") "Entreprise" else "Particulier",
							modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
							style = MaterialTheme.typography.labelSmall,
							fontWeight = FontWeight.Bold
						)
					}
				}
			}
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
		modifier = modifier
			.fillMaxWidth()
			.padding(vertical = 12.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		Box(
			modifier = Modifier
				.size(38.dp)
				.background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
			contentAlignment = Alignment.Center
		) {
			Icon(
				imageVector = icon,
				contentDescription = label,
				modifier = Modifier.size(18.dp),
				tint = MaterialTheme.colorScheme.primary
			)
		}
		Spacer(Modifier.size(MibSpace.sm))
		Column {
			Text(
				text = label,
				style = MaterialTheme.typography.labelSmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant
			)
			Text(
				text = value,
				style = MaterialTheme.typography.bodyMedium,
				fontWeight = FontWeight.SemiBold,
				color = MaterialTheme.colorScheme.onSurface
			)
		}
	}
	HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
}

