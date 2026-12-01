package bi.mib.madeinburundi.utils

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ToastType { SUCCESS, INFO, ERROR }

class ToastViewModel : ViewModel() {
	private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

	private val _toastVisible = MutableStateFlow(false)
	val toastVisible = _toastVisible.asStateFlow()

	private val _toastMessage = MutableStateFlow("")
	val toastMessage = _toastMessage.asStateFlow()

	private val _toastType = MutableStateFlow(ToastType.SUCCESS)
	val toastType = _toastType.asStateFlow()

	private val _position = MutableStateFlow<String?>("bottom")
	val position = _position.asStateFlow()

	private var dismissalJob: Job? = null

	fun showToast(message: String, type: ToastType, pos: String? = null) {
		if (_toastVisible.value && _toastMessage.value == message && _toastType.value == type && _position.value == (pos ?: "bottom")) return
		_toastMessage.value = message
		_position.value = pos ?: "bottom"
		_toastType.value = type
		_toastVisible.value = true
		dismissalJob?.cancel()
		dismissalJob = scope.launch {
			delay(3000)
			_toastVisible.value = false
			_toastMessage.value = ""
		}
	}

	override fun onCleared() {
		super.onCleared()
		dismissalJob?.cancel()
		_toastVisible.value = false
	}
}
