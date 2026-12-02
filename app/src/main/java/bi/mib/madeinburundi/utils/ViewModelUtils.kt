package bi.mib.madeinburundi.utils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.mib.madeinburundi.data.remote.ApiResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

fun <T> ViewModel.launchWithState(
	stateFlow: MutableStateFlow<UiState<T>>,
	toastViewModel: ToastViewModel? = null,
	position: String? = null,
	block: suspend () -> Result<ApiResponse<T>>,
	onSuccess: (T?) -> Unit = {},
	onFailure: (Throwable) -> Unit = {}
) {
	stateFlow.value = UiState(isLoading = true)
	viewModelScope.launch {
		block().fold(
			onSuccess = { response ->
				if (response.success == true) {
					stateFlow.value = UiState(message = response.message, data = response.data)
					if (!response.message.isNullOrEmpty()) {
						toastViewModel?.showToast(response.message, ToastType.SUCCESS, position)
					}
					onSuccess(response.data)
				} else {
					val errorMessage = parseApiError(response.error, response.message)
					stateFlow.value = UiState(error = errorMessage)
					toastViewModel?.showToast(errorMessage, ToastType.ERROR, position)
					onFailure(Exception(errorMessage))
				}
			},
			onFailure = { e ->
				val errorMessage = e.message ?: "Erreur inconnue"
				stateFlow.value = UiState(error = errorMessage)
				toastViewModel?.showToast(errorMessage, ToastType.ERROR, position)
				onFailure(e)
			}
		)
	}
}

fun <T> ViewModel.launchWithCache(
	stateFlow: MutableStateFlow<UiState<T>>,
	block: suspend () -> Result<ApiResponse<T>>,
	onSuccess: (T?) -> Unit = {},
	onFailure: (Throwable) -> Unit = {}
) {
	val currentData = stateFlow.value.data
	if (currentData == null) {
		stateFlow.value = UiState(isLoading = true)
	} else {
		stateFlow.value = UiState(isLoading = false, data = currentData)
	}

	viewModelScope.launch {
		block().fold(
			onSuccess = { response ->
				if (response.success == true) {
					stateFlow.value = UiState(message = response.message, data = response.data)
					onSuccess(response.data)
				} else {
					val errorMessage = parseApiError(response.error, response.message)
					if (currentData != null) {
						stateFlow.value = UiState(data = currentData, error = errorMessage)
					} else {
						stateFlow.value = UiState(error = errorMessage)
					}
					onFailure(Exception(errorMessage))
				}
			},
			onFailure = { e ->
				val errorMessage = e.message ?: "Erreur inconnue"
				if (currentData != null) {
					stateFlow.value = UiState(data = currentData, error = errorMessage)
				} else {
					stateFlow.value = UiState(error = errorMessage)
				}
				onFailure(e)
			}
		)
	}
}

fun parseApiError(errorElement: JsonElement?, fallback: String? = null): String {
	if (errorElement == null) return fallback ?: "Erreur inconnue"
	return try {
		when (errorElement) {
			is JsonObject -> when (val firstValue = errorElement.values.firstOrNull()) {
				is JsonArray -> firstValue.firstOrNull()?.jsonPrimitive?.contentOrNull
				is JsonPrimitive -> firstValue.contentOrNull
				else -> fallback
			} ?: fallback ?: "Erreur inconnue"

			is JsonArray -> errorElement.firstOrNull()?.jsonPrimitive?.contentOrNull ?: fallback ?: "Erreur inconnue"
			is JsonPrimitive -> errorElement.contentOrNull ?: fallback ?: "Erreur inconnue"
		}
	} catch (_: Exception) {
		fallback ?: "Erreur inconnue"
	}
}
