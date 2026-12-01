package bi.mib.madeinburundi.data

import bi.mib.madeinburundi.api.ApiClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

object CategoryRepo {
	suspend fun getCategories(search: String? = null): List<Category> {
		return try {
			ApiClient.client.get("categories/") {
				search?.takeIf { it.isNotBlank() }?.let { parameter("search", it) }
			}.body()
		} catch (e: Exception) {
			emptyList()
		}
	}
}
