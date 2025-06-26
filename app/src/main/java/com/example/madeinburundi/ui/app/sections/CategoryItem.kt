package com.example.madeinburundi.ui.app.sections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp

@Composable
fun CategoryItem(
	categoryName: String,
	isActive: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	Text(
		text = categoryName,
		fontWeight = FontWeight(if (isActive) 700 else 400),
		modifier = modifier
			.clickable(onClick = onClick)
			.padding(vertical = 8.dp, horizontal = 4.dp),
		style = MaterialTheme.typography.bodyLarge,
		color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
		textDecoration = if (isActive) TextDecoration.Underline else null
	)
}



