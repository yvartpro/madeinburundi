package bi.mib.madeinburundi.utils

import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.SerializationException
import kotlin.coroutines.cancellation.CancellationException

suspend fun <T> safeApiCall(apiCall: suspend () -> T): Result<T> {
	return try {
		Result.success(apiCall())
	} catch (e: ResponseException) {
		val body = try {
			e.response.bodyAsText()
		} catch (_: Exception) {
			""
		}
		val message = when {
			body.trim().startsWith("<!DOCTYPE", true) || body.trim().startsWith("<html", true) ->
				handleHttpStatus(e.response.status.value)
			else -> extractErrorMessage(body) ?: handleHttpStatus(e.response.status.value)
		}
		Result.failure(Exception(message))
	} catch (e: HttpRequestTimeoutException) {
		Result.failure(Exception("La requête a expiré. Vérifiez votre connexion."))
	} catch (e: ConnectTimeoutException) {
		Result.failure(Exception("Délai de connexion dépassé. Serveur indisponible."))
	} catch (e: SocketTimeoutException) {
		Result.failure(Exception("Délai réseau dépassé."))
	} catch (e: SerializationException) {
		Result.failure(Exception("Erreur de traitement des données."))
	} catch (e: Throwable) {
		if (e is CancellationException) throw e
		val msg = e.message ?: ""
		val userMessage = when {
			msg.contains("Unable to resolve host", true) ||
				msg.contains("No address associated", true) ||
				msg.contains("Network is unreachable", true) ||
				msg.contains("ConnectException", true) ||
				msg.contains("UnresolvedAddressException", true) ||
				msg.contains("SocketException", true) -> "Pas de connexion internet."
			else -> "Une erreur inattendue s'est produite."
		}
		Result.failure(Exception(userMessage))
	}
}

private fun handleHttpStatus(statusCode: Int): String = when (statusCode) {
	400 -> "Requête invalide."
	401 -> "Session expirée. Veuillez vous reconnecter."
	403 -> "Accès refusé."
	404 -> "Ressource introuvable."
	429 -> "Trop de requêtes. Veuillez patienter."
	in 500..599 -> "Serveur indisponible. Réessayez plus tard."
	else -> "Erreur réseau ($statusCode)"
}

fun extractErrorMessage(json: String): String? = try {
	val detailRegex = Regex("\"detail\"\\s*:\\s*\"([^\"]+)\"")
	val messageRegex = Regex("\"message\"\\s*:\\s*\"([^\"]+)\"")
	val errorRegex = Regex("\"error\"\\s*:\\s*\"([^\"]+)\"")
	detailRegex.find(json)?.groupValues?.get(1)
		?: messageRegex.find(json)?.groupValues?.get(1)
		?: errorRegex.find(json)?.groupValues?.get(1)
} catch (_: Exception) {
	null
}
