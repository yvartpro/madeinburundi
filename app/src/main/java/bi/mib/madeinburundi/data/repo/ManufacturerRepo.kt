package bi.mib.madeinburundi.data.repo

import bi.mib.madeinburundi.data.Manufacturer
import bi.mib.madeinburundi.data.remote.ApiResponse
import bi.mib.madeinburundi.data.remote.KtorClient
import bi.mib.madeinburundi.utils.safeApiCall

interface ManufacturerRepo {
	suspend fun getManufacturers(search: String? = null): Result<ApiResponse<List<Manufacturer>>>
	suspend fun getManufacturer(slug: String): Result<ApiResponse<Manufacturer>>
}

class ManufacturerRepoImpl(private val client: KtorClient) : ManufacturerRepo {
	override suspend fun getManufacturers(search: String?) = safeApiCall { client.getManufacturers(search) }
	override suspend fun getManufacturer(slug: String) = safeApiCall { client.getManufacturer(slug) }
}
