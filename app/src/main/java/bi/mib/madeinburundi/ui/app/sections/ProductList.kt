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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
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
fun ProductList(
	products: List<Product>,
	onAddToCart: (Product) -> Unit,
	navController: NavHostController
) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = MibSpace.lg),
		verticalArrangement = Arrangement.spacedBy(MibSpace.md)
	) {
		products.chunked(2).forEach { rowItems ->
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(MibSpace.md),
				verticalAlignment = Alignment.Top
			) {
				rowItems.forEach { product ->
					ProductCard(
						product = product,
						modifier = Modifier.weight(1f),
						onProductClick = { navController.navigate("product/${it.slug}") },
						onAddToCart = onAddToCart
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
	onAddToCart: (Product) -> Unit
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
			Spacer(Modifier.height(MibSpace.sm))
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
				FilledIconButton(
					onClick = { onAddToCart(product) },
					shape = CircleShape,
					modifier = Modifier.size(34.dp),
					colors = IconButtonDefaults.filledIconButtonColors(
						containerColor = MaterialTheme.colorScheme.primary,
						contentColor = MaterialTheme.colorScheme.onPrimary
					)
				) {
					Icon(
						painter = painterResource(id = R.drawable.add_to_cart),
						contentDescription = "Ajouter ${product.name} au panier",
						modifier = Modifier.size(17.dp)
					)
				}
			}
		}
	}
}
