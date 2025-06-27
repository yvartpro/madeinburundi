package com.example.madeinburundi.ui.app.sections

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color // Import for Color.Transparent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.example.madeinburundi.R
import com.example.madeinburundi.data.CartItem
import com.example.madeinburundi.data.CartStorage
import com.example.madeinburundi.data.Company
import com.example.madeinburundi.ui.app.nav.NavDestinations

@Composable
fun ProductList(
	products: List<Product>,
	onAddToCart: (product: Product) -> Unit,
	cartItems: MutableList<CartItem>,
	navController: NavHostController
) {
	val context = LocalContext.current
	
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 8.dp),
		verticalArrangement = Arrangement.spacedBy(8.dp)
	) {
		products.chunked(2).forEach { rowItems ->
			Row(
				modifier = Modifier
					.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(12.dp)
			) {
				for (product in rowItems) {
					ProductCard(
						product,
						modifier = Modifier.weight(1f),
						onProductClick = { },
						onAddToCart,
						cartItems
					)
				}
				if (rowItems.size == 1) {
					Spacer(modifier = Modifier.weight(1f))
				}
			}
		}
	}
}

@Composable
fun ProductCard(
	product: Product,
	modifier: Modifier = Modifier,
	onProductClick: (Product) -> Unit,
	onAddToCart: (product: Product)->Unit,
	cartItems: MutableList<CartItem>
) {
	val context = LocalContext.current
	Card(
		modifier = modifier
			.width(IntrinsicSize.Max)
			.clickable { onProductClick(product) },
		shape = RoundedCornerShape(4.dp),
		colors = CardDefaults.cardColors(
			containerColor = MaterialTheme.colorScheme.surface
		),
		elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
	) {
		Column(
			modifier = Modifier.padding(12.dp)
		) {
			Image(
				painter = painterResource(product.imageRes),
				contentDescription = product.name,
				contentScale = ContentScale.Crop,
				modifier = Modifier
					.fillMaxWidth()
					.aspectRatio(1f)
					.clip(RoundedCornerShape(4.dp))
			)
			
			Spacer(modifier = Modifier.height(8.dp))
			
			Text(
				text = product.name,
				style = MaterialTheme.typography.titleSmall,
				fontWeight = FontWeight.Bold,
				overflow = TextOverflow.Ellipsis,
				modifier = Modifier.heightIn(min = 16.sp.value.dp)
			)
			
			// Company Name - subtle
			if (product.companyName.isNotBlank()) {
				Spacer(modifier = Modifier.height(0.dp))
				Text(
					text = product.companyName,
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis
				)
			}
			
			Spacer(modifier = Modifier.height(0.dp))
			
			Row(
				modifier = Modifier.fillMaxWidth(),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.SpaceBetween
			) {
				Text(
					text = "${"%,.0f".format(product.price)} Units",
					style = MaterialTheme.typography.titleMedium,
					fontWeight = FontWeight.ExtraBold,
					color = MaterialTheme.colorScheme.primary
				)
				FilledIconButton(
					onClick = {
						onAddToCart(product)
					},
					shape = CircleShape,
					modifier = Modifier.size(36.dp), // Compact size
					colors = IconButtonDefaults.filledIconButtonColors(
						containerColor = MaterialTheme.colorScheme.primary,
						contentColor = MaterialTheme.colorScheme.onPrimary
					)
				) {
					Icon(
						painter = painterResource(id = R.drawable.add_to_cart),
						contentDescription = "Add ${product.name} to cart",
						modifier = Modifier.size(20.dp)
					)
				}
			}
		}
	}
}
