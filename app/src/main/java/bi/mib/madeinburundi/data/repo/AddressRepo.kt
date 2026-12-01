package bi.mib.madeinburundi.data.repo

import bi.mib.madeinburundi.data.Address
import bi.mib.madeinburundi.data.AddressRequest
import bi.mib.madeinburundi.data.remote.ApiResponse
import bi.mib.madeinburundi.data.remote.KtorClient
import bi.mib.madeinburundi.utils.safeApiCall

interface AddressRepo {
	suspend fun getAddresses(): Result<ApiResponse<List<Address>>>
	suspend fun createAddress(request: AddressRequest): Result<ApiResponse<Address>>
	suspend fun updateAddress(id: Int, request: AddressRequest): Result<ApiResponse<Address>>
}

class AddressRepoImpl(private val client: KtorClient) : AddressRepo {
	override suspend fun getAddresses() = safeApiCall { client.getAddresses() }
	override suspend fun createAddress(request: AddressRequest) = safeApiCall { client.createAddress(request) }
	override suspend fun updateAddress(id: Int, request: AddressRequest) = safeApiCall { client.updateAddress(id, request) }
}
