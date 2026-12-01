package bi.mib.madeinburundi.ui.app.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.data.ProductRepo
import coil.compose.AsyncImage


@Composable
fun Recommended() {
	var products by remember { mutableStateOf<List<bi.mib.madeinburundi.data.Product>>(emptyList()) }
	suspend fun getProducts() {
		products = ProductRepo.getProducts(featured = true)
	}
	LaunchedEffect(Unit) {
		getProducts()
	}
	val columns = products.chunked(2)

	LazyRow(
		modifier = Modifier
			.fillMaxWidth()
			.padding(vertical = 12.dp),
		contentPadding = PaddingValues(horizontal = 0.dp),
		horizontalArrangement = Arrangement.spacedBy(16.dp)
	) {
		items(columns) { columnProducts ->
			Column(
				verticalArrangement = Arrangement.spacedBy(12.dp),
			) {
				columnProducts.forEach { product ->
					ProductItem(product)
				}
			}
		}
	}
}

@Composable
fun ProductItem(product: bi.mib.madeinburundi.data.Product) {
	Row(
		modifier = Modifier
			.clip(RoundedCornerShape(10.dp))
			.background(Color.Transparent)
			.padding(horizontal = 16.dp)
			.width(180.dp)
	) {
		AsyncImage(
			model = product.imageUrl,
			contentDescription = product.name,
			modifier = Modifier
				.size(60.dp)
				.clip(RoundedCornerShape(8.dp)),
			contentScale = ContentScale.Crop,
			placeholder = painterResource(id = R.drawable.shopping_cart),
			error = painterResource(id = R.drawable.shopping_cart)
		)
		Spacer(modifier = Modifier.width(8.dp))
		Column(
			modifier = Modifier.fillMaxWidth()
		) {
			Text(
				text = product.name,
				fontSize = 12.sp,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
			Text(text = "${"%,.0f".format(product.price)} FC", fontSize = 12.sp, color = Color.Gray)
			Text(
				text = product.companyName,
				fontSize = 12.sp,
				color = Color.DarkGray,
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
		}
	}
}
