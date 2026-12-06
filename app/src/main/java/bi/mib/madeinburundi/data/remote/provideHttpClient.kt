package bi.mib.madeinburundi.data.remote

import bi.mib.madeinburundi.data.local.AppPreferenceManager
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.client.plugins.plugin
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json

fun provideHttpClient(prefs: AppPreferenceManager): HttpClient {
	val client = HttpClient(CIO) {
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
	}

	// The API uses Django REST Framework token authentication (Authorization: Token).
	// Read the persisted token per request so it works immediately after login
	// and after a cold start.
	client.plugin(HttpSend).intercept { request ->
		val token = prefs.accessTokenFlow.first()
		if (!token.isNullOrBlank()) {
			request.headers.remove(HttpHeaders.Authorization)
			request.headers.append(HttpHeaders.Authorization, "Token $token")
		}
		execute(request)
	}

	return client
}
