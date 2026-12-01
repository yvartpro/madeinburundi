package bi.mib.madeinburundi.data

import bi.mib.madeinburundi.api.ApiClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

/**
 * Manufacturer endpoints are exposed as "companies" in the UI.
 */
object CompanyRepo {
	suspend fun getCompanies(search: String? = null): List<Manufacturer> {
		return try {
			ApiClient.client.get("manufacturers/") {
				search?.takeIf { it.isNotBlank() }?.let { parameter("search", it) }
			}.body()
		} catch (e: Exception) {
			emptyList()
		}
	}

	suspend fun getCompany(slug: String): Manufacturer? {
		return try {
			ApiClient.client.get("manufacturers/$slug/").body()
		} catch (e: Exception) {
			null
		}
	}
}
