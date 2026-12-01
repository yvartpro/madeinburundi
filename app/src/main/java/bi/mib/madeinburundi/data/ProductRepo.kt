package bi.mib.madeinburundi.data

import bi.mib.madeinburundi.api.ApiClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

object ProductRepo {
	suspend fun getProducts(
		categoryId: Int? = null,
		manufacturerId: Int? = null,
		featured: Boolean? = null,
		search: String? = null
	): List<Product> {
		return try {
			ApiClient.client.get("products/") {
				categoryId?.let { parameter("category", it) }
				manufacturerId?.let { parameter("manufacturer", it) }
				featured?.let { parameter("is_featured", it) }
				search?.takeIf { it.isNotBlank() }?.let { parameter("search", it) }
			}.body()
		} catch (e: Exception) {
			emptyList()
		}
	}

	suspend fun getProduct(slug: String): Product? {
		return try {
			ApiClient.client.get("products/$slug/").body()
		} catch (e: Exception) {
			null
		}
	}
}
