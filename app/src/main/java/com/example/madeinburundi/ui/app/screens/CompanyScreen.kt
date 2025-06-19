package com.example.madeinburundi.ui.app.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.madeinburundi.R // Assuming your R file is here for drawables
import com.example.madeinburundi.ui.theme.MadeInBurundiTheme
import kotlinx.coroutines.delay // For simulating network delay
//import coil.compose.AsyncImage // For loading images from URL. Add Coil dependency if using.
//import coil.request.ImageRequest


data class Company(
	val id: Int,
	val companyName: String,
	@DrawableRes val logoResId: Int,
	val slogan: String? = null, // Optional: for more details
	val establishedYear: Int? = null // Optional: for more details
)


@Composable
fun CompanyScreen(
	// You might pass a ViewModel or a list of companies from a higher level.
	// For this example, we'll use a sample list and simulate loading.
	onCompanySelected: (Company) -> Unit = {} // Callback when a company is clicked
) {
	// --- State Management ---
	var companies by remember { mutableStateOf<List<Company>>(emptyList()) }
	var isLoading by remember { mutableStateOf(true) }
	var errorMessage by remember { mutableStateOf<String?>(null) } // Renamed for clarity
	
	// --- Sample Data & Simulated Loading ---
	// In a real app, you would fetch this from a ViewModel, repository, or API.
	LaunchedEffect(Unit) { // Keyed to Unit to run once on composition
		isLoading = true
		errorMessage = null
		try {
			delay(500) // Simulate network delay
			companies = listOf(
				Company(1, "Brarudi S.A.", R.drawable.brarudi, "Leader in Beverages", 1955),
				Company(2, "Savonor S.O.A.P.", R.drawable.savonor, "Quality Soaps & Detergents", 1972),
				Company(3, "SOPATRAM", R.drawable.sopatram, "Your Partner in Agro-Processing"),
				Company(4, "OTB (Office du Thé du Burundi)", R.drawable.otb, "Excellence in Tea Production", 1962),
				Company(5, "Kinju", R.drawable.kinju, "Mineral water"),
			)
		} catch (e: Exception) {
			// In a real app, inspect the exception type and message
			errorMessage = "Failed to load companies. Please try again."
			e.printStackTrace() // Log the error
		} finally {
			isLoading = false
		}
	}
	
	// --- UI Display Logic ---
	Box(
		modifier = Modifier
			.fillMaxSize()
			.padding(horizontal = 8.dp) // Add some horizontal padding to the whole screen content
	) {
		when {
			isLoading -> {
				// Loading State
				CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
			}
			errorMessage != null -> {
				// Error State
				Text(
					text = errorMessage!!,
					color = MaterialTheme.colorScheme.error,
					textAlign = TextAlign.Center,
					modifier = Modifier
						.align(Alignment.Center)
						.padding(16.dp)
				)
			}
			companies.isEmpty() -> {
				// Empty State (after loading, if no companies are found)
				Text(
					text = "No companies found.",
					style = MaterialTheme.typography.bodyLarge,
					textAlign = TextAlign.Center,
					modifier = Modifier
						.align(Alignment.Center)
						.padding(16.dp)
				)
			}
			else -> {
				// Success State: Display the list
				LazyColumn(
					modifier = Modifier.fillMaxSize(),
					contentPadding = PaddingValues(vertical = 8.dp),
					verticalArrangement = Arrangement.spacedBy(8.dp) // Space between items
				) {
					items(companies, key = { company -> company.id }) { company ->
						CompanyListItem(
							company = company,
							onCompanyClick = { selectedCompany ->
								// Handle company click, e.g., navigate to company details screen
								println("Company clicked: ${selectedCompany.companyName}") // Placeholder action
								onCompanySelected(selectedCompany)
							}
						)
					}
				}
			}
		}
	}
}

@Composable
fun CompanyListItem(
	company: Company,
	onCompanyClick: (Company) -> Unit
) {
	Card(
		modifier = Modifier
			.fillMaxWidth()
			.clickable { onCompanyClick(company) }
			.padding(vertical = 6.dp, horizontal = 8.dp),
		shape = RoundedCornerShape(4.dp),
		elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
	) {
		Row(
			modifier = Modifier
				.padding(16.dp)
				.fillMaxWidth(),
			verticalAlignment = Alignment.CenterVertically
		) {
			// Logo
			// If using URL with Coil:
			/*
			AsyncImage(
					model = ImageRequest.Builder(LocalContext.current)
							.data(company.logo) // company.logo should be a URL string
							.crossfade(true)
							.placeholder(R.drawable.ic_placeholder_company) // Optional placeholder
							.error(R.drawable.ic_error_company) // Optional error image
							.build(),
					contentDescription = "${company.companyName} logo",
					modifier = Modifier
							.size(64.dp)
							.clip(CircleShape)
							.background(MaterialTheme.colorScheme.surface), // Background if image is transparent
					contentScale = ContentScale.Crop
			)
			*/
			
			// If using local drawable resource:
			Image(
				painter = painterResource(id = company.logoResId),
				contentDescription = "${company.companyName} logo",
				modifier = Modifier
					.size(64.dp)
					.clip(CircleShape)
					.background(MaterialTheme.colorScheme.surface), // Fallback background
				contentScale = ContentScale.Fit // Or Crop, depending on your logos
			)
			
			Spacer(modifier = Modifier.width(16.dp))
			
			// Company Info
			Column(modifier = Modifier.weight(1f)) {
				Text(
					text = company.companyName,
					style = MaterialTheme.typography.titleLarge.copy(
						fontWeight = FontWeight.Bold,
						fontSize = 18.sp
					),
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
				
				company.slogan?.let {
					Spacer(modifier = Modifier.height(4.dp))
					Text(
						text = it,
						style = MaterialTheme.typography.bodyMedium,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis,
						color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
					)
				}
				company.establishedYear?.let {
					Spacer(modifier = Modifier.height(2.dp))
					Text(
						text = "Year: $it",
						style = MaterialTheme.typography.labelSmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
					)
				}
			}
//			 Icon(
//			     imageVector = Icons.AutoMirrored.Filled.ArrowForward,
//			     contentDescription = "View details",
//			     tint = MaterialTheme.colorScheme.primary
//			 )
		}
	}
}

