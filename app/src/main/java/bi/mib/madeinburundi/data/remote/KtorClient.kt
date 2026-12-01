package bi.mib.madeinburundi.data.remote

import bi.mib.madeinburundi.data.*
import bi.mib.madeinburundi.data.local.AppPreferenceManager
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject

class KtorClient(private val client: HttpClient, private val baseUrl: String) {
	private val json = Json { ignoreUnknownKeys = true; isLenient = true }

	private suspend inline fun <reified T> handleResponse(response: HttpResponse): ApiResponse<T> {
		val text = response.bodyAsText()
		return try {
			val element = json.parseToJsonElement(text)
			if (element is JsonObject && element.containsKey("success") && element.containsKey("data")) {
				json.decodeFromJsonElement<ApiResponse<T>>(element)
			} else {
				val data = json.decodeFromJsonElement<T>(element)
				ApiResponse(success = true, data = data)
			}
		} catch (e: Exception) {
			ApiResponse(success = false, message = "Erreur de sérialisation: ${e.message}")
		}
	}

	// Auth
	suspend fun googleLogin(idToken: String): ApiResponse<GoogleAuthResponse> {
		val resp = client.post("$baseUrl/auth/google/") {
			contentType(ContentType.Application.Json)
			setBody(GoogleAuthRequest(idToken))
		}
		return handleResponse(resp)
	}

	suspend fun getProfile(): ApiResponse<CustomerProfile> {
		val resp = client.get("$baseUrl/profile/") { contentType(ContentType.Application.Json) }
		return handleResponse(resp)
	}

	suspend fun updateProfile(request: ProfileUpdateRequest): ApiResponse<CustomerProfile> {
		val resp = client.patch("$baseUrl/profile/") {
			contentType(ContentType.Application.Json)
			setBody(request)
		}
		return handleResponse(resp)
	}

	// Products
	suspend fun getProducts(
		category: Int? = null, manufacturer: Int? = null,
		isFeatured: Boolean? = null, search: String? = null, ordering: String? = null
	): ApiResponse<List<Product>> {
		val resp = client.get("$baseUrl/products/") {
			category?.let { parameter("category", it) }
			manufacturer?.let { parameter("manufacturer", it) }
			isFeatured?.let { parameter("is_featured", it) }
			search?.takeIf { it.isNotBlank() }?.let { parameter("search", it) }
			ordering?.takeIf { it.isNotBlank() }?.let { parameter("ordering", it) }
		}
		return handleResponse(resp)
	}

	suspend fun getProduct(slug: String): ApiResponse<Product> {
		val resp = client.get("$baseUrl/products/$slug/")
		return handleResponse(resp)
	}

	// Categories
	suspend fun getCategories(search: String? = null): ApiResponse<List<Category>> {
		val resp = client.get("$baseUrl/categories/") {
			search?.takeIf { it.isNotBlank() }?.let { parameter("search", it) }
		}
		return handleResponse(resp)
	}

	// Manufacturers
	suspend fun getManufacturers(search: String? = null): ApiResponse<List<Manufacturer>> {
		val resp = client.get("$baseUrl/manufacturers/") {
			search?.takeIf { it.isNotBlank() }?.let { parameter("search", it) }
		}
		return handleResponse(resp)
	}

	suspend fun getManufacturer(slug: String): ApiResponse<Manufacturer> {
		val resp = client.get("$baseUrl/manufacturers/$slug/")
		return handleResponse(resp)
	}

	// Addresses
	suspend fun getAddresses(): ApiResponse<List<Address>> {
		val resp = client.get("$baseUrl/addresses/")
		return handleResponse(resp)
	}

	suspend fun createAddress(request: AddressRequest): ApiResponse<Address> {
		val resp = client.post("$baseUrl/addresses/") {
			contentType(ContentType.Application.Json)
			setBody(request)
		}
		return handleResponse(resp)
	}

	suspend fun updateAddress(id: Int, request: AddressRequest): ApiResponse<Address> {
		val resp = client.patch("$baseUrl/addresses/$id/") {
			contentType(ContentType.Application.Json)
			setBody(request)
		}
		return handleResponse(resp)
	}

	// Orders
	suspend fun getOrders(): ApiResponse<List<Order>> {
		val resp = client.get("$baseUrl/orders/")
		return handleResponse(resp)
	}

	suspend fun createOrder(request: CreateOrderRequest): ApiResponse<Order> {
		val resp = client.post("$baseUrl/orders/") {
			contentType(ContentType.Application.Json)
			setBody(request)
		}
		return handleResponse(resp)
	}

	suspend fun getOrder(id: Int): ApiResponse<Order> {
		val resp = client.get("$baseUrl/orders/$id/")
		return handleResponse(resp)
	}
}
