package com.example.madeinburundi.ui.app.sections

import androidx.compose.foundation.Image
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
import com.example.madeinburundi.R

@Composable
fun ProductImageItem(productName: String, imageRes: Int?) { // Added imageRes
	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		modifier = Modifier
			.width(80.dp) // Fixed width for item consistency
			.clickable { /* TODO: Handle product click */ }
	) {
		Surface(
			shape = MaterialTheme.shapes.medium,
			color = MaterialTheme.colorScheme.surfaceContainerHighest, // A slightly elevated surface color
			tonalElevation = 1.dp,
			modifier = Modifier
				.size(80.dp)
		) {
			Box(contentAlignment = Alignment.Center) {
				if (imageRes != null) {
					Image(
						painter = painterResource(id = imageRes),
						contentDescription = productName,
						contentScale = ContentScale.Crop,
						modifier = Modifier.fillMaxSize()
					)
				} else {
					// Placeholder if no image
					Image(
						painter = painterResource(R.drawable.logo), // Placeholder icon
						contentDescription = "Placeholder Image",
						modifier = Modifier.size(40.dp)
					)
				}
			}
		}
		Spacer(Modifier.height(4.dp))
		Text(
			text = productName,
			style = MaterialTheme.typography.bodySmall,
			maxLines = 2,
			overflow = TextOverflow.Ellipsis,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)
	}
}
