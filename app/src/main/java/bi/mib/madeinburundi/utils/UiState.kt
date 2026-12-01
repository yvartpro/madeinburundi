package bi.mib.madeinburundi.utils

data class UiState<T>(
	val isLoading: Boolean = false,
	val message: String? = null,
	val error: String? = null,
	val data: T? = null
)
