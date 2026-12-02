package bi.mib.madeinburundi.ui.app.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.data.Manufacturer
import bi.mib.madeinburundi.ui.app.components.CompanyListSkeleton
import bi.mib.madeinburundi.ui.theme.MibShape
import bi.mib.madeinburundi.ui.theme.MibSpace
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

	when {
		state.isLoading && companies.isEmpty() -> {
			Box(
				modifier = Modifier
					.fillMaxSize()
					.padding(top = MibSpace.md)
			) {
				CompanyListSkeleton()
			}
		}
		state.error != null && companies.isEmpty() -> {
			EmptyState(
				title = "Impossible de charger les entreprises",
				message = state.error ?: "Erreur inconnue",
				actionLabel = "Réessayer",
				onAction = { viewModel.loadManufacturers() }
			)
		}
		companies.isEmpty() -> {
			EmptyState(
				title = "Aucune entreprise trouvée",
				message = "Les producteurs apparaîtront ici dès qu'ils seront disponibles."
			)
		}
		else -> {
			LazyColumn(
				modifier = Modifier.fillMaxSize(),
				contentPadding = PaddingValues(
					start = MibSpace.lg,
					end = MibSpace.lg,
					top = MibSpace.sm,
					bottom = MibSpace.lg
				),
				verticalArrangement = Arrangement.spacedBy(MibSpace.md)
			) {
				item {
					Column(modifier = Modifier.padding(bottom = MibSpace.xs)) {
						Text(
							text = "Nos producteurs",
							style = MaterialTheme.typography.headlineSmall,
							fontWeight = FontWeight.ExtraBold,
							color = MaterialTheme.colorScheme.onBackground
						)
						Spacer(Modifier.height(4.dp))
						Text(
							text = "${companies.size} entreprises qui font vivre le Made in Burundi.",
							style = MaterialTheme.typography.bodyMedium,
							color = MaterialTheme.colorScheme.onSurfaceVariant
						)
					}
				}

				items(companies, key = { it.id }) { company ->
					CompanyListItem(company = company, onCompanyClick = onCompanySelected)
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
			.clickable { onCompanyClick(company) },
		shape = MibShape.cardLarge,
		elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(MibSpace.md),
			verticalAlignment = Alignment.CenterVertically
		) {
			AsyncImage(
				model = company.logo,
				contentDescription = "${company.name} logo",
				modifier = Modifier
					.size(62.dp)
					.clip(CircleShape)
					.background(MaterialTheme.colorScheme.surfaceVariant),
				contentScale = ContentScale.Crop,
				placeholder = painterResource(id = R.drawable.business),
				error = painterResource(id = R.drawable.business)
			)
			Spacer(modifier = Modifier.width(MibSpace.md))
			Column(modifier = Modifier.weight(1f)) {
				Row(verticalAlignment = Alignment.CenterVertically) {
					Text(
						text = company.name,
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.Bold,
						maxLines = 1,
						overflow = TextOverflow.Ellipsis,
						color = MaterialTheme.colorScheme.onSurface,
						modifier = Modifier.weight(1f, fill = false)
					)
					if (company.isVerified) {
						Spacer(Modifier.width(MibSpace.xs))
						VerifiedBadge()
					}
				}
				if (company.description.isNotBlank()) {
					Spacer(Modifier.height(3.dp))
					Text(
						text = company.description,
						style = MaterialTheme.typography.bodySmall,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
				}
				val details = listOfNotNull(
					company.sector.takeIf { it.isNotBlank() },
					company.location.takeIf { it.isNotBlank() }
				).joinToString(" · ")
				if (details.isNotBlank()) {
					Spacer(Modifier.height(6.dp))
					Text(
						text = details,
						style = MaterialTheme.typography.labelSmall,
						fontWeight = FontWeight.Medium,
						color = MaterialTheme.colorScheme.primary
					)
				}
			}
		}
	}
}

@Composable
private fun VerifiedBadge() {
	Surface(
		shape = MibShape.pill,
		color = MaterialTheme.colorScheme.primaryContainer,
		contentColor = MaterialTheme.colorScheme.onPrimaryContainer
	) {
		Text(
			text = "Vérifié",
			modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
			style = MaterialTheme.typography.labelSmall,
			fontWeight = FontWeight.Bold
		)
	}
}

@Composable
private fun EmptyState(
	title: String,
	message: String,
	actionLabel: String? = null,
	onAction: (() -> Unit)? = null
) {
	Box(
		modifier = Modifier
			.fillMaxSize()
			.padding(MibSpace.lg),
		contentAlignment = Alignment.Center
	) {
		Column(horizontalAlignment = Alignment.CenterHorizontally) {
			Text(
				text = title,
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.Bold,
				color = MaterialTheme.colorScheme.onBackground
			)
			Spacer(Modifier.height(6.dp))
			Text(
				text = message,
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
				textAlign = androidx.compose.ui.text.style.TextAlign.Center
			)
			if (actionLabel != null && onAction != null) {
				Spacer(Modifier.height(MibSpace.md))
				Text(
					text = actionLabel,
					style = MaterialTheme.typography.labelLarge,
					fontWeight = FontWeight.Bold,
					color = MaterialTheme.colorScheme.primary,
					modifier = Modifier
						.clickable(onClick = onAction)
						.padding(8.dp)
				)
			}
		}
	}
}
