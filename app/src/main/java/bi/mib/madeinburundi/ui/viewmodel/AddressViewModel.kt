package bi.mib.madeinburundi.ui.viewmodel

import androidx.lifecycle.ViewModel
import bi.mib.madeinburundi.data.Address
import bi.mib.madeinburundi.data.AddressRequest
import bi.mib.madeinburundi.data.repo.AddressRepo
import bi.mib.madeinburundi.utils.ToastViewModel
import bi.mib.madeinburundi.utils.UiState
import bi.mib.madeinburundi.utils.launchWithState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AddressViewModel(
	private val addressRepo: AddressRepo,
	private val toastViewModel: ToastViewModel
) : ViewModel() {
	private val _addressesState = MutableStateFlow(UiState<List<Address>>())
	val addressesState = _addressesState.asStateFlow()

	private val _createState = MutableStateFlow(UiState<Address>())
	val createState = _createState.asStateFlow()

	fun loadAddresses() {
		launchWithState(_addressesState, block = { addressRepo.getAddresses() })
	}

	fun createAddress(request: AddressRequest, onSuccess: (Address?) -> Unit = {}) {
		launchWithState(
			stateFlow = _createState,
			toastViewModel = toastViewModel,
			onSuccess = { createdAddress ->
				loadAddresses()
				onSuccess(createdAddress)
			},
			block = { addressRepo.createAddress(request) }
		)
	}
}
