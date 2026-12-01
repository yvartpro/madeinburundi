package bi.mib.madeinburundi.data.repo

import bi.mib.madeinburundi.data.Product
import bi.mib.madeinburundi.data.remote.ApiResponse
import bi.mib.madeinburundi.data.remote.KtorClient
import bi.mib.madeinburundi.utils.safeApiCall

interface ProductRepo {
	suspend fun getProducts(
		category: Int? = null, manufacturer: Int? = null,
		isFeatured: Boolean? = null, search: String? = null, ordering: String? = null
	): Result<ApiResponse<List<Product>>>
	suspend fun getProduct(slug: String): Result<ApiResponse<Product>>
}

class ProductRepoImpl(private val client: KtorClient) : ProductRepo {
	override suspend fun getProducts(
		category: Int?, manufacturer: Int?, isFeatured: Boolean?, search: String?, ordering: String?
	) = safeApiCall { client.getProducts(category, manufacturer, isFeatured, search, ordering) }

	override suspend fun getProduct(slug: String) = safeApiCall { client.getProduct(slug) }
}
