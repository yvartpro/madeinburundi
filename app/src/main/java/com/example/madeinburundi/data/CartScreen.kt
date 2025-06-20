package com.example.madeinburundi.data

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.madeinburundi.R
import com.example.madeinburundi.ui.app.sections.Product
import java.util.UUID

@Composable
fun CartScreen() {
	val context = LocalContext.current
	val cartItems = remember { mutableStateListOf<CartItem>() }
	val err = remember { mutableStateOf("") }
	
	//load cart on start
	LaunchedEffect(Unit) {
		cartItems.clear()
		cartItems.addAll(CartStorage.loadCart(context))
	}
	Column {
		LazyColumn {
			items(cartItems) { item ->
				Text("${item.product.name} -${item.quantity}")
			}
		}
		Button(onClick = {
			val newItem = CartItem(
				id = UUID.randomUUID().toString(),
				prodId = "prod_1",
				product = Product("prod_1", "The noir", "OTB", "Beverage",10.00, R.drawable.the),
				quantity = 3
			)
			cartItems.add(newItem)
			val success = CartStorage.saveCart(context,cartItems)
			Toast.makeText(
				context,
				if (success) "Item added to Cart" else "Failed to add to Cart",
				Toast.LENGTH_SHORT
			).show()
		}) {
			Text("Add to cart")
		}
		Button ( onClick = {
				val success = CartStorage.clearCart(context)
				Toast.makeText(
					context,
					if (success) "Cart cleared" else "Failed to clear Cart",
					Toast.LENGTH_SHORT
				).show()
			}
		) {
		Text("Clear Cart")
		
	}
	}
}