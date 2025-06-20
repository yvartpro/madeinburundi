package com.example.madeinburundi.ui.app.sections

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color // Import for Color.Transparent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madeinburundi.R
import com.example.madeinburundi.data.Company
import com.example.madeinburundi.data.CompanyStore

@Composable
fun ProductList(products: List<Product>, onAddToCart: (product: Product) -> Unit) {
	val context = LocalContext.current
	
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = 8.dp),
		verticalArrangement = Arrangement.spacedBy(8.dp)
	) {
		products.chunked(2).forEach { rowItems ->
			Row(
				modifier = Modifier
					.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(8.dp)
			) {
				for (product in rowItems) {
					ProductCard(
						product,
						modifier = Modifier.weight(1f),
						onProductClick = {},
						onAddToCart
					)
				}
				if (rowItems.size == 1) {
					Spacer(modifier = Modifier.weight(1f))
				}
			}
		}
	}
}

@Composable
fun ProductCard(
	product: Product,
	modifier: Modifier = Modifier,
	onProductClick: (Product) -> Unit, // Callback for when the whole card is clicked
	onAddToCart: (product: Product)->Unit
) {
	val context = LocalContext.current
	// val companies = remember { mutableStateListOf<Company>() } // This state seems unused here, consider if needed
	
	Card(
		modifier = modifier
			.width(IntrinsicSize.Max) // Helps if you have items of varying text length in a row
			.clickable { onProductClick(product) }, // Make the whole card clickable for details
		shape = RoundedCornerShape(12.dp), // Slightly larger, softer radius
		colors = CardDefaults.cardColors(
			containerColor = MaterialTheme.colorScheme.surface // Use surface color for subtle elevation feel
		),
		elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), // Subtle elevation for a "card" feel
		// border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)) // Optional: very subtle border
	) {
		Column(
			modifier = Modifier.padding(12.dp) // Consistent padding
		) {
			// Product Image
			Image(
				painter = painterResource(product.imageRes), // Ensure product.imageRes is valid
				contentDescription = product.name,
				contentScale = ContentScale.Crop,
				modifier = Modifier
					.fillMaxWidth()
					.aspectRatio(1f) // Makes image square, adjust as needed (e.g., 4/3f for landscape)
					.clip(RoundedCornerShape(8.dp))
			)
			
			Spacer(modifier = Modifier.height(12.dp))
			
			// Product Name - more prominent
			Text(
				text = product.name,
				style = MaterialTheme.typography.titleSmall, // Use Material 3 typography
				fontWeight = FontWeight.Bold,
				maxLines = 2, // Allow for slightly longer names
				overflow = TextOverflow.Ellipsis,
				modifier = Modifier.heightIn(min = 36.sp.value.dp) // Ensure consistent height for 2 lines
			)
			
			// Company Name - subtle
			if (product.companyName.isNotBlank()) {
				Spacer(modifier = Modifier.height(4.dp))
				Text(
					text = product.companyName,
					style = MaterialTheme.typography.bodySmall,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis
				)
			}
			
			Spacer(modifier = Modifier.height(8.dp))
			
			// Price and Add to Cart Button on the same row for better space utilization
			Row(
				modifier = Modifier.fillMaxWidth(),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.SpaceBetween
			) {
				Text(
					text = "${"%,.0f".format(product.price)} FBU", // Formatting price
					style = MaterialTheme.typography.titleMedium, // More prominent price
					fontWeight = FontWeight.ExtraBold, // Make price stand out
					color = MaterialTheme.colorScheme.primary
				)
				
				// Add to Cart - Icon Button for a cleaner look
				FilledIconButton( // Or IconButton, FilledTonalIconButton
					onClick = {
						onAddToCart(product)
						// The logic for 'companies.addAll(cp)' and 'CompanyStore.saveCompany'
						// seems out of place for a generic ProductCard's onAddToCart.
						// This logic should ideally live in your ViewModel or a higher-level business logic layer
						// that is called by onAddToCart, not directly within the UI component's click.
						// For now, I'll keep the Toast for immediate feedback.
						Toast.makeText(context, "${product.name} added to Cart", Toast.LENGTH_SHORT).show()
					},
					shape = CircleShape,
					modifier = Modifier.size(36.dp), // Compact size
					colors = IconButtonDefaults.filledIconButtonColors(
						containerColor = MaterialTheme.colorScheme.primary,
						contentColor = MaterialTheme.colorScheme.onPrimary
					)
				) {
					Icon(
						painter = painterResource(id = R.drawable.add_to_cart), // Ensure this drawable exists
						contentDescription = "Add ${product.name} to cart",
						modifier = Modifier.size(20.dp)
					)
				}
			}
		}
	}
}
val cp = listOf(
	Company(
		id = 1,
		name = "Savonor",
		image = R.drawable.savonor
	),
	Company(
		id = 2,
		name = "Brarudi",
		image = R.drawable.brarudi
	),
	Company(
		id = 3,
		name = "Kinju",
		image = R.drawable.kinju_logo
	),
	Company(
		id = 4,
		name = "Sopatram",
		image = R.drawable.sopatram
	)
)

val tea = 	Product("prod_2", "The noir", "OTB", "Beverage",10.00, R.drawable.the)
