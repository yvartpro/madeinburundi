package com.example.madeinburundi.ui.app.screens


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit // For the button to switch to edit mode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madeinburundi.R // Assuming your R file for placeholder avatar
import com.example.madeinburundi.ui.app.components.ProfileTextField
import com.example.madeinburundi.ui.theme.MadeInBurundiTheme

data class Customer(
	val id: Int,
	val fullName: String,
	val phoneNumber: String,
	val address: String,
	val password: String
)



// (Customer data class should be here or imported)
// data class Customer(
//    val id: Int,
//    val fullName: String,
//    val phoneNumber: String,
//    val address: String,
//    val password: String // For a real app, this should be handled securely, not stored directly
// )

@Composable
fun ProfileScreen(
	customer: Customer,
	onUpdateProfile: (updatedCustomer: Customer) -> Unit,
	onLogout: () -> Unit,
	onLoginNeeded: ()->Unit,
	initialIsEditMode: Boolean = false
) {
	var isEditMode by remember { mutableStateOf(initialIsEditMode) }
	
	// State for editable fields
	var fullNameState by remember(customer.fullName) { mutableStateOf(customer.fullName) }
	var phoneNumberState by remember(customer.phoneNumber) { mutableStateOf(customer.phoneNumber) }
	var addressState by remember(customer.address) { mutableStateOf(customer.address) }
	// For password, it's better not to pre-fill it in edit mode unless it's a "change password" flow
	var passwordState by remember { mutableStateOf("") } // Start empty for new password
	var passwordVisible by remember { mutableStateOf(false) }
	
	// This LaunchedEffect will reset the fields if 'isEditMode' changes from true to false (cancel)
	// or if the customer object itself changes externally while not in edit mode.
	LaunchedEffect(key1 = customer, key2 = isEditMode) {
		if (!isEditMode) {
			fullNameState = customer.fullName
			phoneNumberState = customer.phoneNumber
			addressState = customer.address
			passwordState = "" // Clear password field when not in edit mode or when customer changes
		}
	}
	
	Column(
		modifier = Modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState()) // Make content scrollable
			.padding(16.dp),
		horizontalAlignment = Alignment.CenterHorizontally
	) {
		// Profile Avatar Section
		Image(
			painter = painterResource(id = R.drawable.sopatram),
			contentDescription = "Profile Avatar",
			modifier = Modifier
				.size(120.dp)
				.clip(CircleShape)
				.background(MaterialTheme.colorScheme.surfaceVariant)
				.clickable { onLoginNeeded() },
			contentScale = ContentScale.Crop
		)
		
		Spacer(modifier = Modifier.height(24.dp))
		
		// User Information Sections
		if (isEditMode) {
			// --- Edit Mode ---
			ProfileTextField(
				value = fullNameState,
				onValueChange = { fullNameState = it },
				label = "Full Name",
				leadingIconVector = Icons.Filled.Person,
				keyboardType = KeyboardType.Text,
				imeAction = ImeAction.Next
			)
			ProfileTextField(
				value = phoneNumberState,
				onValueChange = { phoneNumberState = it },
				label = "Phone Number",
				leadingIconVector = Icons.Filled.Phone,
				keyboardType = KeyboardType.Phone,
				imeAction = ImeAction.Next
			)
			ProfileTextField(
				value = addressState,
				onValueChange = { addressState = it },
				label = "Address",
				leadingIconVector = Icons.Filled.LocationOn,
				keyboardType = KeyboardType.Text,
				imeAction = ImeAction.Next
			)
			ProfileTextField(
				value = passwordState,
				onValueChange = { passwordState = it },
				label = "New Password", // Assuming this is for changing password
				leadingIconVector = Icons.Filled.Lock,
				visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
				trailingIcon = {
					val description = if (passwordVisible) "Hide password" else "Show password"
					IconButton(onClick = { passwordVisible = !passwordVisible }) {
						Icon(painter = if (passwordVisible) painterResource(R.drawable.visibility_off) else painterResource(R.drawable.visibility), description)
					}
				},
				keyboardType = KeyboardType.Password,
				imeAction = ImeAction.Done,
				isSensitive = true,
				placeholderText = "Enter new password (optional)"
			)
			// Consider adding a "Confirm Password" field in a real app
			// And also "Current Password" if needed for verification.
			
			Spacer(modifier = Modifier.height(16.dp))
			
			// Save Button (you might place this in your Scaffold's actions)
			Button(
				onClick = {
					val updatedCustomer = customer.copy(
						fullName = fullNameState.trim(),
						phoneNumber = phoneNumberState.trim(),
						address = addressState.trim(),
						// Only update password if a new one is entered.
						// IMPORTANT: In a real app, hash the password before saving!
						password = if (passwordState.isNotBlank()) passwordState else customer.password
					)
					onUpdateProfile(updatedCustomer)
					isEditMode = false // Switch back to view mode
				},
				modifier = Modifier.fillMaxWidth()
			) {
				Icon(Icons.Filled.Add, contentDescription = "Save Icon", modifier = Modifier.size(ButtonDefaults.IconSize))
				Spacer(Modifier.size(ButtonDefaults.IconSpacing))
				Text("Save Changes")
			}
			
			// Cancel Button
			OutlinedButton(
				onClick = {
					isEditMode = false
					// States will be reset by LaunchedEffect
				},
				modifier = Modifier.fillMaxWidth()
			) {
				Text("Cancel")
			}
			
		} else {
			// --- View Mode ---
			ProfileInfoItem(label = "Full Name", value = customer.fullName, icon = Icons.Filled.Person)
			ProfileInfoItem(label = "Phone Number", value = customer.phoneNumber, icon = Icons.Filled.Phone)
			ProfileInfoItem(label = "Address", value = customer.address, icon = Icons.Filled.LocationOn)
			// Password is not displayed for security.
			// You might offer a "Change Password" option that navigates to a secure screen.
			
			Spacer(modifier = Modifier.height(24.dp))
			
			// Edit Button (If you prefer to have the edit button within the content)
			// Alternatively, this button could be in your Scaffold's FloatingActionButton or TopAppBar actions.
			Button(
				onClick = { isEditMode = true },
				modifier = Modifier.fillMaxWidth()
			) {
				Icon(Icons.Filled.Edit, contentDescription = "Edit Icon", modifier = Modifier.size(ButtonDefaults.IconSize))
				Spacer(Modifier.size(ButtonDefaults.IconSpacing))
				Text("Edit Profile")
			}
		}
	}
}

/**
 * A reusable Composable to display a single piece of profile information in view mode.
 */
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
		Icon(
			imageVector = icon,
			contentDescription = label,
			modifier = Modifier.size(28.dp), // Slightly larger icon
			tint = MaterialTheme.colorScheme.primary
		)
		Spacer(modifier = Modifier.width(16.dp))
		Column {
			Text(
				text = label,
				style = MaterialTheme.typography.labelMedium, // Smaller label text
				color = MaterialTheme.colorScheme.onSurfaceVariant
			)
			Text(
				text = value,
				style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp), // Slightly larger value text
				fontWeight = FontWeight.SemiBold,
				color = MaterialTheme.colorScheme.onSurface
			)
		}
	}
	HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
}

/**
 * A reusable OutlinedTextField for profile editing.
 */


// --- Preview Section ---

// Dummy Customer data for preview
val defaultCustomer = Customer(
	id = 1,
	fullName = "Jean De Dieu Ndayisenga",
	phoneNumber = "+257 61 000 000",
	address = "Bujumbura, Burundi",
	password = "verysecurepassword" // Only for preview, don't do this in real app state
)