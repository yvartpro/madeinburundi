package com.example.madeinburundi.ui.app.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * A simple page structure that provides a slot for content.
 * The title for this page is expected to be handled by a global TopAppBar
 * based on the current navigation route.
 *
 * @param modifier Modifier for the overall page Column.
 * @param content The main content of the page. It receives PaddingValues,
 *                which are typically the padding from the global Scaffold
 *                (e.g., for system bars, TopAppBar, BottomAppBar).
 */
@Composable
fun PageStructure( // Renamed for clarity, as it no longer includes a "header" itself
	modifier: Modifier = Modifier,
	content: @Composable (PaddingValues) -> Unit
) {
	// This Column will be placed inside the content area of the global Scaffold.
	// The `modifier` passed to it (e.g., .padding(innerPadding) from NavHost)
	// should already account for the global TopAppBar and BottomAppBar.
	Column(
		modifier = modifier.fillMaxSize() // Ensures the content lambda fills the space given to it
	) {
		// The content lambda now directly receives the padding from the NavHost,
		// which in turn comes from the main Scaffold in EcommerceApp.
		// This content is responsible for its own layout within the space.
		content(PaddingValues(0.dp)) // Content lambda will manage its own internal padding if needed,
		// on top of what's provided by the global Scaffold's `innerPadding`.
		// Or, more accurately, the modifier passed to PageStructure
		// from AppNavigationHost should already contain the necessary padding.
	}
}