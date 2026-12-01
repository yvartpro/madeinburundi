package bi.mib.madeinburundi.api

import bi.mib.madeinburundi.BuildConfig
import bi.mib.madeinburundi.data.TokenStorage
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json


object ApiClient {
	private val jsonConfig = Json {
		ignoreUnknownKeys = true
		isLenient = true
		coerceInputValues = true
	}

	val client = HttpClient(CIO) {
		install(ContentNegotiation) {
			json(jsonConfig)
		}
		defaultRequest {
			url(BuildConfig.BASE_URL)
		}
	}

	val secureClient = HttpClient(CIO) {
		install(ContentNegotiation) {
			json(jsonConfig)
		}
		install(Auth) {
			bearer {
				loadTokens {
					TokenStorage.accessToken()?.let { access ->
						BearerTokens(accessToken = access, refreshToken = TokenStorage.refreshToken() ?: "")
					}
				}
				sendWithoutRequest { true }
			}
		}
		defaultRequest {
			url(BuildConfig.BASE_URL)
			// Fallback header for APIs that don't trigger Ktor Auth's challenge flow.
			TokenStorage.accessToken()?.let { header(HttpHeaders.Authorization, "Bearer $it") }
		}
	}
}
