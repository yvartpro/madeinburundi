package bi.mib.madeinburundi.ui.app.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import bi.mib.madeinburundi.data.Product

@Composable
fun ProductImageRow(
	products: List<Product>,
	onProductClick: (Product) -> Unit
) {
	LazyRow(
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		contentPadding = PaddingValues(horizontal = 20.dp)
	) {
		items(products, key = { it.id }) { product ->
			ProductImageItem(product = product, onClick = { onProductClick(product) })
		}
	}
}
