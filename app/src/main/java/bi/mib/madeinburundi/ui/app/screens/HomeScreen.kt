package bi.mib.madeinburundi.ui.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import bi.mib.madeinburundi.data.Product
import bi.mib.madeinburundi.ui.app.components.ProductListSkeleton
import bi.mib.madeinburundi.ui.app.nav.NavDestinations
import bi.mib.madeinburundi.ui.app.sections.CategoryRow
import bi.mib.madeinburundi.ui.app.sections.ProductImageRow
import bi.mib.madeinburundi.ui.app.sections.ProductList
import bi.mib.madeinburundi.ui.app.sections.ProductSection
import bi.mib.madeinburundi.ui.app.sections.Recommended
import bi.mib.madeinburundi.ui.theme.MibShape
import bi.mib.madeinburundi.ui.theme.MibSpace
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

	LazyColumn(
		modifier = Modifier.fillMaxSize(),
		verticalArrangement = Arrangement.spacedBy(0.dp)
	) {
		item {
			HomeHeader(
				onSearchClick = { navController.navigate(NavDestinations.SEARCH) }
			)
		}

		item {
			PromoBanner(
				onDiscoverClick = { navController.navigate(NavDestinations.SEARCH) }
			)
		}

		if (errorMessage != null) {
			item {
				ErrorBanner(
					message = errorMessage,
					onRetry = {
						productViewModel.loadProducts()
						categoryViewModel.loadCategories()
					}
				)
			}
		}

		item {
			ProductSection(title = "Catégories") {
				CategoryRow(
					categories = categoriesState.data.orEmpty(),
					selectedCategoryId = selectedCategoryId,
					onCategorySelected = { selectedCategoryId = it }
				)
			}
		}

		if (allProducts.isNotEmpty()) {
			item {
				ProductSection(title = "Nouveautés") {
					ProductImageRow(
						products = allProducts.take(8),
						onProductClick = { navController.navigate("product/${it.slug}") }
					)
				}
			}
		}

		if (featuredState.data.orEmpty().isNotEmpty()) {
			item {
				ProductSection(title = "Recommandés pour vous") {
					Recommended(
						products = featuredState.data.orEmpty(),
						onProductClick = { navController.navigate("product/${it.slug}") }
					)
				}
			}
		}

		item {
			ProductSection(
				title = if (selectedCategoryId == null) "Tous les produits" else "Produits",
				actionLabel = "Rechercher",
				onActionClick = { navController.navigate(NavDestinations.SEARCH) }
			) {
				if (productsState.isLoading && allProducts.isEmpty()) {
					ProductListSkeleton()
				} else {
					ProductList(
						products = products,
						onAddToCart = onAddToCart,
						navController = navController
					)
				}
			}
		}

		item {
			Spacer(Modifier.height(MibSpace.lg))
		}
	}
}

@Composable
private fun HomeHeader(onSearchClick: () -> Unit) {
	Column(
		modifier = Modifier
			.fillMaxWidth()
			.padding(start = MibSpace.lg, end = MibSpace.lg, top = MibSpace.sm)
	) {
		Text(
			text = "Bonjour 👋",
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)
		Spacer(Modifier.height(2.dp))
		Text(
			text = "Que cherchez-vous aujourd'hui ?",
			style = MaterialTheme.typography.headlineSmall,
			fontWeight = FontWeight.ExtraBold,
			color = MaterialTheme.colorScheme.onBackground
		)
		Spacer(Modifier.height(MibSpace.md))
		Surface(
			modifier = Modifier
				.fillMaxWidth()
				.clip(MibShape.pill)
				.clickable(onClick = onSearchClick),
			shape = MibShape.pill,
			color = MaterialTheme.colorScheme.surface,
			border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
		) {
			Row(
				modifier = Modifier.padding(horizontal = MibSpace.md, vertical = 14.dp),
				verticalAlignment = Alignment.CenterVertically
			) {
				Icon(
					imageVector = Icons.Filled.Search,
					contentDescription = null,
					tint = MaterialTheme.colorScheme.onSurfaceVariant,
					modifier = Modifier.size(20.dp)
				)
				Spacer(Modifier.width(MibSpace.sm))
				Text(
					text = "Rechercher un produit...",
					style = MaterialTheme.typography.bodyMedium,
					color = MaterialTheme.colorScheme.onSurfaceVariant
				)
			}
		}
	}
}

@Composable
private fun PromoBanner(onDiscoverClick: () -> Unit) {
	Card(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = MibSpace.lg, vertical = MibSpace.md),
		shape = MibShape.cardLarge,
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
		elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
	) {
		Box(modifier = Modifier.fillMaxWidth()) {
			Box(
				modifier = Modifier
					.align(Alignment.CenterEnd)
					.size(150.dp)
					.background(Color.White.copy(alpha = 0.08f), CircleShape)
			)
			Box(
				modifier = Modifier
					.align(Alignment.BottomEnd)
					.padding(end = 8.dp, bottom = 8.dp)
					.size(76.dp)
					.background(Color.White.copy(alpha = 0.10f), CircleShape)
			)
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.padding(20.dp)
			) {
				Surface(
					shape = MibShape.pill,
					color = Color.White.copy(alpha = 0.18f),
					contentColor = Color.White
				) {
					Text(
						text = "MADE IN BURUNDI",
						modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
						style = MaterialTheme.typography.labelSmall,
						fontWeight = FontWeight.Bold,
						letterSpacing = 1.sp
					)
				}
				Spacer(Modifier.height(MibSpace.md))
				Text(
					text = "Le meilleur du Burundi,\nchez vous",
					color = Color.White,
					style = MaterialTheme.typography.headlineSmall,
					fontWeight = FontWeight.ExtraBold,
					lineHeight = 30.sp
				)
				Spacer(Modifier.height(6.dp))
				Text(
					text = "Des produits locaux, à portée de main.",
					color = Color.White.copy(alpha = 0.85f),
					style = MaterialTheme.typography.bodySmall
				)
				Spacer(Modifier.height(MibSpace.md))
				Button(
					onClick = onDiscoverClick,
					shape = MibShape.pill,
					colors = ButtonDefaults.buttonColors(
						containerColor = Color.White,
						contentColor = MaterialTheme.colorScheme.primary
					),
					contentPadding = androidx.compose.foundation.layout.PaddingValues(
						horizontal = 20.dp,
						vertical = 10.dp
					)
				) {
					Text("Découvrir", fontWeight = FontWeight.Bold)
				}
			}
		}
	}
}

@Composable
private fun ErrorBanner(message: String, onRetry: () -> Unit) {
	Surface(
		modifier = Modifier
			.fillMaxWidth()
			.padding(horizontal = MibSpace.lg, vertical = MibSpace.sm),
		shape = MibShape.card,
		color = MaterialTheme.colorScheme.errorContainer
	) {
		Column(modifier = Modifier.padding(MibSpace.md)) {
			Text(
				text = message,
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.onErrorContainer
			)
			Spacer(Modifier.height(MibSpace.sm))
			Text(
				text = "Réessayer",
				style = MaterialTheme.typography.labelLarge,
				fontWeight = FontWeight.Bold,
				color = MaterialTheme.colorScheme.onErrorContainer,
				modifier = Modifier
					.clickable(onClick = onRetry)
					.padding(vertical = 4.dp)
			)
		}
	}
}
