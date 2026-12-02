package bi.mib.madeinburundi.ui.app.screens

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.data.CartItem
import bi.mib.madeinburundi.ui.theme.MibShape
import bi.mib.madeinburundi.ui.theme.MibSpace
import coil.compose.AsyncImage

@Composable
fun CartScreen(
	cartItems: List<CartItem>,
	onIncreaseQuantity: (productId: Int) -> Unit,
	onDecreaseQuantity: (productId: Int) -> Unit,
	onRemoveItem: (productId: Int) -> Unit,
	totalAmount: Double,
	isCheckoutLoading: Boolean,
	onCheckoutClick: () -> Unit,
	modifier: Modifier = Modifier,
	onContinueShopping: (() -> Unit)? = null
) {
	if (cartItems.isEmpty()) {
		Box(
			modifier = modifier
				.fillMaxSize()
				.padding(MibSpace.lg),
			contentAlignment = Alignment.Center
		) {
			Column(horizontalAlignment = Alignment.CenterHorizontally) {
				Box(
					modifier = Modifier
						.size(92.dp)
						.background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
					contentAlignment = Alignment.Center
				) {
					Icon(
						painter = painterResource(R.drawable.add_to_cart),
						contentDescription = "Panier vide",
						tint = MaterialTheme.colorScheme.primary,
						modifier = Modifier.size(42.dp)
					)
				}
				Spacer(Modifier.height(MibSpace.md))
				Text(
					text = "Votre panier est vide",
					style = MaterialTheme.typography.titleMedium,
					fontWeight = FontWeight.Bold,
					color = MaterialTheme.colorScheme.onBackground
				)
				Spacer(Modifier.height(4.dp))
				Text(
					text = "Ajoutez des produits fabriqués au Burundi pour commencer.",
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					textAlign = androidx.compose.ui.text.style.TextAlign.Center
				)
				if (onContinueShopping != null) {
					Spacer(Modifier.height(MibSpace.lg))
					Button(
						onClick = onContinueShopping,
						shape = MibShape.pill,
						contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
					) {
						Text("Découvrir les produits", fontWeight = FontWeight.Bold)
					}
				}
			}
		}
	} else {
		Column(modifier = modifier.fillMaxSize()) {
			LazyColumn(
				modifier = Modifier
					.weight(1f)
					.fillMaxWidth(),
				contentPadding = PaddingValues(
					start = MibSpace.lg,
					end = MibSpace.lg,
					top = MibSpace.sm,
					bottom = MibSpace.md
				),
				verticalArrangement = Arrangement.spacedBy(MibSpace.md)
			) {
				item {
					Text(
						text = "${cartItems.sumOf { it.quantity }} article${if (cartItems.sumOf { it.quantity } > 1) "s" else ""}",
						style = MaterialTheme.typography.labelLarge,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						modifier = Modifier.padding(bottom = 2.dp)
					)
				}
				items(items = cartItems, key = { it.id }) { cartItem ->
					CartListItem(
						cartItem = cartItem,
						onIncreaseQuantity = { onIncreaseQuantity(cartItem.product.id) },
						onDecreaseQuantity = { onDecreaseQuantity(cartItem.product.id) },
						onRemoveItem = { onRemoveItem(cartItem.product.id) }
					)
				}
			}
			CheckoutSummarySection(
				totalAmount = totalAmount,
				onCheckoutClick = onCheckoutClick,
				isLoading = isCheckoutLoading,
				modifier = Modifier
					.fillMaxWidth()
					.padding(horizontal = MibSpace.lg, vertical = MibSpace.md)
			)
		}
	}
}

@Composable
fun CheckoutSummarySection(
	totalAmount: Double,
	onCheckoutClick: () -> Unit,
	modifier: Modifier = Modifier,
	isLoading: Boolean = false
) {
	Surface(
		modifier = modifier,
		shape = MibShape.cardLarge,
		color = MaterialTheme.colorScheme.surface,
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
		shadowElevation = 0.dp
	) {
		Column(modifier = Modifier.padding(MibSpace.md)) {
			Row(
				modifier = Modifier.fillMaxWidth(),
				verticalAlignment = Alignment.CenterVertically
			) {
				Text(
					text = "Total",
					style = MaterialTheme.typography.titleMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
				Spacer(Modifier.weight(1f))
				Text(
					text = "${"%,.0f".format(totalAmount)} FC",
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.ExtraBold,
					color = MaterialTheme.colorScheme.primary
				)
			}
			Spacer(Modifier.height(MibSpace.sm))
			HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
			Spacer(Modifier.height(MibSpace.md))
			Button(
				onClick = onCheckoutClick,
				enabled = !isLoading && totalAmount > 0,
				shape = MibShape.pill,
				contentPadding = PaddingValues(vertical = 14.dp),
				modifier = Modifier
					.fillMaxWidth()
					.height(54.dp)
			) {
				if (isLoading) {
					CircularProgressIndicator(
						color = MaterialTheme.colorScheme.onPrimary,
						modifier = Modifier.size(20.dp),
						strokeWidth = 2.dp
					)
				} else {
					Text(
						"Passer la commande",
						style = MaterialTheme.typography.titleSmall,
						fontWeight = FontWeight.Bold
					)
				}
			}
		}
	}
}

@Composable
fun CartListItem(
	cartItem: CartItem,
	onIncreaseQuantity: () -> Unit,
	onDecreaseQuantity: () -> Unit,
	onRemoveItem: () -> Unit
) {
	Card(
		modifier = Modifier.fillMaxWidth(),
		shape = MibShape.card,
		elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
	) {
		Column(modifier = Modifier.padding(MibSpace.sm)) {
			Row(verticalAlignment = Alignment.CenterVertically) {
				AsyncImage(
					model = cartItem.product.imageUrl,
					contentDescription = cartItem.product.name,
					contentScale = ContentScale.Crop,
					placeholder = painterResource(R.drawable.shopping_cart),
					error = painterResource(R.drawable.shopping_cart),
					modifier = Modifier
						.size(76.dp)
						.clip(MibShape.image)
				)
				Spacer(Modifier.width(MibSpace.sm))
				Column(modifier = Modifier.weight(1f)) {
					Text(
						text = cartItem.product.name,
						style = MaterialTheme.typography.titleSmall,
						fontWeight = FontWeight.Bold,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis,
						color = MaterialTheme.colorScheme.onSurface
					)
					if (cartItem.product.companyName.isNotBlank()) {
						Spacer(Modifier.height(2.dp))
						Text(
							text = cartItem.product.companyName,
							style = MaterialTheme.typography.labelSmall,
							color = MaterialTheme.colorScheme.onSurfaceVariant,
							maxLines = 1,
							overflow = TextOverflow.Ellipsis
						)
					}
					Spacer(Modifier.height(6.dp))
					Text(
						text = "${"%,.0f".format(cartItem.product.price)} FC",
						style = MaterialTheme.typography.labelLarge,
						fontWeight = FontWeight.Bold,
						color = MaterialTheme.colorScheme.primary
					)
				}
				IconButton(onClick = onRemoveItem) {
					Icon(
						imageVector = Icons.Default.Delete,
						contentDescription = "Supprimer",
						tint = MaterialTheme.colorScheme.error.copy(alpha = 0.75f),
						modifier = Modifier.size(20.dp)
					)
				}
			}
			Spacer(Modifier.height(MibSpace.sm))
			Row(
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier.fillMaxWidth()
			) {
				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.clip(MibShape.pill)
						.background(MaterialTheme.colorScheme.surfaceVariant)
						.padding(horizontal = 6.dp, vertical = 3.dp)
				) {
					SmallIconButton(
						onClick = onDecreaseQuantity,
						iconRes = R.drawable.remove,
						contentDescription = "Diminuer"
					)
					Text(
						text = cartItem.quantity.toString(),
						modifier = Modifier.padding(horizontal = 12.dp),
						fontWeight = FontWeight.Bold,
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.onSurface
					)
					SmallIconButton(
						onClick = onIncreaseQuantity,
						iconVector = Icons.Default.Add,
						contentDescription = "Augmenter"
					)
				}
				Spacer(Modifier.weight(1f))
				Text(
					text = "${"%,.0f".format(cartItem.product.price * cartItem.quantity)} FC",
					fontWeight = FontWeight.Bold,
					color = MaterialTheme.colorScheme.onSurface,
					style = MaterialTheme.typography.bodyMedium
				)
			}
		}
	}
}

@Composable
fun SmallIconButton(
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	@DrawableRes iconRes: Int? = null,
	iconVector: ImageVector? = null,
	contentDescription: String,
	tint: Color = MaterialTheme.colorScheme.primary
) {
	OutlinedIconButton(
		onClick = onClick,
		modifier = modifier.size(26.dp),
		shape = CircleShape,
		border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
		colors = IconButtonDefaults.outlinedIconButtonColors(contentColor = tint)
	) {
		if (iconRes != null) {
			Icon(
				painter = painterResource(id = iconRes),
				contentDescription = contentDescription,
				tint = tint,
				modifier = Modifier.size(14.dp)
			)
		} else if (iconVector != null) {
			Icon(
				imageVector = iconVector,
				contentDescription = contentDescription,
				tint = tint,
				modifier = Modifier.size(14.dp)
			)
		}
	}
}

@Composable
fun CheckoutSummaryDialog(
	checkoutMessage: String,
	onDismiss: () -> Unit,
	onConfirm: () -> Unit
) {
	AlertDialog(
		onDismissRequest = onDismiss,
		title = {
			Text(
				"Confirmation de commande",
				fontWeight = FontWeight.Bold,
				style = MaterialTheme.typography.headlineSmall
			)
		},
		text = { Text(checkoutMessage, style = MaterialTheme.typography.bodyMedium) },
		confirmButton = {
			Button(
				onClick = onConfirm,
				shape = MibShape.pill,
				colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
			) {
				Text("OK")
			}
		},
		dismissButton = { TextButton(onClick = onDismiss) { Text("Fermer") } },
		containerColor = MaterialTheme.colorScheme.surface,
		titleContentColor = MaterialTheme.colorScheme.onSurface,
		textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
	)
}
