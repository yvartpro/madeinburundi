package bi.mib.madeinburundi.data.remote

import bi.mib.madeinburundi.data.local.AppPreferenceManager
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

fun provideHttpClient(prefs: AppPreferenceManager): HttpClient {
	return HttpClient(CIO) {
		install(ContentNegotiation) {
			json(Json {
				ignoreUnknownKeys = true
				prettyPrint = true
				isLenient = true
				coerceInputValues = true
			})
		}
		install(HttpTimeout) {
			requestTimeoutMillis = 60_000
			connectTimeoutMillis = 15_000
			socketTimeoutMillis = 60_000
		}
		install(Logging) {
			logger = Logger.SIMPLE
			level = LogLevel.INFO
		}
		defaultRequest {
			val token = prefs.cachedAccessToken()
			if (!token.isNullOrBlank()) {
				header(HttpHeaders.Authorization, "Bearer $token")
			}
		}
	}
}
