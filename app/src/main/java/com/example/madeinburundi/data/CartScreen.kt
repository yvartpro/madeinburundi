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
				Text("${item.name} -${item.quantity} x ${item.price}")
			}
		}
		Button(onClick = {
			val newItem = CartItem(
				id = UUID.randomUUID().toString(),
				name = "Orange fraiche",
				price = 200.00,
				companyId = 2,
				category = "Food",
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
	}
}