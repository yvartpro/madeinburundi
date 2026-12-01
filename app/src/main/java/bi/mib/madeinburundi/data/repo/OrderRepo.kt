package bi.mib.madeinburundi.data.repo

import bi.mib.madeinburundi.data.CreateOrderRequest
import bi.mib.madeinburundi.data.Order
import bi.mib.madeinburundi.data.remote.ApiResponse
import bi.mib.madeinburundi.data.remote.KtorClient
import bi.mib.madeinburundi.utils.safeApiCall

interface OrderRepo {
	suspend fun getOrders(): Result<ApiResponse<List<Order>>>
	suspend fun createOrder(request: CreateOrderRequest): Result<ApiResponse<Order>>
	suspend fun getOrder(id: Int): Result<ApiResponse<Order>>
}

class OrderRepoImpl(private val client: KtorClient) : OrderRepo {
	override suspend fun getOrders() = safeApiCall { client.getOrders() }
	override suspend fun createOrder(request: CreateOrderRequest) = safeApiCall { client.createOrder(request) }
	override suspend fun getOrder(id: Int) = safeApiCall { client.getOrder(id) }
}
