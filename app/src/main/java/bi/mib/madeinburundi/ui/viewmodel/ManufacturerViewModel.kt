package bi.mib.madeinburundi.ui.viewmodel

import androidx.lifecycle.ViewModel
import bi.mib.madeinburundi.data.Manufacturer
import bi.mib.madeinburundi.data.repo.ManufacturerRepo
import bi.mib.madeinburundi.utils.UiState
import bi.mib.madeinburundi.utils.launchWithState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ManufacturerViewModel(private val manufacturerRepo: ManufacturerRepo) : ViewModel() {
	private val _manufacturersState = MutableStateFlow(UiState<List<Manufacturer>>())
	val manufacturersState = _manufacturersState.asStateFlow()

	private val _manufacturerState = MutableStateFlow(UiState<Manufacturer>())
	val manufacturerState = _manufacturerState.asStateFlow()

	fun loadManufacturers(search: String? = null) {
		launchWithState(_manufacturersState, block = { manufacturerRepo.getManufacturers(search) })
	}

	fun loadManufacturer(slug: String) {
		launchWithState(_manufacturerState, block = { manufacturerRepo.getManufacturer(slug) })
	}
}
