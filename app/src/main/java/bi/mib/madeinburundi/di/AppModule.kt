package bi.mib.madeinburundi.di

import bi.mib.madeinburundi.BuildConfig
import bi.mib.madeinburundi.data.local.AppPreferenceManager
import bi.mib.madeinburundi.data.remote.KtorClient
import bi.mib.madeinburundi.data.remote.provideHttpClient
import bi.mib.madeinburundi.data.repo.*
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appModule = module {
	single { AppPreferenceManager(androidContext()) }
	single { provideHttpClient(get()) }
	single { KtorClient(get(), BuildConfig.BASE_URL.trimEnd('/')) }

	single<AuthRepo> { AuthRepoImpl(get(), get()) }
	single<ProductRepo> { ProductRepoImpl(get()) }
	single<CategoryRepo> { CategoryRepoImpl(get()) }
	single<ManufacturerRepo> { ManufacturerRepoImpl(get()) }
	single<OrderRepo> { OrderRepoImpl(get()) }
	single<AddressRepo> { AddressRepoImpl(get()) }
}
