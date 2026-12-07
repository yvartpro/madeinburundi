package bi.mib.madeinburundi.ui.app.sections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.data.Product
import bi.mib.madeinburundi.ui.theme.MibShape
import bi.mib.madeinburundi.ui.theme.MibSpace
import coil.compose.AsyncImage

@Composable
fun ProductGridRow(
	products: List<Product>,
	onAddToCart: (Product) -> Unit,
	onBuyNow: (Product) -> Unit,
	navController: NavHostController
) {
	Row(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = MibSpace.lg)
			.padding(bottom = MibSpace.md),
		horizontalArrangement = Arrangement.spacedBy(MibSpace.md),
		verticalAlignment = Alignment.Top
	) {
		products.forEach { product ->
			ProductCard(
				product = product,
				modifier = Modifier.weight(1f),
				onProductClick = { navController.navigate("product/${it.slug}") },
				onAddToCart = onAddToCart,
				onBuyNow = onBuyNow
			)
		}
		if (products.size == 1) {
			Spacer(modifier = Modifier.weight(1f))
		}
	}
}

@Composable
fun ProductCard(
	product: Product,
	modifier: Modifier = Modifier,
	onProductClick: (Product) -> Unit,
	onAddToCart: (Product) -> Unit,
	onBuyNow: (Product) -> Unit
) {
	Card(
		modifier = modifier.clickable { onProductClick(product) },
		shape = MibShape.card,
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
		elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
	) {
		Column(modifier = Modifier.padding(MibSpace.sm)) {
			AsyncImage(
				model = product.imageUrl,
				contentDescription = product.name,
				contentScale = ContentScale.Crop,
				placeholder = painterResource(R.drawable.shopping_cart),
				error = painterResource(R.drawable.shopping_cart),
				modifier = Modifier
					.fillMaxWidth()
					.aspectRatio(1f)
					.clip(MibShape.image)
			)
			Spacer(Modifier.height(MibSpace.sm))
			Text(
				text = product.name,
				style = MaterialTheme.typography.labelLarge,
				fontWeight = FontWeight.SemiBold,
				maxLines = 2,
				overflow = TextOverflow.Ellipsis,
				color = MaterialTheme.colorScheme.onSurface
			)
			if (product.companyName.isNotBlank()) {
				Spacer(Modifier.height(2.dp))
				Text(
					text = product.companyName,
					style = MaterialTheme.typography.labelSmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis
				)
			}
			Spacer(Modifier.height(MibSpace.xs))
			Row(
				modifier = Modifier.fillMaxWidth(),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.SpaceBetween
			) {
				Text(
					text = "${"%,.0f".format(product.price)} FC",
					style = MaterialTheme.typography.titleSmall,
					fontWeight = FontWeight.ExtraBold,
					color = MaterialTheme.colorScheme.primary
				)
				Text(
					text = "Min. ${product.minimumOrderQuantity.coerceAtLeast(1)}",
					style = MaterialTheme.typography.labelSmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
			Spacer(Modifier.height(MibSpace.sm))
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(6.dp)
			) {
				OutlinedButton(
					onClick = { onAddToCart(product) },
					modifier = Modifier.weight(1f).height(38.dp),
					contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
					shape = MibShape.button
				) {
					Text("Add to cart", style = MaterialTheme.typography.labelSmall, maxLines = 1)
				}
				Button(
					onClick = { onBuyNow(product) },
					modifier = Modifier.weight(1f).height(38.dp),
					contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
					shape = MibShape.button
				) {
					Text("Buy now", style = MaterialTheme.typography.labelSmall, maxLines = 1)
				}
			}
		}
	}
}
