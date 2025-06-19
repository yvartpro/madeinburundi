package com.example.madeinburundi.data

import kotlinx.serialization.Serializable

@Serializable
data class CartItem(
	val id: String,
	val name: String,
	val companyId: Int,
	val price: Double,
	val category: String,
	val quantity: Int
)