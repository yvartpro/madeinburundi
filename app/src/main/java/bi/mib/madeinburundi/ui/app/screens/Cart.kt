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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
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
import androidx.compose.ui.unit.sp
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.data.CartItem
import bi.mib.madeinburundi.ui.theme.GreenMIB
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
	modifier: Modifier = Modifier
) {
	if (cartItems.isEmpty()) {
		Box(
			modifier = modifier.fillMaxSize().padding(16.dp),
			contentAlignment = Alignment.Center
		) {
			Column(horizontalAlignment = Alignment.CenterHorizontally) {
				Icon(
					painter = painterResource(R.drawable.add_to_cart),
					contentDescription = "Panier vide",
					tint = Color.Gray,
					modifier = Modifier.size(64.dp)
				)
				Spacer(modifier = Modifier.height(8.dp))
				Text("Votre pannier est vide", fontWeight = FontWeight.Bold, color = Color.Gray)
			}
		}
	} else {
		Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
			LazyColumn(
				modifier = Modifier.weight(1f).fillMaxSize(),
				contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
				verticalArrangement = Arrangement.spacedBy(16.dp)
			) {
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
				modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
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
	Column(modifier = modifier) {
		Row(verticalAlignment = Alignment.CenterVertically) {
			Text("Total:", fontWeight = FontWeight.Bold, fontSize = 18.sp, style = MaterialTheme.typography.titleMedium)
			Spacer(modifier = Modifier.width(8.dp))
			Text(
				text = "%,.0f FC".format(totalAmount),
				fontWeight = FontWeight.Bold,
				fontSize = 18.sp,
				color = GreenMIB,
				style = MaterialTheme.typography.titleMedium
			)
		}
		Spacer(modifier = Modifier.height(16.dp))
		OutlinedButton(
			onClick = onCheckoutClick,
			enabled = !isLoading && totalAmount > 0,
			contentPadding = PaddingValues(vertical = 14.dp),
			modifier = Modifier.fillMaxWidth(),
			colors = ButtonDefaults.buttonColors(containerColor = GreenMIB)
		) {
			if (isLoading) {
				CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
			} else {
				Text("Passer la commande", color = Color.White)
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
		shape = RoundedCornerShape(16.dp),
		elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
	) {
		Column(modifier = Modifier.padding(12.dp)) {
			Row(verticalAlignment = Alignment.CenterVertically) {
				AsyncImage(
					model = cartItem.product.imageUrl,
					contentDescription = cartItem.product.name,
					contentScale = ContentScale.Crop,
					placeholder = painterResource(R.drawable.shopping_cart),
					error = painterResource(R.drawable.shopping_cart),
					modifier = Modifier
						.size(72.dp)
						.clip(RoundedCornerShape(12.dp))
				)
				Spacer(modifier = Modifier.width(16.dp))
				Column(modifier = Modifier.weight(1f)) {
					Text(
						text = cartItem.product.name,
						fontWeight = FontWeight.Bold,
						fontSize = 16.sp,
						maxLines = 1,
						overflow = TextOverflow.Ellipsis
					)
					if (cartItem.product.companyName.isNotBlank()) {
						Text(
							text = cartItem.product.companyName,
							fontSize = 13.sp,
							color = MaterialTheme.colorScheme.onSurfaceVariant
						)
					}
					Spacer(modifier = Modifier.height(4.dp))
					Text(
						text = "%,.0f FC".format(cartItem.product.price),
						fontWeight = FontWeight.Bold,
						color = GreenMIB,
						fontSize = 15.sp
					)
				}
				IconButton(onClick = onRemoveItem) {
					Icon(
						imageVector = Icons.Default.Delete,
						contentDescription = "Supprimer",
						tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
					)
				}
			}
			Spacer(modifier = Modifier.height(12.dp))
			Row(
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier.fillMaxWidth()
			) {
				Row(
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.clip(RoundedCornerShape(50))
						.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
						.padding(horizontal = 8.dp, vertical = 4.dp)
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
						style = MaterialTheme.typography.bodyMedium
					)
					SmallIconButton(
						onClick = onIncreaseQuantity,
						iconVector = Icons.Default.Add,
						contentDescription = "Augmenter"
					)
				}
				Spacer(modifier = Modifier.weight(1f))
				Text(
					text = "Total: %,.0f FC".format(cartItem.product.price * cartItem.quantity),
					fontWeight = FontWeight.Bold,
					color = GreenMIB,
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
	tint: Color = GreenMIB
) {
	OutlinedIconButton(
		onClick = onClick,
		modifier = modifier.size(24.dp),
		shape = CircleShape,
		border = BorderStroke(1.dp, tint.copy(alpha = 0.5f)),
		colors = IconButtonDefaults.outlinedIconButtonColors(contentColor = tint)
	) {
		if (iconRes != null) {
			Icon(painter = painterResource(id = iconRes), contentDescription = contentDescription, tint = tint)
		} else if (iconVector != null) {
			Icon(imageVector = iconVector, contentDescription = contentDescription, tint = tint)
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
		title = { Text("Confirmation de commande", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall) },
		text = { Text(checkoutMessage, style = MaterialTheme.typography.bodyMedium) },
		confirmButton = {
			Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = GreenMIB)) {
				Text("OK")
			}
		},
		dismissButton = { TextButton(onClick = onDismiss) { Text("Fermer") } },
		containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
		titleContentColor = MaterialTheme.colorScheme.onSurface,
		textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
	)
}
