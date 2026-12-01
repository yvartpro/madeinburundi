package bi.mib.madeinburundi.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import bi.mib.madeinburundi.data.CustomerProfile
import bi.mib.madeinburundi.data.GoogleAuthResponse
import bi.mib.madeinburundi.data.repo.AuthRepo
import bi.mib.madeinburundi.utils.ToastViewModel
import bi.mib.madeinburundi.utils.UiState
import bi.mib.madeinburundi.utils.launchWithState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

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
			block = { authRepo.googleLogin(idToken) },
			onSuccess = { fetchProfile() }
		)
	}

	fun fetchProfile() {
		launchWithState(
			stateFlow = _profileState,
			block = { authRepo.getProfile() }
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
