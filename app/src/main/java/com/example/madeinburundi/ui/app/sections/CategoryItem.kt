package com.example.madeinburundi.ui.app.sections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun CategoryItem(categoryName: String) {
	Surface(
		shape = MaterialTheme.shapes.medium,
		color = MaterialTheme.colorScheme.surfaceVariant,
		tonalElevation = 2.dp, // Subtle elevation
		modifier = Modifier
			.widthIn(min = 100.dp) // Ensure items have a minimum width
			.clickable { /* TODO: Handle category click */ }
	) {
		Box(
			modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
			contentAlignment = Alignment.Center
		) {
			Text(
				text = categoryName,
				style = MaterialTheme.typography.labelLarge, // Appropriate style for category items
				maxLines = 1,
				overflow = TextOverflow.Ellipsis
			)
		}
	}
}


