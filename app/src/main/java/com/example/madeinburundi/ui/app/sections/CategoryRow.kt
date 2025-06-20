package com.example.madeinburundi.ui.app.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
fun CategoryRow() {
	// In a real app, this data would come from a ViewModel
	val categories = listOf("Tous", "Aliments", "Boissons", "Sovons", "Beauté", "Electroniques", "Construction")
	LazyRow(
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		contentPadding = PaddingValues(vertical = 8.dp) // Padding for the row itself
	) {
		items(categories) { categoryName ->
			CategoryItem(categoryName = categoryName)
		}
	}
}
