package com.example.madeinburundi.ui.app.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun CartBottomBar(
	totalAmount: Double,
	onCheckoutClick: () -> Unit
) {
	Surface(shadowElevation = 8.dp) {
		Column(modifier = Modifier.padding(16.dp)) {
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.SpaceBetween
			) {
				Text("Total:", style = MaterialTheme.typography.titleLarge)
				Text("FBU ${"%,.2f".format(totalAmount)}", style = MaterialTheme.typography.titleLarge)
			}
			Spacer(Modifier.height(10.dp))
			Button(
				onClick = onCheckoutClick,
				modifier = Modifier.fillMaxWidth()
			) {
				Text("CHECKOUT")
			}
		}
	}
}
