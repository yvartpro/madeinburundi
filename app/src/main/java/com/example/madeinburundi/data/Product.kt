package com.example.madeinburundi.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Product(
    val id: String,
    val company: Company,
    @SerialName("product_name") val name: String,
    val category: String,
    val price: Double,
    @SerialName("product_photo") val image: String? = null
)