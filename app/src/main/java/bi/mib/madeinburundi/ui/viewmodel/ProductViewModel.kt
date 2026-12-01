package bi.mib.madeinburundi.ui.viewmodel

import androidx.lifecycle.ViewModel
import bi.mib.madeinburundi.data.Product
import bi.mib.madeinburundi.data.repo.ProductRepo
import bi.mib.madeinburundi.utils.UiState
import bi.mib.madeinburundi.utils.launchWithState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProductViewModel(private val productRepo: ProductRepo) : ViewModel() {
	private val _productsState = MutableStateFlow(UiState<List<Product>>())
	val productsState = _productsState.asStateFlow()

	private val _featuredState = MutableStateFlow(UiState<List<Product>>())
	val featuredState = _featuredState.asStateFlow()

	private val _productDetailState = MutableStateFlow(UiState<Product>())
	val productDetailState = _productDetailState.asStateFlow()

	fun loadProducts(
		category: Int? = null, manufacturer: Int? = null,
		search: String? = null, ordering: String? = null
	) {
		launchWithState(_productsState, block = { productRepo.getProducts(category, manufacturer, null, search, ordering) })
	}

	fun loadFeatured() {
		launchWithState(_featuredState, block = { productRepo.getProducts(isFeatured = true) })
	}

	fun loadProduct(slug: String) {
		launchWithState(_productDetailState, block = { productRepo.getProduct(slug) })
	}
}
