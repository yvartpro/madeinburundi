package com.example.madeinburundi.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class Product(
	val id: Int,
	val company: Company,
	@SerialName("product_name") val name: String,
	val category: String,
	val price: Double,
	@SerialName("product_photo") val image: String? = null
)

@Serializable
data class Company(
	val id: Int,
	@SerialName("company_name") val companyName: String,
	val logo : String? = null,
	val slogan: String? = null,
	@SerialName("established_year") val establishedYear: Int? = null
)

@Serializable
data class UserRegister(
	@SerialName("full_name") val fullName : String,
	@SerialName("phone_number") val phoneNumber:String,
	val password: String
)

@Serializable
data class UserLogin(
	@SerialName("phone_number") val phoneNumber: String,
	val password: String
)

@Serializable
data class Token(
	val access: String,
	val refresh: String
)