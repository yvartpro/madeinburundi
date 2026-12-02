package bi.mib.madeinburundi.ui.app.sections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.data.Product
import bi.mib.madeinburundi.ui.theme.MibShape
import bi.mib.madeinburundi.ui.theme.MibSpace
import coil.compose.AsyncImage

@Composable
fun Recommended(
	products: List<Product>,
	onProductClick: (Product) -> Unit
) {
	LazyRow(
		modifier = Modifier.fillMaxWidth(),
		contentPadding = PaddingValues(horizontal = 20.dp),
		horizontalArrangement = Arrangement.spacedBy(12.dp)
	) {
		items(products, key = { it.id }) { product ->
			RecommendedItem(product = product, onClick = { onProductClick(product) })
		}
	}
}

@Composable
private fun RecommendedItem(
	product: Product,
	onClick: () -> Unit
) {
	Card(
		modifier = Modifier
			.width(230.dp)
			.clickable(onClick = onClick),
		shape = MibShape.card,
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
		elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
	) {
		Row(
			modifier = Modifier.padding(MibSpace.sm),
			verticalAlignment = Alignment.CenterVertically
		) {
			AsyncImage(
				model = product.imageUrl,
				contentDescription = product.name,
				contentScale = ContentScale.Crop,
				placeholder = painterResource(R.drawable.shopping_cart),
				error = painterResource(R.drawable.shopping_cart),
				modifier = Modifier
					.size(82.dp)
					.clip(MibShape.image)
			)
			Spacer(Modifier.width(MibSpace.sm))
			Column(modifier = Modifier.weight(1f)) {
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
						maxLines = 1,
						overflow = TextOverflow.Ellipsis,
						color = MaterialTheme.colorScheme.onSurfaceVariant
					)
				}
				Spacer(Modifier.height(6.dp))
				Text(
					text = "${"%,.0f".format(product.price)} FC",
					style = MaterialTheme.typography.labelLarge,
					fontWeight = FontWeight.Bold,
					color = MaterialTheme.colorScheme.primary
				)
			}
		}
	}
}
