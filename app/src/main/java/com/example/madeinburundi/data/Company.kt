package com.example.madeinburundi.data

import androidx.annotation.DrawableRes

data class Company(
	val id: Int,
	val name: String,
	@DrawableRes val image: Int,
	val slogan: String? = null,
	val establishedYear: Int? = null
)