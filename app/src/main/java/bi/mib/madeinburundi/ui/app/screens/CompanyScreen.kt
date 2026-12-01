package bi.mib.madeinburundi.ui.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.data.Manufacturer
import bi.mib.madeinburundi.ui.viewmodel.ManufacturerViewModel
import coil.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel

@Composable
fun CompanyScreen(
	onCompanySelected: (Manufacturer) -> Unit = {}
) {
	val viewModel: ManufacturerViewModel = koinViewModel()
	val state by viewModel.manufacturersState.collectAsState()

	LaunchedEffect(Unit) { viewModel.loadManufacturers() }

	val companies = state.data.orEmpty()
	Box(
		modifier = Modifier
			.fillMaxSize()
			.padding(horizontal = 8.dp)
	) {
		when {
			state.isLoading && companies.isEmpty() -> {
				CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
			}
			state.error != null -> {
				Text(
					text = state.error ?: "Erreur inconnue",
					color = MaterialTheme.colorScheme.error,
					textAlign = TextAlign.Center,
					modifier = Modifier.align(Alignment.Center).padding(16.dp)
				)
			}
			companies.isEmpty() -> {
				Text(
					text = "Aucune entreprise trouvée.",
					style = MaterialTheme.typography.bodyLarge,
					textAlign = TextAlign.Center,
					modifier = Modifier.align(Alignment.Center).padding(16.dp)
				)
			}
			else -> {
				LazyColumn(
					modifier = Modifier.fillMaxSize(),
					contentPadding = PaddingValues(vertical = 8.dp),
					verticalArrangement = Arrangement.spacedBy(8.dp)
				) {
					items(companies, key = { it.id }) { company ->
						CompanyListItem(company = company, onCompanyClick = onCompanySelected)
					}
				}
			}
		}
	}
}

@Composable
fun CompanyListItem(
	company: Manufacturer,
	onCompanyClick: (Manufacturer) -> Unit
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
			modifier = Modifier.padding(16.dp).fillMaxWidth(),
			verticalAlignment = Alignment.CenterVertically
		) {
			AsyncImage(
				model = company.logo,
				contentDescription = "${company.name} logo",
				modifier = Modifier
					.size(64.dp)
					.clip(CircleShape)
					.background(MaterialTheme.colorScheme.surface),
				contentScale = ContentScale.Fit,
				placeholder = painterResource(id = R.drawable.business),
				error = painterResource(id = R.drawable.business)
			)
			Spacer(modifier = Modifier.width(16.dp))
			Column(modifier = Modifier.weight(1f)) {
				Text(
					text = company.name,
					style = MaterialTheme.typography.titleLarge.copy(
						fontWeight = FontWeight.Bold,
						fontSize = 18.sp
					),
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
				if (company.description.isNotBlank()) {
					Spacer(modifier = Modifier.height(4.dp))
					Text(
						text = company.description,
						style = MaterialTheme.typography.bodyMedium,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis,
						color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
					)
				}
				val details = listOfNotNull(
					company.sector.takeIf { it.isNotBlank() },
					company.location.takeIf { it.isNotBlank() }
				).joinToString(" · ")
				if (details.isNotBlank()) {
					Spacer(modifier = Modifier.height(2.dp))
					Text(
						text = details,
						style = MaterialTheme.typography.labelSmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
					)
				}
			}
		}
	}
}
