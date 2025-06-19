package com.example.madeinburundi.ui.app.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.madeinburundi.R

@Composable
fun ProductImageRow() {
	// In a real app, this data would come from a ViewModel
	// Using placeholder images (you'll need to add these to your drawables)
	val productsWithImages = listOf(
		"Aquavie soda" to R.drawable.aquavie, // Replace with actual drawables
		"Huile depalme" to R.drawable.cookie,
		"Savon muganga" to R.drawable.muganga, // Example of no image
		"Savon blue" to R.drawable.savon_bleu,
		"Farine de mais" to R.drawable.mais
	)
	LazyRow(
		horizontalArrangement = Arrangement.spacedBy(16.dp),
		contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp)
	) {
		items(productsWithImages) { (name, imageRes) ->
			ProductImageItem(productName = name, imageRes = imageRes)
		}
	}
}
