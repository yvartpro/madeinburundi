package com.example.madeinburundi.data

import com.example.madeinburundi.ui.app.sections.Product
import kotlinx.serialization.Serializable

@Serializable
data class CartItem(
	val id: String,
	val prodId: String,
	val product: Product,
	val quantity: Int
)

