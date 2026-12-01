package bi.mib.madeinburundi.di

import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(appDeclaration: KoinAppDeclaration = {}) = startKoin {
	androidLogger()
	appDeclaration()
	modules(appModule, viewModelModule)
}
