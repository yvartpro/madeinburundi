package com.example.madeinburundi.ui.app.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CategoryRow() {
	val categories = listOf(
		Category("Tous", true),
		Category("Aliments", false),
		Category("Boissons", false),
		Category("Sovons", false),
		Category("Beauté", false),
		Category( "Electroniques",false),
		Category("Construction", false)
	)
	LazyRow(
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		contentPadding = PaddingValues(vertical = 8.dp) // Padding for the row itself
	) {
		items(categories) { category ->
			CategoryItem(categoryName = category.title, category.isActive, {}, modifier = Modifier)
		}
	}
}

data class Category(val title: String, val isActive: Boolean)