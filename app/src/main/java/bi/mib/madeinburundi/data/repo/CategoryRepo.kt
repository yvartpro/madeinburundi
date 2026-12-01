package bi.mib.madeinburundi.data.repo

import bi.mib.madeinburundi.data.Category
import bi.mib.madeinburundi.data.remote.ApiResponse
import bi.mib.madeinburundi.data.remote.KtorClient
import bi.mib.madeinburundi.utils.safeApiCall

interface CategoryRepo {
	suspend fun getCategories(search: String? = null): Result<ApiResponse<List<Category>>>
}

class CategoryRepoImpl(private val client: KtorClient) : CategoryRepo {
	override suspend fun getCategories(search: String?) = safeApiCall { client.getCategories(search) }
}
