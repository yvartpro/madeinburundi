package bi.mib.madeinburundi.ui.app.sections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.data.Product
import bi.mib.madeinburundi.ui.theme.MibShape
import bi.mib.madeinburundi.ui.theme.MibSpace
import coil.compose.AsyncImage

@Composable
fun ProductImageItem(
	product: Product,
	onClick: () -> Unit
) {
	Card(
		modifier = Modifier
			.width(136.dp)
			.clickable(onClick = onClick),
		shape = MibShape.card,
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
		elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
	) {
		Column {
			AsyncImage(
				model = product.imageUrl,
				contentDescription = product.name,
				contentScale = ContentScale.Crop,
				placeholder = painterResource(R.drawable.logo),
				error = painterResource(R.drawable.logo),
				modifier = Modifier
					.fillMaxWidth()
					.height(104.dp)
			)
			Column(modifier = Modifier.padding(MibSpace.sm)) {
				Text(
					text = product.name,
					style = MaterialTheme.typography.labelLarge,
					fontWeight = FontWeight.SemiBold,
					maxLines = 2,
					overflow = TextOverflow.Ellipsis,
					color = MaterialTheme.colorScheme.onSurface
				)
				Spacer(Modifier.height(4.dp))
				Text(
					text = "${"%,.0f".format(product.price)} FC",
					style = MaterialTheme.typography.labelLarge,
					fontWeight = FontWeight.Bold,
					color = MaterialTheme.colorScheme.primary,
					maxLines = 1
				)
			}
		}
	}
}
