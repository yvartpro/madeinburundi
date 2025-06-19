package com.example.madeinburundi.data

import android.content.Context
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.madeinburundi.R
import io.ktor.utils.io.core.toByteArray
import io.ktor.utils.io.core.use
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object CartStorage {
	private const val FILE_NAME = "cart.json"
	
	fun saveCart(context: Context, items: List<CartItem>): Boolean {
		return try {
			val json = Json.encodeToString(items)
			context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE).use { it.write(json.toByteArray()) }
			true
		}catch(e: Exception) {
			e.printStackTrace()
			false
		}
	}
	
	
	fun loadCart(context: Context): List<CartItem> {
		return try{
			val json = context.openFileInput(FILE_NAME).bufferedReader().readText()
			Json.decodeFromString(json)
		}catch(e: Exception){
			emptyList()
		}
	}
}

object CompanyStore {
	private const val FILE_NAME = "company.json"
	
	fun saveCompany(context: Context, items: SnapshotStateList<Company>): Boolean {
		return try {
			val json = Json.encodeToString(items)
			context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE).use { it.write(json.toByteArray()) }
			true
		}catch(e: Exception) {
			e.printStackTrace()
			false
		}
}
}
val companies = listOf(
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