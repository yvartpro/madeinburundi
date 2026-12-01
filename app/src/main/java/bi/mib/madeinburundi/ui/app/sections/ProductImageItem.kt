package bi.mib.madeinburundi.ui.app.sections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.data.Product
import coil.compose.AsyncImage

@Composable
fun ProductImageItem(
	product: Product,
	onClick: () -> Unit
) {
	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		modifier = Modifier
			.width(80.dp)
			.clickable(onClick = onClick)
	) {
		Surface(
			shape = MaterialTheme.shapes.medium,
			color = MaterialTheme.colorScheme.surfaceContainerHighest,
			tonalElevation = 1.dp,
			modifier = Modifier.size(80.dp)
		) {
			Box(contentAlignment = Alignment.Center) {
				AsyncImage(
					model = product.imageUrl,
					contentDescription = product.name,
					contentScale = ContentScale.Crop,
					placeholder = painterResource(R.drawable.logo),
					error = painterResource(R.drawable.logo),
					modifier = Modifier.fillMaxSize()
				)
			}
		}
		Spacer(Modifier.height(4.dp))
		Text(
			text = product.name,
			style = MaterialTheme.typography.bodySmall,
			maxLines = 2,
			overflow = TextOverflow.Ellipsis,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)
	}
}
