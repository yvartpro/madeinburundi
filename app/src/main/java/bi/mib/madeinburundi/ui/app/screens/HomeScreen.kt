package bi.mib.madeinburundi.ui.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import bi.mib.madeinburundi.data.Product
import bi.mib.madeinburundi.ui.app.sections.CategoryRow
import bi.mib.madeinburundi.ui.app.sections.ProductImageRow
import bi.mib.madeinburundi.ui.app.sections.ProductList
import bi.mib.madeinburundi.ui.app.sections.ProductSection
import bi.mib.madeinburundi.ui.app.sections.Recommended
import bi.mib.madeinburundi.ui.theme.GreenMIB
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
			.padding(vertical = 12.dp),
		verticalArrangement = Arrangement.spacedBy(8.dp)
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

		// Promotional Banner (Dribbble style)
		Box(
			modifier = Modifier
				.fillMaxWidth()
				.padding(horizontal = 16.dp)
				.clip(RoundedCornerShape(24.dp))
				.background(GreenMIB)
				.padding(20.dp)
		) {
			Column(
				modifier = Modifier.fillMaxWidth()
			) {
				Text(
					text = "Ventes Flash",
					color = Color.White.copy(alpha = 0.9f),
					style = MaterialTheme.typography.bodyMedium,
					fontWeight = FontWeight.Medium
				)
				Spacer(modifier = Modifier.height(4.dp))
				Text(
					text = "Jusqu'à -50% de réduction",
					color = Color.White,
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.Bold,
					fontSize = 22.sp
				)
				Spacer(modifier = Modifier.height(12.dp))
				Button(
					onClick = { /* Promo action */ },
					colors = ButtonDefaults.buttonColors(containerColor = Color.White),
					shape = RoundedCornerShape(50)
				) {
					Text(
						text = "Découvrir",
						color = GreenMIB,
						fontWeight = FontWeight.Bold
					)
				}
			}
		}

		Spacer(modifier = Modifier.height(4.dp))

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
		ProductSection(title = "Recommandés") {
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
