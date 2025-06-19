package com.example.madeinburundi.ui.app.sections

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
					ProductCard(product, modifier = Modifier.weight(1f), onAddToCart)
				}
				if (rowItems.size == 1) {
					Spacer(modifier = Modifier.weight(1f))
				}
			}
		}
	}
}

@Composable
fun ProductCard(product: Product, modifier: Modifier = Modifier, onAddToCart: (product: Product) -> Unit) {
	val context = LocalContext.current
	val companies = remember { mutableStateListOf<Company>() }
	
	Card(
		modifier = modifier,
		shape = RoundedCornerShape(2.dp),
		colors = CardDefaults.cardColors(
			containerColor = Color.Transparent // Make background transparent
		),
		elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), // Remove elevation/shadow
		border = BorderStroke(Dp.Hairline, MaterialTheme.colorScheme.outlineVariant) // Add a thin border
		// For an even thinner border, you can use a very small Dp value e.g., 0.5.dp
		// border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
	) {
		Column(
			modifier = Modifier
				.padding(all = 8.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Image(
				painter = painterResource(product.imageRes),
				contentDescription = product.name,
				contentScale = ContentScale.Crop,
				modifier = Modifier
					.height(130.dp)
					.fillMaxWidth()
					.clip(RoundedCornerShape(6.dp)) // Keep image corners rounded if desired
			)
			
			Spacer(modifier = Modifier.height(6.dp))
			
			Text(
				text = product.name,
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.Medium,
				maxLines = 1,
				fontSize = 14.sp,
				overflow = TextOverflow.Ellipsis,
				//modifier = Modifier.heightIn(min = 40.dp)
			)
			
			if (product.companyName.isNotBlank()) {
				//Spacer(modifier = Modifier.height(2.dp))
				Text(
					text = product.companyName,
					fontSize = 12.sp,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					maxLines = 1,
					overflow = TextOverflow.Ellipsis
				)
			}
			
			Spacer(modifier = Modifier.height(2.dp))
			
			Text(
				text = "${product.price} Units",
				style = MaterialTheme.typography.bodyMedium,
				fontWeight = FontWeight.SemiBold,
				color = MaterialTheme.colorScheme.primary
			)
			
			Spacer(Modifier.height(6.dp))
			
			OutlinedButton(
				onClick = { 
					onAddToCart(product)
					companies.addAll(cp)
					val success = CompanyStore.saveCompany(context, companies)
					Toast.makeText(
						context,
						if (success) "Item added to Cart" else "Failed to add to Cart",
						Toast.LENGTH_SHORT
					).show()
				},
				modifier = Modifier.fillMaxWidth(),
				contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
				colors = ButtonDefaults.buttonColors(
					//containerColor = MaterialTheme.colorScheme.primary,
					containerColor = Color.Transparent,
					contentColor = MaterialTheme.colorScheme.primary
				)
			) {
				Text(
					"Add to Cart",
					style = MaterialTheme.typography.labelMedium
				)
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
