package com.example.madeinburundi.ui.app.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PageStructure(
	modifier: Modifier = Modifier,
	content: @Composable (PaddingValues) -> Unit
) {
	Column(
		modifier = modifier.fillMaxSize()
	) {
		content(PaddingValues(0.dp))
	}
}