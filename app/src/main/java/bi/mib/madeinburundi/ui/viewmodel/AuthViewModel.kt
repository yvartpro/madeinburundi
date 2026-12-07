package bi.mib.madeinburundi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.mib.madeinburundi.data.CustomerProfile
import bi.mib.madeinburundi.data.GoogleAuthResponse
import bi.mib.madeinburundi.data.ProfileUpdateRequest
import bi.mib.madeinburundi.data.repo.AuthRepo
import bi.mib.madeinburundi.utils.ToastViewModel
import bi.mib.madeinburundi.utils.UiState
import bi.mib.madeinburundi.utils.parseApiError
import bi.mib.madeinburundi.utils.launchWithState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(
	private val authRepo: AuthRepo,
	private val toastViewModel: ToastViewModel
) : ViewModel() {
	val isLoggedIn = authRepo.tokenFlow
		.map { !it.isNullOrBlank() }
		.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), authRepo.getToken() != null)

	val currentUser = authRepo.userFlow
		.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

	private val _authState = MutableStateFlow(UiState<GoogleAuthResponse>())
	val authState = _authState.asStateFlow()

	private val _profileState = MutableStateFlow(UiState<CustomerProfile>())
	val profileState = _profileState.asStateFlow()

	fun googleLogin(idToken: String) {
		launchWithState(
			stateFlow = _authState,
			toastViewModel = toastViewModel,
			position = "top",
			block = { authRepo.googleLogin(idToken) }
		)
	}

	fun fetchProfile() {
		viewModelScope.launch {
			authRepo.getProfile().fold(
				onSuccess = { response ->
					if (response.success == true) {
						_profileState.value = UiState(data = response.data, message = response.message)
					} else {
						_profileState.value = UiState(
							data = _profileState.value.data,
							error = parseApiError(response.error, response.message)
						)
					}
				},
				onFailure = { error ->
					_profileState.value = UiState(
						data = _profileState.value.data,
						error = error.message ?: "Impossible d'actualiser le profil."
					)
				}
			)
		}
	}

	fun showAuthError(message: String) {
		_authState.value = UiState(error = message)
	}

	fun updateProfile(request: ProfileUpdateRequest, onSuccess: () -> Unit = {}) {
		launchWithState(
			stateFlow = _profileState,
			toastViewModel = toastViewModel,
			block = { authRepo.updateProfile(request) },
			onSuccess = { onSuccess() }
		)
	}

	fun logout() {
		authRepo.clearSession()
		resetStates()
	}

	fun resetStates() {
		_authState.value = UiState()
		_profileState.value = UiState()
	}
}
