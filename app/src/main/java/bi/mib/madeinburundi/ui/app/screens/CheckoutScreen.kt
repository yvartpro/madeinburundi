package bi.mib.madeinburundi.ui.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import bi.mib.madeinburundi.data.CartItem
import bi.mib.madeinburundi.data.CreateOrderItem
import bi.mib.madeinburundi.data.CreateOrderRequest
import bi.mib.madeinburundi.ui.theme.MibShape
import bi.mib.madeinburundi.ui.theme.MibSpace
import bi.mib.madeinburundi.ui.viewmodel.AddressViewModel
import bi.mib.madeinburundi.ui.viewmodel.OrderViewModel
import org.koin.androidx.compose.koinViewModel

/**
 * Checkout is a real screen now: review the cart, pick a delivery address, add a note and
 * place the order through the API. The old confirmation dialog has been removed.
 */
@Composable
fun CheckoutScreen(
	cartItems: List<CartItem>,
	grandTotal: Double,
	onBack: () -> Unit,
	onOrderPlaced: () -> Unit,
	modifier: Modifier = Modifier
) {
	val orderViewModel: OrderViewModel = koinViewModel()
	val addressViewModel: AddressViewModel = koinViewModel()
	val orderState by orderViewModel.createOrderState.collectAsState()
	val addressState by addressViewModel.addressesState.collectAsState()

	LaunchedEffect(Unit) { addressViewModel.loadAddresses() }

	var selectedAddressId by remember { mutableStateOf<Int?>(null) }
	var notes by remember { mutableStateOf("") }

	val addresses = addressState.data.orEmpty()
	LaunchedEffect(addresses) {
		if (selectedAddressId == null) {
			selectedAddressId = addresses.firstOrNull { it.isDefault }?.id ?: addresses.firstOrNull()?.id
		}
	}

	if (cartItems.isEmpty()) {
		Box(
			modifier = modifier.fillMaxSize().padding(MibSpace.lg),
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
							.size(72.dp)
							.clip(CircleShape)
							.background(MaterialTheme.colorScheme.primaryContainer),
						contentAlignment = Alignment.Center
					) {
						Icon(
							painter = painterResource(R.drawable.shopping_cart),
							contentDescription = null,
							tint = MaterialTheme.colorScheme.primary,
							modifier = Modifier.size(34.dp)
						)
					}
					Spacer(Modifier.height(MibSpace.md))
					Text(
						text = "Votre panier est vide",
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.Bold,
						color = MaterialTheme.colorScheme.onSurface
					)
					Spacer(Modifier.height(MibSpace.sm))
					Text(
						text = "Ajoutez des produits avant de passer commande.",
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						textAlign = TextAlign.Center
					)
					Spacer(Modifier.height(MibSpace.lg))
					Button(
						onClick = onBack,
						shape = MibShape.button,
						modifier = Modifier.fillMaxWidth().height(52.dp)
					) {
						Text("Retour au panier", fontWeight = FontWeight.Bold)
					}
				}
			}
		}
		return
	}

	Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
		Column(
			modifier = Modifier
				.weight(1f)
				.verticalScroll(rememberScrollState())
				.padding(horizontal = MibSpace.lg, vertical = MibSpace.md)
		) {
			Text(
				text = "Votre commande",
				style = MaterialTheme.typography.titleLarge,
				fontWeight = FontWeight.ExtraBold,
				color = MaterialTheme.colorScheme.onBackground
			)
			Spacer(Modifier.height(MibSpace.xs))
			Text(
				text = "${cartItems.sumOf { it.quantity }} article${if (cartItems.sumOf { it.quantity } > 1) "s" else ""} · Vérifiez les détails avant validation",
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.onSurfaceVariant
			)
			Spacer(Modifier.height(MibSpace.md))

			Surface(
				modifier = Modifier.fillMaxWidth(),
				shape = MibShape.cardLarge,
				color = MaterialTheme.colorScheme.surface,
				border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
			) {
				Column(modifier = Modifier.padding(MibSpace.md)) {
					cartItems.forEachIndexed { index, item ->
						if (index > 0) {
							Spacer(Modifier.height(MibSpace.sm))
							HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
							Spacer(Modifier.height(MibSpace.sm))
						}
						Row(verticalAlignment = Alignment.CenterVertically) {
							Column(modifier = Modifier.weight(1f)) {
								Text(
									text = item.product.name,
									style = MaterialTheme.typography.bodyLarge,
									fontWeight = FontWeight.Bold,
									color = MaterialTheme.colorScheme.onSurface
								)
								Text(
									text = "${item.quantity} × ${formatAmount(item.product.price)} FB",
									style = MaterialTheme.typography.bodySmall,
									color = MaterialTheme.colorScheme.onSurfaceVariant
								)
							}
							Text(
								text = "${formatAmount(item.product.price * item.quantity)} FB",
								style = MaterialTheme.typography.titleSmall,
								fontWeight = FontWeight.Bold,
								color = MaterialTheme.colorScheme.primary
							)
						}
					}
				}
			}

			Spacer(Modifier.height(MibSpace.lg))
			Text(
				text = "Adresse de livraison",
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.Bold,
				color = MaterialTheme.colorScheme.onBackground
			)
			Spacer(Modifier.height(MibSpace.sm))

			when {
				addressState.isLoading && addresses.isEmpty() -> {
					Row(
						modifier = Modifier
							.fillMaxWidth()
							.padding(MibSpace.md),
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.Center
					) {
						CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
						Spacer(Modifier.width(MibSpace.sm))
						Text(
							text = "Chargement des adresses...",
							style = MaterialTheme.typography.bodyMedium,
							color = MaterialTheme.colorScheme.onSurfaceVariant
						)
					}
				}
				addressState.error != null -> CheckoutInfoCard(
					message = addressState.error ?: "Impossible de charger les adresses.",
					actionLabel = "Réessayer",
					onAction = { addressViewModel.loadAddresses() },
					isError = true
				)
				addresses.isEmpty() -> CheckoutInfoCard(
					message = "Aucune adresse de livraison disponible pour votre compte.",
					actionLabel = "Réessayer",
					onAction = { addressViewModel.loadAddresses() }
				)
				else -> Column(verticalArrangement = Arrangement.spacedBy(MibSpace.sm)) {
					addresses.forEach { address ->
						val selected = selectedAddressId == address.id
						Surface(
							modifier = Modifier
								.fillMaxWidth()
								.clickable { selectedAddressId = address.id },
							shape = MibShape.card,
							color = MaterialTheme.colorScheme.surface,
							border = BorderStroke(
								width = if (selected) 2.dp else 1.dp,
								color = if (selected) MaterialTheme.colorScheme.primary
								else MaterialTheme.colorScheme.outlineVariant
							)
						) {
							Row(
								modifier = Modifier.padding(MibSpace.sm),
								verticalAlignment = Alignment.CenterVertically
							) {
								RadioButton(
									selected = selected,
									onClick = { selectedAddressId = address.id }
								)
								Column(modifier = Modifier.weight(1f)) {
									Text(
										text = address.label.ifBlank { "Adresse de livraison" },
										style = MaterialTheme.typography.titleSmall,
										fontWeight = FontWeight.Bold,
										color = MaterialTheme.colorScheme.onSurface
									)
									if (address.recipientName.isNotBlank()) {
										Text(
											text = listOf(address.recipientName, address.phoneNumber)
												.filter { it.isNotBlank() }
												.joinToString(" · "),
											style = MaterialTheme.typography.bodySmall,
											color = MaterialTheme.colorScheme.onSurfaceVariant
										)
									}
									val location = listOf(
										address.province, address.commune, address.zone,
										address.colline, address.details
									).filter { it.isNotBlank() }.joinToString(", ")
									if (location.isNotBlank()) {
										Text(
											text = location,
											style = MaterialTheme.typography.bodySmall,
											color = MaterialTheme.colorScheme.onSurfaceVariant
										)
									}
								}
							}
						}
					}
				}
			}

			Spacer(Modifier.height(MibSpace.lg))
			Text(
				text = "Note pour le vendeur (facultatif)",
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.Bold,
				color = MaterialTheme.colorScheme.onBackground
			)
			Spacer(Modifier.height(MibSpace.sm))
			OutlinedTextField(
				value = notes,
				onValueChange = { notes = it },
				modifier = Modifier.fillMaxWidth(),
				label = { Text("Instructions de livraison") },
				minLines = 3,
				maxLines = 4,
				shape = MibShape.card,
				enabled = !orderState.isLoading
			)

			Spacer(Modifier.height(MibSpace.lg))
			Surface(
				modifier = Modifier.fillMaxWidth(),
				shape = MibShape.cardLarge,
				color = MaterialTheme.colorScheme.surface,
				border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
			) {
				Column(modifier = Modifier.padding(MibSpace.md)) {
					Row(modifier = Modifier.fillMaxWidth()) {
						Text(
							text = "Sous-total",
							style = MaterialTheme.typography.bodyMedium,
							color = MaterialTheme.colorScheme.onSurfaceVariant
						)
						Spacer(Modifier.weight(1f))
						Text(
							text = "${formatAmount(grandTotal)} FB",
							style = MaterialTheme.typography.bodyMedium,
							fontWeight = FontWeight.Bold,
							color = MaterialTheme.colorScheme.onSurface
						)
					}
					Spacer(Modifier.height(MibSpace.sm))
					HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
					Spacer(Modifier.height(MibSpace.sm))
					Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
						Text(
							text = "Total estimé",
							style = MaterialTheme.typography.titleMedium,
							fontWeight = FontWeight.Bold,
							color = MaterialTheme.colorScheme.onSurface
						)
						Spacer(Modifier.weight(1f))
						Text(
							text = "${formatAmount(grandTotal)} FB",
							style = MaterialTheme.typography.titleLarge,
							fontWeight = FontWeight.ExtraBold,
							color = MaterialTheme.colorScheme.primary
						)
					}
				}
			}

			orderState.error?.let { error ->
				Spacer(Modifier.height(MibSpace.md))
				Surface(
					modifier = Modifier.fillMaxWidth(),
					shape = MibShape.card,
					color = MaterialTheme.colorScheme.errorContainer
				) {
					Text(
						text = error,
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.onErrorContainer,
						modifier = Modifier.padding(MibSpace.md)
					)
				}
			}

			Spacer(Modifier.height(MibSpace.xl))
		}

		Surface(modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface) {
			Column {
				HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
				Row(
					modifier = Modifier
						.fillMaxWidth()
						.padding(horizontal = MibSpace.lg, vertical = MibSpace.md),
					horizontalArrangement = Arrangement.spacedBy(MibSpace.sm)
				) {
					OutlinedButton(
						onClick = onBack,
						enabled = !orderState.isLoading,
						shape = MibShape.button,
						modifier = Modifier
							.weight(1f)
							.height(52.dp)
					) {
						Text("Retour", fontWeight = FontWeight.Bold)
					}
					Button(
						onClick = {
							val addressId = selectedAddressId
							if (addressId != null && cartItems.isNotEmpty()) {
								orderViewModel.createOrder(
									CreateOrderRequest(
										addressId = addressId,
										items = cartItems.map {
											CreateOrderItem(productId = it.product.id, quantity = it.quantity)
										},
										customerNotes = notes.trim()
									),
									onSuccess = { onOrderPlaced() }
								)
							}
						},
						enabled = selectedAddressId != null && cartItems.isNotEmpty() && !orderState.isLoading,
						shape = MibShape.button,
						modifier = Modifier
							.weight(2f)
							.height(52.dp)
					) {
						if (orderState.isLoading) {
							CircularProgressIndicator(
								color = MaterialTheme.colorScheme.onPrimary,
								modifier = Modifier.size(20.dp),
								strokeWidth = 2.dp
							)
							Spacer(Modifier.width(MibSpace.sm))
						}
						Text("Confirmer la commande", fontWeight = FontWeight.Bold)
					}
				}
			}
		}
	}
}

@Composable
private fun CheckoutInfoCard(
	message: String,
	actionLabel: String,
	onAction: () -> Unit,
	isError: Boolean = false
) {
	Surface(
		modifier = Modifier.fillMaxWidth(),
		shape = MibShape.card,
		color = if (isError) MaterialTheme.colorScheme.errorContainer
		else MaterialTheme.colorScheme.surfaceVariant
	) {
		Column(modifier = Modifier.padding(MibSpace.md)) {
			Text(
				text = message,
				style = MaterialTheme.typography.bodyMedium,
				color = if (isError) MaterialTheme.colorScheme.onErrorContainer
				else MaterialTheme.colorScheme.onSurfaceVariant
			)
			Spacer(Modifier.height(MibSpace.sm))
			OutlinedButton(onClick = onAction, shape = MibShape.button) {
				Text(actionLabel, fontWeight = FontWeight.Bold)
			}
		}
	}
}

private fun formatAmount(value: Double): String = "%,.0f".format(value)
