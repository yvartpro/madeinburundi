package bi.mib.madeinburundi.ui.viewmodel

import androidx.lifecycle.ViewModel
import bi.mib.madeinburundi.data.Category
import bi.mib.madeinburundi.data.repo.CategoryRepo
import bi.mib.madeinburundi.utils.UiState
import bi.mib.madeinburundi.utils.launchWithState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class CategoryViewModel(private val categoryRepo: CategoryRepo) : ViewModel() {
	private val _categoriesState = MutableStateFlow(UiState<List<Category>>())
	val categoriesState = _categoriesState.asStateFlow()

	fun loadCategories(search: String? = null) {
		launchWithState(_categoriesState, block = { categoryRepo.getCategories(search) })
	}
}
