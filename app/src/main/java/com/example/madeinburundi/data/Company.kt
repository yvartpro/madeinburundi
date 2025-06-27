package com.example.madeinburundi.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Company(
	val id: Int,
	@SerialName("company_name") val companyName: String,
	val logo : String? = null,
	val slogan: String? = null,
	@SerialName("established_year") val establishedYear: Int? = null
)
