package bi.mib.madeinburundi.di

import bi.mib.madeinburundi.ui.viewmodel.*
import bi.mib.madeinburundi.utils.ToastViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
	viewModel { AuthViewModel(get(), get()) }
	viewModel { ProductViewModel(get()) }
	viewModel { CategoryViewModel(get()) }
	viewModel { ManufacturerViewModel(get()) }
	viewModel { OrderViewModel(get(), get()) }
	viewModel { AddressViewModel(get(), get()) }
	single { ToastViewModel() }
}
