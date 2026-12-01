package bi.mib.madeinburundi.data.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ApiResponse<T>(
	val success: Boolean? = null,
	val message: String? = null,
	val data: T? = null,
	val error: JsonElement? = null
)
