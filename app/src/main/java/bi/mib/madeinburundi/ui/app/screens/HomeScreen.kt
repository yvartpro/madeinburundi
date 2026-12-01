package bi.mib.madeinburundi.ui.app.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import bi.mib.madeinburundi.data.Product
import bi.mib.madeinburundi.ui.app.sections.CategoryRow
import bi.mib.madeinburundi.ui.app.sections.ProductImageRow
import bi.mib.madeinburundi.ui.app.sections.ProductList
import bi.mib.madeinburundi.ui.app.sections.ProductSection
import bi.mib.madeinburundi.ui.app.sections.Recommended
import bi.mib.madeinburundi.ui.viewmodel.CategoryViewModel
import bi.mib.madeinburundi.ui.viewmodel.ProductViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
	onAddToCart: (product: Product) -> Unit,
	navController: NavHostController
) {
	val productViewModel: ProductViewModel = koinViewModel()
	val categoryViewModel: CategoryViewModel = koinViewModel()
	val productsState by productViewModel.productsState.collectAsState()
	val featuredState by productViewModel.featuredState.collectAsState()
	val categoriesState by categoryViewModel.categoriesState.collectAsState()

	var selectedCategoryId by remember { mutableStateOf<Int?>(null) }

	LaunchedEffect(Unit) {
		productViewModel.loadProducts()
		productViewModel.loadFeatured()
		categoryViewModel.loadCategories()
	}

	val allProducts = productsState.data.orEmpty()
	val products = selectedCategoryId?.let { id -> allProducts.filter { it.categoryId == id } }
		?: allProducts
	val errorMessage = productsState.error ?: categoriesState.error

	Column(
		modifier = Modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState())
			.padding(vertical = 8.dp)
	) {
		errorMessage?.let { message ->
			Text(
				text = message,
				color = MaterialTheme.colorScheme.error,
				textAlign = TextAlign.Center,
				modifier = Modifier
					.fillMaxWidth()
					.padding(16.dp)
			)
		}
		ProductSection(title = "Catégories") {
			CategoryRow(
				categories = categoriesState.data.orEmpty(),
				selectedCategoryId = selectedCategoryId,
				onCategorySelected = { selectedCategoryId = it }
			)
		}
		ProductSection(title = "Les plus récents") {
			ProductImageRow(
				products = allProducts.take(8),
				onProductClick = { navController.navigate("product/${it.slug}") }
			)
		}
		ProductSection(title = "Recommendés") {
			Recommended(
				products = featuredState.data.orEmpty(),
				onProductClick = { navController.navigate("product/${it.slug}") }
			)
		}
		ProductSection(title = "Produits") {
			if (productsState.isLoading && allProducts.isEmpty()) {
				Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
					CircularProgressIndicator()
				}
			} else {
				ProductList(
					products = products,
					onAddToCart = onAddToCart,
					navController = navController
				)
			}
		}
	}
}
