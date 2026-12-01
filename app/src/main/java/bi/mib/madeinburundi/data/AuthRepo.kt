package bi.mib.madeinburundi.data

import bi.mib.madeinburundi.api.ApiClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

object AuthRepo {
	/**
	 * Signs in with a Google ID token, as supported by the mobile API.
	 * Persists the bearer token when the API returns one.
	 */
	suspend fun loginWithGoogle(idToken: String): Boolean {
		return try {
			val resp = ApiClient.client.post("auth/google/") {
				contentType(ContentType.Application.Json)
				setBody(GoogleAuthRequest(idToken))
			}
			if (resp.status == HttpStatusCode.OK || resp.status == HttpStatusCode.Created) {
				persistTokenIfPresent(resp)
				true
			} else {
				false
			}
		} catch (e: Exception) {
			false
		}
	}

	// Legacy phone/password flow. The current mobile API does not expose these
	// endpoints yet; keep them until the auth screen moves to Google sign-in.
	suspend fun registerUser(fullName: String, phoneNumber: String, password: String): Boolean {
		return try {
			val resp = ApiClient.client.post("register/") {
				contentType(ContentType.Application.Json)
				setBody(UserRegister(fullName, phoneNumber, password))
			}
			resp.status == HttpStatusCode.Created || resp.status == HttpStatusCode.OK
		} catch (e: Exception) {
			false
		}
	}

	suspend fun loginUser(phoneNumber: String, password: String): Token {
		return try {
			val resp = ApiClient.client.post("token/") {
				contentType(ContentType.Application.Json)
				setBody(UserLogin(phoneNumber, password))
			}
			if (resp.status == HttpStatusCode.OK || resp.status == HttpStatusCode.Created) {
				val token: Token = resp.body()
				if (token.access.isNotBlank()) TokenStorage.save(token)
				token
			} else {
				Token("", "")
			}
		} catch (e: Exception) {
			Token("", "")
		}
	}

	private suspend fun persistTokenIfPresent(resp: io.ktor.client.statement.HttpResponse) {
		runCatching { resp.body<Token>() }
			.getOrNull()
			?.takeIf { it.access.isNotBlank() }
			?.let(TokenStorage::save)
	}
}
