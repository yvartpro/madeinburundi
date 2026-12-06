package bi.mib.madeinburundi.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object CartStorage {
	private const val FILE_NAME = "pannier.json"
	private val json = Json { ignoreUnknownKeys = true; isLenient = true }
	
	fun saveCart(context: Context, items: List<CartItem>): Boolean {
		return try {
			val data = json.encodeToString(items)
			context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE).use { it.write(data.toByteArray()) }
			true
		}catch(e: Exception) {
			e.printStackTrace()
			false
		}
	}
	
	fun loadCart(context: Context): List<CartItem> {
		return try{
			val data = context.openFileInput(FILE_NAME).bufferedReader().readText()
			json.decodeFromString(data)
		}catch(e: Exception){
			emptyList()
		}
	}

	fun clearCart(context: Context): Boolean {
		return try{
			val data = json.encodeToString(emptyList<CartItem>())
			context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE).use {
				it.write(data.toByteArray())
			}
			true
		}catch(e: Exception) {
			e.printStackTrace()
			false
		}
	}
}