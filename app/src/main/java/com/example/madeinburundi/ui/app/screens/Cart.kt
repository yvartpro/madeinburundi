package com.example.madeinburundi.ui.app.screens

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madeinburundi.R
import com.example.madeinburundi.ui.app.sections.Product
import com.example.madeinburundi.ui.theme.GreenMIB
import com.example.madeinburundi.data.CartItem
import com.example.madeinburundi.data.CartStorage


data class CartItem(
    val product: Product,
    var quantity: Int
)

val sampleProductsForCart = listOf(
    Product("prod_1", "Farine d'arachides", "Sopatram", "Food", 22.00, R.drawable.ibiyoba),
    Product("prod_2", "Thé noir de qualité supérieure", "Office du Thé du Burundi (OTB)", "Beverage", 1000.00, R.drawable.the),
    Product("prod_3", "Savon Naturel 'Muganga'", "Savonor S.A.", "Soap", 0.40, R.drawable.muganga),
    Product("prod_4", "Café Moulu Arabica", "Café du Burundi", "Food", 5500.00, R.drawable.ingano)
)

@RequiresApi(Build.VERSION_CODES.N)
@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    onIncreaseQuantity: (productId: String) -> Unit,
    onDecreaseQuantity: (productId: String) -> Unit,
    onRemoveItem: (productId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val Items = remember { mutableStateListOf<CartItem>() }
    LaunchedEffect(Unit) {
        Items.clear()
        Items.addAll(CartStorage.loadCart(context))
    }
    if (Items.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    painter = painterResource(R.drawable.add_to_cart),
                    contentDescription = "Empty Cart",
                    tint = Color.Gray,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Votre panier est vide", fontWeight = FontWeight.Bold, color = Color.Gray)
            }
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(
                items = Items,
                key = { cartItem -> cartItem.product.id }
            ) { cartItem ->
                CartListItem(
                    cartItem = cartItem,
                    onIncreaseQuantity = { onIncreaseQuantity(cartItem.product.id) },
                    onDecreaseQuantity = { onDecreaseQuantity(cartItem.product.id) },
                    onRemoveItem = { onRemoveItem(cartItem.product.id) }
                )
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
        shape = RoundedCornerShape(6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp, hoveredElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.padding(8.dp)
            ) {
                Image(
                    painter = painterResource(id = cartItem.product.imageRes),
                    contentDescription = cartItem.product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cartItem.product.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = cartItem.product.companyName,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "${cartItem.product.price} Units",
                        fontWeight = FontWeight.SemiBold,
                        color = GreenMIB,
                        fontSize = 15.sp
                    )
                }
                IconButton(onClick = onRemoveItem) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Supprimer",
                        tint = Color.Red
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth()
            ) {
                SmallIconButton(
                    onClick = onDecreaseQuantity,
                    iconRes = R.drawable.remove,
                    contentDescription = "Diminuer"
                )
                Text(
                    text = cartItem.quantity.toString(),
                    modifier = Modifier.padding(horizontal = 12.dp),
                    fontWeight = FontWeight.Bold
                )
                SmallIconButton(
                    onClick = onIncreaseQuantity,
                    iconVector = Icons.Default.Add,
                    contentDescription = "Augmenter"
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Sous-total: ${(cartItem.product.price * cartItem.quantity)} Units",
                    fontWeight = FontWeight.SemiBold,
                    color = GreenMIB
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
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = contentDescription,
                tint = tint
            )
        } else if (iconVector != null) {
            Icon(
                imageVector = iconVector,
                contentDescription = contentDescription,
                tint = tint
            )
        }
    }
}

@Composable
fun CartScreenBottomBar(
    totalAmount: Double,
    onCheckoutClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shadowElevation = 8.dp,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$totalAmount Units",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = GreenMIB
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onCheckoutClick,
                enabled = !isLoading,
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Passer la commande")
                }
            }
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
            Text("Checkout Successful!", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.headlineSmall)
        },
        text = {
            Text(checkoutMessage, style = MaterialTheme.typography.bodyMedium)
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = GreenMIB)
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Fermer")
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}