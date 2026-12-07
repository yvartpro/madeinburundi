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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
@OptIn(ExperimentalMaterial3Api::class)
fun OrdersScreen(
	onBrowseProducts: () -> Unit,
	modifier: Modifier = Modifier
) {
	val viewModel: OrderViewModel = koinViewModel()
	val state by viewModel.ordersState.collectAsState()
	var selectedFilter by remember { mutableStateOf(OrderFilter.ON_THE_WAY) }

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
			Text(
				text = "My Orders",
				modifier = Modifier.weight(1f),
				style = MaterialTheme.typography.titleLarge,
				fontWeight = FontWeight.Bold,
				color = MaterialTheme.colorScheme.onBackground
			)
		}
		Column(Modifier.padding(horizontal = MibSpace.lg)) {
			Text("Filtered by", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
			Spacer(Modifier.height(MibSpace.xs))
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(MibSpace.xs)
			) {
				OrderFilter.values().forEach { filter ->
					val selected = filter == selectedFilter
					Surface(
						modifier = Modifier.weight(1f).clickable { selectedFilter = filter },
						shape = MibShape.button,
						color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
						border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
					) {
						Text(
							filter.label,
							modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
							style = MaterialTheme.typography.labelMedium,
							fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
							color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
							textAlign = TextAlign.Center,
							maxLines = 1
						)
					}
				}
			}
			Spacer(Modifier.height(MibSpace.sm))
			HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
			else -> PullToRefreshBox(
				isRefreshing = state.isLoading,
				onRefresh = { viewModel.loadOrders() },
				modifier = Modifier.fillMaxSize()
			) {
			LazyColumn(
				modifier = Modifier.fillMaxSize(),
				contentPadding = PaddingValues(
					start = MibSpace.lg,
					end = MibSpace.lg,
					top = MibSpace.xs,
					bottom = MibSpace.xl
				),
				verticalArrangement = Arrangement.spacedBy(MibSpace.md)
			) {
				val visibleOrders = state.data.orEmpty().filter { order ->
					when (selectedFilter) {
						OrderFilter.ON_THE_WAY -> !order.isDelivered() && !order.isCancelled()
						OrderFilter.DELIVERED -> order.isDelivered()
						OrderFilter.CANCELLED -> order.isCancelled()
					}
				}
				if (visibleOrders.isEmpty()) {
					item {
						Text(
							"No orders in this category yet.",
							modifier = Modifier.fillMaxWidth().padding(vertical = MibSpace.lg),
							textAlign = TextAlign.Center,
							color = MaterialTheme.colorScheme.onSurfaceVariant
						)
					}
				} else items(visibleOrders, key = { it.id }) { order ->
					OrderCard(order = order)
				}
			}
			}
		}
	}
}

@Composable
private fun OrderCard(order: Order) {
	var expanded by remember(order.id) { mutableStateOf(false) }
	Surface(
		modifier = Modifier.fillMaxWidth(),
		shape = MibShape.card,
		color = MaterialTheme.colorScheme.surface,
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
	) {
		Column(modifier = Modifier.padding(MibSpace.sm)) {
			Row(verticalAlignment = Alignment.CenterVertically) {
				Surface(
					modifier = Modifier.size(82.dp),
					shape = MibShape.image,
					color = MaterialTheme.colorScheme.primaryContainer,
					contentColor = MaterialTheme.colorScheme.primary
				) {
					Box(contentAlignment = Alignment.Center) {
						Icon(painter = painterResource(R.drawable.shopping_cart), contentDescription = null, modifier = Modifier.size(34.dp))
					}
				}
				Spacer(Modifier.size(MibSpace.sm))
				Column(modifier = Modifier.weight(1f)) {
					Text(
						"Delivered by ${formatDate(order.createdAt)}",
					style = MaterialTheme.typography.labelMedium,
					fontWeight = FontWeight.Bold,
					color = MaterialTheme.colorScheme.primary
					)
					Text("Order ID - ${order.orderNumber.ifBlank { order.id.toString() }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
					Text(
						order.items.firstOrNull()?.productName?.ifBlank { "Product" } ?: "Order items",
						style = MaterialTheme.typography.bodySmall,
						color = MaterialTheme.colorScheme.onSurface,
						maxLines = 2
					)
					Spacer(Modifier.height(MibSpace.xs))
					Text(
						"${order.status.replace('_', ' ')} · ${formatDate(order.createdAt)}",
						style = MaterialTheme.typography.labelSmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
					Text(
						"Total : ${formatAmount(order.totalAmount)} FB",
						style = MaterialTheme.typography.labelMedium,
						fontWeight = FontWeight.Bold,
						color = MaterialTheme.colorScheme.primary
					)
				}
				Button(
					onClick = { expanded = !expanded },
					shape = MibShape.button,
					contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
				) { Text(if (expanded) "Hide" else "View details", style = MaterialTheme.typography.labelSmall) }
			}
			if (expanded) {
				Spacer(Modifier.height(MibSpace.sm))
				HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
				Spacer(Modifier.height(MibSpace.sm))
				order.items.forEach { item ->
					Row(Modifier.fillMaxWidth().padding(vertical = MibSpace.xs), verticalAlignment = Alignment.CenterVertically) {
						Text("${item.quantity} × ${item.productName.ifBlank { "Product #${item.product}" }}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
						Text("${formatAmount(item.totalPrice)} FB", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
					}
				}
				HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
				Row(Modifier.fillMaxWidth().padding(top = MibSpace.sm), verticalAlignment = Alignment.CenterVertically) {
					Text("Total", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
					Text("${formatAmount(order.totalAmount)} FB", fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
				}
			}
		}
	}
}

private enum class OrderFilter(val label: String) { ON_THE_WAY("On The Way"), DELIVERED("Delivered"), CANCELLED("Cancelled") }
private fun Order.isDelivered() = status.contains("deliver", true) || status.contains("complete", true) || status.contains("success", true)
private fun Order.isCancelled() = status.contains("cancel", true) || status.contains("reject", true)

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
