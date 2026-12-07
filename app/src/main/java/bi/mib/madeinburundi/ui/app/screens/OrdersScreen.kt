package bi.mib.madeinburundi.ui.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.data.Order
import bi.mib.madeinburundi.ui.theme.MibShape
import bi.mib.madeinburundi.ui.theme.MibSpace
import bi.mib.madeinburundi.ui.viewmodel.OrderViewModel
import org.koin.androidx.compose.koinViewModel

/** Displays the orders returned by the API as individual, easy to scan cards. */
@Composable
fun OrdersScreen(
	onBrowseProducts: () -> Unit,
	modifier: Modifier = Modifier
) {
	val viewModel: OrderViewModel = koinViewModel()
	val state by viewModel.ordersState.collectAsState()

	LaunchedEffect(Unit) { viewModel.loadOrders() }

	Column(
		modifier = modifier
			.fillMaxSize()
			.background(MaterialTheme.colorScheme.background)
	) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = MibSpace.lg, vertical = MibSpace.md),
			verticalAlignment = Alignment.CenterVertically
		) {
			Column(modifier = Modifier.weight(1f)) {
				Text(
					text = "Vos commandes",
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.ExtraBold,
					color = MaterialTheme.colorScheme.onBackground
				)
				Text(
					text = "Suivez vos achats en un coup d'œil",
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
			OutlinedButton(
				onClick = { viewModel.loadOrders() },
				shape = MibShape.button,
				enabled = !state.isLoading
			) {
				Icon(
					imageVector = Icons.Filled.Refresh,
					contentDescription = null,
					modifier = Modifier.size(18.dp)
				)
				Spacer(Modifier.size(MibSpace.xs))
				Text("Actualiser")
			}
		}

		when {
			state.isLoading && state.data.isNullOrEmpty() -> Box(
				modifier = Modifier.fillMaxSize(),
				contentAlignment = Alignment.Center
			) {
				Column(horizontalAlignment = Alignment.CenterHorizontally) {
					CircularProgressIndicator(modifier = Modifier.size(30.dp), strokeWidth = 2.dp)
					Spacer(Modifier.height(MibSpace.sm))
					Text(
						text = "Chargement des commandes...",
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
				}
			}
			state.error != null -> Box(
				modifier = Modifier.fillMaxSize().padding(MibSpace.lg),
				contentAlignment = Alignment.Center
			) {
				Surface(
					modifier = Modifier.fillMaxWidth(),
					shape = MibShape.cardLarge,
					color = MaterialTheme.colorScheme.errorContainer
				) {
					Column(
						modifier = Modifier.padding(MibSpace.lg),
						horizontalAlignment = Alignment.CenterHorizontally
					) {
						Text(
							text = state.error ?: "Erreur inattendue",
							style = MaterialTheme.typography.bodyMedium,
							color = MaterialTheme.colorScheme.onErrorContainer,
							textAlign = TextAlign.Center
						)
						Spacer(Modifier.height(MibSpace.md))
						Button(
							onClick = { viewModel.loadOrders() },
							shape = MibShape.button
						) {
							Text("Réessayer", fontWeight = FontWeight.Bold)
						}
					}
				}
			}
			state.data.isNullOrEmpty() -> Box(
				modifier = Modifier.fillMaxSize().padding(MibSpace.lg),
				contentAlignment = Alignment.Center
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
								.size(72.dp)
								.clip(CircleShape)
								.background(MaterialTheme.colorScheme.primaryContainer),
							contentAlignment = Alignment.Center
						) {
							Icon(
								painter = painterResource(R.drawable.orders),
								contentDescription = null,
								tint = MaterialTheme.colorScheme.primary,
								modifier = Modifier.size(34.dp)
							)
						}
						Spacer(Modifier.height(MibSpace.md))
						Text(
							text = "Aucune commande pour le moment",
							style = MaterialTheme.typography.titleMedium,
							fontWeight = FontWeight.Bold,
							color = MaterialTheme.colorScheme.onSurface
						)
						Spacer(Modifier.height(MibSpace.xs))
						Text(
							text = "Vos commandes apparaîtront ici dès validation.",
							style = MaterialTheme.typography.bodyMedium,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
							textAlign = TextAlign.Center
						)
						Spacer(Modifier.height(MibSpace.lg))
						Button(
							onClick = onBrowseProducts,
							shape = MibShape.button,
							modifier = Modifier.fillMaxWidth().height(52.dp)
						) {
							Text("Découvrir les produits", fontWeight = FontWeight.Bold)
						}
					}
				}
			}
			else -> LazyColumn(
				modifier = Modifier.fillMaxSize(),
				contentPadding = PaddingValues(
					start = MibSpace.lg,
					end = MibSpace.lg,
					top = MibSpace.xs,
					bottom = MibSpace.xl
				),
				verticalArrangement = Arrangement.spacedBy(MibSpace.md)
			) {
				items(state.data.orEmpty(), key = { it.id }) { order ->
					OrderCard(order = order)
				}
			}
		}
	}
}

@Composable
private fun OrderCard(order: Order) {
	Surface(
		modifier = Modifier.fillMaxWidth(),
		shape = MibShape.cardLarge,
		color = MaterialTheme.colorScheme.surface,
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
	) {
		Column(modifier = Modifier.padding(MibSpace.md)) {
			Row(verticalAlignment = Alignment.CenterVertically) {
				Column(modifier = Modifier.weight(1f)) {
					Text(
						text = if (order.orderNumber.isNotBlank()) "Commande #${order.orderNumber}"
						else "Commande #${order.id}",
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.ExtraBold,
						color = MaterialTheme.colorScheme.onSurface
					)
					if (order.createdAt.isNotBlank()) {
						Text(
							text = formatDate(order.createdAt),
							style = MaterialTheme.typography.labelSmall,
							color = MaterialTheme.colorScheme.onSurfaceVariant
						)
					}
				}
				OrderStatusChip(status = order.status)
			}

			if (order.items.isNotEmpty()) {
				Spacer(Modifier.height(MibSpace.md))
				order.items.forEach { item ->
					Row(
						modifier = Modifier.fillMaxWidth().padding(vertical = MibSpace.xs),
						verticalAlignment = Alignment.CenterVertically
					) {
						Column(modifier = Modifier.weight(1f)) {
							Text(
								text = item.productName.ifBlank { "Produit #${item.product}" },
								style = MaterialTheme.typography.bodyMedium,
								fontWeight = FontWeight.Bold,
								color = MaterialTheme.colorScheme.onSurface
							)
							if (item.manufacturerName.isNotBlank()) {
								Text(
									text = item.manufacturerName,
									style = MaterialTheme.typography.labelSmall,
									color = MaterialTheme.colorScheme.onSurfaceVariant
								)
							}
						}
						Text(
							text = "${item.quantity} × ${formatAmount(item.unitPrice)}",
							style = MaterialTheme.typography.labelSmall,
							color = MaterialTheme.colorScheme.onSurfaceVariant
						)
						Spacer(Modifier.size(MibSpace.sm))
						Text(
							text = "${formatAmount(item.totalPrice)} FB",
							style = MaterialTheme.typography.bodyMedium,
							fontWeight = FontWeight.Bold,
							color = MaterialTheme.colorScheme.onSurface
						)
					}
				}
			}

			Spacer(Modifier.height(MibSpace.sm))
			HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
			Spacer(Modifier.height(MibSpace.sm))
			Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
				Column(modifier = Modifier.weight(1f)) {
					Text(
						text = "Total",
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.Bold,
						color = MaterialTheme.colorScheme.onSurface
					)
					if (order.paymentStatus.isNotBlank()) {
						Text(
							text = "Paiement : ${order.paymentStatus.replace('_', ' ')}",
							style = MaterialTheme.typography.labelSmall,
							color = MaterialTheme.colorScheme.onSurfaceVariant
						)
					}
				}
				Text(
					text = "${formatAmount(order.totalAmount)} FB",
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.ExtraBold,
					color = MaterialTheme.colorScheme.primary
				)
			}
		}
	}
}

@Composable
private fun OrderStatusChip(status: String) {
	val normalized = status.lowercase()
	val container = when {
		normalized.contains("cancel") || normalized.contains("reject") ->
			MaterialTheme.colorScheme.errorContainer
		normalized.contains("deliver") || normalized.contains("complete") ||
			normalized.contains("success") || normalized.contains("paid") ->
			MaterialTheme.colorScheme.primaryContainer
		else -> MaterialTheme.colorScheme.secondaryContainer
	}
	val content = when (container) {
		MaterialTheme.colorScheme.errorContainer -> MaterialTheme.colorScheme.onErrorContainer
		MaterialTheme.colorScheme.primaryContainer -> MaterialTheme.colorScheme.onPrimaryContainer
		else -> MaterialTheme.colorScheme.onSecondaryContainer
	}
	Surface(shape = MibShape.pill, color = container) {
		Text(
			text = status.replace('_', ' ').ifBlank { "En attente" },
			style = MaterialTheme.typography.labelMedium,
			fontWeight = FontWeight.Bold,
			color = content,
			modifier = Modifier.padding(horizontal = MibSpace.sm, vertical = MibSpace.xs)
		)
	}
}

private fun formatAmount(value: String): String =
	value.toDoubleOrNull()?.let { "%,.0f".format(it) } ?: value.ifBlank { "0" }

private fun formatDate(value: String): String =
	value.replace("T", " ").take(16)
