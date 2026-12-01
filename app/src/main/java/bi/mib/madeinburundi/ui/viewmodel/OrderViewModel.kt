package bi.mib.madeinburundi.ui.viewmodel

import androidx.lifecycle.ViewModel
import bi.mib.madeinburundi.data.CreateOrderRequest
import bi.mib.madeinburundi.data.Order
import bi.mib.madeinburundi.data.repo.OrderRepo
import bi.mib.madeinburundi.utils.ToastViewModel
import bi.mib.madeinburundi.utils.UiState
import bi.mib.madeinburundi.utils.launchWithState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class OrderViewModel(
	private val orderRepo: OrderRepo,
	private val toastViewModel: ToastViewModel
) : ViewModel() {
	private val _ordersState = MutableStateFlow(UiState<List<Order>>())
	val ordersState = _ordersState.asStateFlow()

	private val _createOrderState = MutableStateFlow(UiState<Order>())
	val createOrderState = _createOrderState.asStateFlow()

	fun loadOrders() {
		launchWithState(_ordersState, block = { orderRepo.getOrders() })
	}

	fun createOrder(request: CreateOrderRequest, onSuccess: (Order?) -> Unit = {}) {
		launchWithState(_createOrderState, toastViewModel = toastViewModel, onSuccess = onSuccess, block = {
			orderRepo.createOrder(request)
		})
	}
}
