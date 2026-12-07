package bi.mib.madeinburundi.data.remote

import bi.mib.madeinburundi.data.*
import bi.mib.madeinburundi.data.local.AppPreferenceManager
import bi.mib.madeinburundi.utils.Logger
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.*
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.decodeFromJsonElement

class KtorClient(private val client: HttpClient, private val baseUrl: String) {
	private val json = Json { ignoreUnknownKeys = true; isLenient = true }

	private suspend inline fun <reified T> handleResponse(
		response: HttpResponse,
		debugLogTag: String? = null
	): ApiResponse<T> {
		val text = response.bodyAsText()
		val element = runCatching { json.parseToJsonElement(text) }.getOrNull()
		if (debugLogTag != null) {
			val safeResponse = element?.redactSensitiveFields()?.toString()
				?: summarizeNonJsonResponse(text)
			val truncatedResponse = safeResponse.take(3500) +
				if (safeResponse.length > 3500) "…[truncated]" else ""
			Logger.d(
				debugLogTag,
				"HTTP ${response.status.value} content-type=${response.headers[HttpHeaders.ContentType]} " +
					"response=$truncatedResponse"
			)
		}

		if (element == null) {
			return ApiResponse(success = false, message = "Réponse vide ou invalide du serveur.")
		}

		if (!response.status.isSuccess()) {
			val message = when (element) {
				is JsonObject -> listOf("message", "detail", "error")
					.firstNotNullOfOrNull { key -> element[key]?.errorMessageText() }
					?: element.errorMessageText()
					?: "Erreur HTTP ${response.status.value}"
				else -> text.takeIf { it.isNotBlank() } ?: "Erreur HTTP ${response.status.value}"
			}
			return ApiResponse(success = false, message = message, error = element)
		}

		return try {
			if (element is JsonObject &&
				listOf("success", "data", "message", "error").any { element.containsKey(it) }
			) {
				json.decodeFromJsonElement<ApiResponse<T>>(element)
			} else {
				ApiResponse(success = true, data = json.decodeFromJsonElement(element))
			}
		} catch (e: Exception) {
			ApiResponse(success = false, message = "Erreur de sérialisation: ${e.message}")
		}
	}

	private fun JsonElement.errorMessageText(): String? = when (this) {
		is JsonPrimitive -> contentOrNull
		is JsonArray -> firstOrNull()?.errorMessageText()
		is JsonObject -> values.firstNotNullOfOrNull { it.errorMessageText() }
	}

	private fun JsonElement.redactSensitiveFields(fieldName: String? = null): JsonElement {
		if (fieldName?.lowercase()?.let { it in SENSITIVE_LOG_FIELDS } == true) {
			return JsonPrimitive("[redacted]")
		}
		return when (this) {
			is JsonObject -> JsonObject(entries.associate { (key, value) ->
				key to value.redactSensitiveFields(key)
			})
			is JsonArray -> JsonArray(map { it.redactSensitiveFields() })
			else -> this
		}
	}

	private fun summarizeNonJsonResponse(body: String): String {
		if (body.contains("<html", ignoreCase = true) || body.contains("<!doctype", ignoreCase = true)) {
			fun htmlField(name: String): String? {
				val pattern = Regex(
					"""<th[^>]*>\s*$name:\s*</th>\s*<td[^>]*>(.*?)</td>""",
					setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
				)
				return pattern.find(body)?.groupValues?.getOrNull(1)?.let(::plainHtmlText)
			}

			val title = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
				.find(body)?.groupValues?.getOrNull(1)?.let(::plainHtmlText)
			val diagnostic = listOfNotNull(
				title?.takeIf { it.isNotBlank() }?.let { "title=$it" },
				htmlField("Exception Type")?.let { "exception_type=$it" },
				htmlField("Exception Value")?.let { "exception_value=$it" }
			).joinToString(" | ")
			return "<HTML error, ${body.length} characters>${if (diagnostic.isBlank()) "" else " $diagnostic"}"
		}

		val excerpt = plainHtmlText(body).take(500)
		return "<non-JSON response, ${body.length} characters>${if (excerpt.isBlank()) "" else " excerpt=$excerpt"}"
	}

	private fun plainHtmlText(value: String): String = Regex("<[^>]+>")
		.replace(value, " ")
		.replace("&nbsp;", " ")
		.replace("&quot;", "\"")
		.replace("&#x27;", "'")
		.replace("&#39;", "'")
		.replace("&lt;", "<")
		.replace("&gt;", ">")
		.replace("&amp;", "&")
		.replace(Regex("\\s+"), " ")
		.trim()

	private companion object {
		val SENSITIVE_LOG_FIELDS = setOf(
			"token", "access", "refresh", "authorization", "email", "phone", "phone_number",
			"recipient_name", "first_name", "last_name", "profile_picture", "customer_notes",
			"address", "delivery_address", "user", "client", "province", "commune", "zone",
			"colline", "details"
		)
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
		Logger.d(
			"order.create",
			"POST /orders/ address_id=${request.addressId} " +
				"items=${request.items.joinToString { "${it.productId}x${it.quantity}" }}"
		)
		val resp = client.post("$baseUrl/orders/") {
			contentType(ContentType.Application.Json)
			setBody(request)
		}
		return handleResponse(resp, debugLogTag = "order.create")
	}

	suspend fun getOrder(id: Int): ApiResponse<Order> {
		val resp = client.get("$baseUrl/orders/$id/")
		return handleResponse(resp)
	}
}
