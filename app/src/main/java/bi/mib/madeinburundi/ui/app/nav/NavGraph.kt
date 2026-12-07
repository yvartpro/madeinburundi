package bi.mib.madeinburundi.ui.app.nav

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import bi.mib.madeinburundi.R
import bi.mib.madeinburundi.data.CartItem
import bi.mib.madeinburundi.data.CartStorage
import bi.mib.madeinburundi.data.Product
import bi.mib.madeinburundi.ui.app.components.InputField
import bi.mib.madeinburundi.ui.app.components.PageStructure
import bi.mib.madeinburundi.ui.app.components.ProductDetailSkeleton
import bi.mib.madeinburundi.ui.app.components.SearchListSkeleton
import bi.mib.madeinburundi.ui.app.screens.AuthScreen
import bi.mib.madeinburundi.ui.app.screens.CartScreen
import bi.mib.madeinburundi.ui.app.screens.CheckoutScreen
import bi.mib.madeinburundi.ui.app.screens.CompanyScreen
import bi.mib.madeinburundi.ui.app.screens.HomeScreen
import bi.mib.madeinburundi.ui.app.screens.OrdersScreen
import bi.mib.madeinburundi.ui.app.screens.ProfileScreen
import bi.mib.madeinburundi.ui.theme.GreenMIB
import bi.mib.madeinburundi.ui.theme.MibShape
import bi.mib.madeinburundi.ui.theme.MibSpace
import bi.mib.madeinburundi.ui.viewmodel.ProductViewModel
import coil.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel

object NavDestinations {
	const val AUTH = "auth"
	const val HOME = "home"
	const val CART = "cart"
	const val CHECKOUT = "checkout"
	const val ORDERS = "orders"
	const val COMPANIES = "companies"
	const val PROFILE = "profile"
	const val SEARCH = "search"
	const val PRODUCT = "product/{slug}"
}

data class BottomNavItem(val label: String, val icon: Int, val route: String)

val bottomNavItems = listOf(
	BottomNavItem("Accueil", R.drawable.home, NavDestinations.HOME),
	BottomNavItem("Business", R.drawable.business, NavDestinations.COMPANIES),
	BottomNavItem("Commandes", R.drawable.orders, NavDestinations.ORDERS),
	BottomNavItem("Profil", R.drawable.person, NavDestinations.PROFILE)
)

fun NavHostController.navigateToBottomBarRoute(route: String) {
	navigate(route) {
		popUpTo(graph.findStartDestination().id) { saveState = true }
		launchSingleTop = true
		restoreState = true
	}
}

fun NavGraph.findStartDestination(): NavDestination {
	var startDestination: NavDestination = this
	while (startDestination is NavGraph) {
		startDestination = startDestination.findNode(startDestination.startDestinationId)!!
	}
	return startDestination
}

@RequiresApi(Build.VERSION_CODES.N)
@Composable
fun EcommerceApp(modifier: Modifier = Modifier) {
	val navController = rememberNavController()
	val navBackStackEntry by navController.currentBackStackEntryAsState()
	val currentRoute = navBackStackEntry?.destination?.route
	val context = LocalContext.current

	val cartState: SnapshotStateList<CartItem> = remember {
		mutableStateListOf<CartItem>().also { items ->
			items.addAll(CartStorage.loadCart(context).map { item ->
				item.copy(quantity = item.quantity.coerceAtLeast(item.product.minimumOrderQuantity.coerceAtLeast(1)))
			})
		}
	}

	fun persistCart() {
		CartStorage.saveCart(context, cartState.toList())
	}

	val onProductAddedToCart: (Product) -> Unit = { product ->
		val index = cartState.indexOfFirst { it.product.id == product.id }
		if (index >= 0) {
			cartState[index] = cartState[index].copy(quantity = cartState[index].quantity + 1)
		} else {
			val minimum = product.minimumOrderQuantity.coerceAtLeast(1)
			cartState.add(
				CartItem(
					id = "${product.id}_${System.currentTimeMillis()}",
					product = product,
					quantity = minimum
				)
			)
		}
		persistCart()
		Toast.makeText(context, "Ajouté au panier", Toast.LENGTH_SHORT).show()
	}

	val onBuyNow: (Product) -> Unit = { product ->
		val index = cartState.indexOfFirst { it.product.id == product.id }
		val minimum = product.minimumOrderQuantity.coerceAtLeast(1)
		if (index >= 0) {
			val item = cartState[index]
			if (item.quantity < minimum) cartState[index] = item.copy(quantity = minimum)
		} else {
			cartState.add(CartItem(
				id = "${product.id}_${System.currentTimeMillis()}",
				product = product,
				quantity = minimum
			))
		}
		persistCart()
		navController.navigate(NavDestinations.CHECKOUT)
	}

	val handleIncreaseQuantity: (Int) -> Unit = { productId ->
		val index = cartState.indexOfFirst { it.product.id == productId }
		if (index >= 0) {
			cartState[index] = cartState[index].copy(quantity = cartState[index].quantity + 1)
			persistCart()
		}
	}

	val handleDecreaseQuantity: (Int) -> Unit = { productId ->
		val index = cartState.indexOfFirst { it.product.id == productId }
		if (index >= 0) {
			val item = cartState[index]
			val minimum = item.product.minimumOrderQuantity.coerceAtLeast(1)
			if (item.quantity > minimum) {
				cartState[index] = item.copy(quantity = item.quantity - 1)
			}
			persistCart()
		}
	}

	val handleRemoveItem: (Int) -> Unit = { productId ->
		cartState.removeAll { it.product.id == productId }
		persistCart()
	}

	val grandTotal by remember { derivedStateOf { cartState.sumOf { it.product.price * it.quantity } } }

	// Called by the checkout screen once the API confirms the order.
	val onOrderPlaced: () -> Unit = {
		CartStorage.clearCart(context)
		cartState.clear()
		navController.navigateToBottomBarRoute(NavDestinations.ORDERS)
	}

	Scaffold(
		modifier = modifier.fillMaxSize(),
		containerColor = MaterialTheme.colorScheme.background,
		topBar = {
			if (currentRoute != NavDestinations.AUTH) {
				AppTopBar(
					currentRoute = currentRoute,
					navController = navController,
					cartItemCount = cartState.sumOf { it.quantity }
				)
			}
		},
		bottomBar = { BottomBar(navController = navController) }
	) { innerPadding ->
		AppNavigationHost(
			navController = navController,
			modifier = Modifier.padding(innerPadding),
			cartItems = cartState,
			grandTotal = grandTotal,
			onIncreaseQuantity = handleIncreaseQuantity,
			onDecreaseQuantity = handleDecreaseQuantity,
			onRemoveItem = handleRemoveItem,
			onProductAddedToCart = onProductAddedToCart,
			onBuyNow = onBuyNow,
			onOrderPlaced = onOrderPlaced
		)
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppTopBar(
	currentRoute: String?,
	navController: NavHostController,
	cartItemCount: Int
) {
	val isTopLevel = currentRoute in setOf(
		NavDestinations.HOME,
		NavDestinations.COMPANIES,
		NavDestinations.ORDERS,
		NavDestinations.PROFILE
	)

	TopAppBar(
		title = {
			if (currentRoute == NavDestinations.HOME) {
				Row(verticalAlignment = Alignment.CenterVertically) {
					Image(
						painter = painterResource(id = R.drawable.logo),
						contentDescription = null,
						modifier = Modifier
							.size(32.dp)
							.clip(CircleShape),
						contentScale = ContentScale.Fit
					)
					Spacer(Modifier.width(10.dp))
					Column {
						Text(
							text = "Made in Burundi",
							style = MaterialTheme.typography.titleSmall,
							fontWeight = FontWeight.ExtraBold,
							color = MaterialTheme.colorScheme.onBackground
						)
						Text(
							text = "Produits locaux",
							style = MaterialTheme.typography.labelSmall,
							color = MaterialTheme.colorScheme.primary
						)
					}
				}
			} else {
				Text(
					text = when (currentRoute) {
						NavDestinations.CART -> "Votre panier"
						NavDestinations.CHECKOUT -> "Finaliser la commande"
						NavDestinations.ORDERS -> "Mes commandes"
						NavDestinations.COMPANIES -> "Business"
						NavDestinations.PROFILE -> "Profil"
						NavDestinations.SEARCH -> "Recherche"
						else -> "Produit"
					},
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.ExtraBold,
					color = MaterialTheme.colorScheme.onBackground
				)
			}
		},
		navigationIcon = {
			if (!isTopLevel && currentRoute != null) {
				IconButton(onClick = { navController.popBackStack() }) {
					Icon(
						imageVector = Icons.AutoMirrored.Filled.ArrowBack,
						contentDescription = "Retour",
						tint = MaterialTheme.colorScheme.onSurface
					)
				}
			}
		},
		actions = {
			Row(verticalAlignment = Alignment.CenterVertically) {
				if (currentRoute != NavDestinations.SEARCH &&
					currentRoute != NavDestinations.CART &&
					currentRoute != NavDestinations.CHECKOUT
				) {
					IconButton(onClick = { navController.navigate(NavDestinations.SEARCH) }) {
						Icon(
							imageVector = Icons.Filled.Search,
							contentDescription = "Rechercher",
							tint = MaterialTheme.colorScheme.onSurface
						)
					}
				}
				if (currentRoute != NavDestinations.CART && currentRoute != NavDestinations.CHECKOUT) {
					CartBadge(
						itemCount = cartItemCount,
						onCartClick = { navController.navigate(NavDestinations.CART) }
					)
				}
			}
		},
		colors = TopAppBarDefaults.topAppBarColors(
			containerColor = MaterialTheme.colorScheme.background,
			titleContentColor = MaterialTheme.colorScheme.onBackground,
			navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
			actionIconContentColor = MaterialTheme.colorScheme.onSurface
		)
	)
}

@RequiresApi(Build.VERSION_CODES.N)
@Composable
fun AppNavigationHost(
	navController: NavHostController,
	modifier: Modifier,
	grandTotal: Double,
	cartItems: List<CartItem>,
	onIncreaseQuantity: (productId: Int) -> Unit,
	onDecreaseQuantity: (productId: Int) -> Unit,
	onRemoveItem: (productId: Int) -> Unit,
	onProductAddedToCart: (product: Product) -> Unit,
	onBuyNow: (product: Product) -> Unit,
	onOrderPlaced: () -> Unit
) {
	NavHost(
		navController = navController,
		startDestination = NavDestinations.HOME,
		modifier = modifier
	) {
		composable(NavDestinations.HOME) {
			HomeScreen(
				onAddToCart = onProductAddedToCart,
				onBuyNow = onBuyNow,
				navController = navController
			)
		}
		composable(NavDestinations.COMPANIES) {
			CompanyScreen(onCompanySelected = { })
		}
		composable(NavDestinations.CART) {
			PageStructure {
				CartScreen(
					cartItems = cartItems,
					onIncreaseQuantity = onIncreaseQuantity,
					onDecreaseQuantity = onDecreaseQuantity,
					totalAmount = grandTotal,
					onRemoveItem = onRemoveItem,
					isCheckoutLoading = false,
					onCheckoutClick = { navController.navigate(NavDestinations.CHECKOUT) },
					onContinueShopping = {
						navController.navigateToBottomBarRoute(NavDestinations.HOME)
					}
				)
			}
		}
		composable(NavDestinations.CHECKOUT) {
			PageStructure {
				CheckoutScreen(
					cartItems = cartItems,
					grandTotal = grandTotal,
					onBack = { navController.popBackStack() },
					onOrderPlaced = onOrderPlaced
				)
			}
		}
		composable(NavDestinations.ORDERS) {
			PageStructure {
				OrdersScreen(
					onBrowseProducts = {
						navController.navigateToBottomBarRoute(NavDestinations.HOME)
					}
				)
			}
		}
		composable(NavDestinations.PROFILE) {
			ProfileScreen(
				onLogout = {
					navController.navigate(NavDestinations.AUTH) {
						popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
						launchSingleTop = true
					}
				},
				onLoginNeeded = { navController.navigate(NavDestinations.AUTH) { launchSingleTop = true } }
			)
		}
		composable(NavDestinations.AUTH) {
			AuthScreen(
				modifier = Modifier,
				onLogin = {
					navController.navigate(NavDestinations.HOME) {
						popUpTo(NavDestinations.AUTH) { inclusive = true }
						launchSingleTop = true
					}
				},
				onBackClick = { navController.navigate(NavDestinations.HOME) }
			)
		}
		composable(NavDestinations.SEARCH) {
			SearchScreen(navController = navController)
		}
		composable(NavDestinations.PRODUCT) { entry ->
			ProductDetailScreen(
				slug = entry.arguments?.getString("slug").orEmpty(),
				onAddToCart = onProductAddedToCart,
				onBuyNow = onBuyNow
			)
		}
	}
}

@Composable
fun SearchScreen(navController: NavHostController) {
	val viewModel: ProductViewModel = koinViewModel()
	val state by viewModel.productsState.collectAsState()
	var query by rememberSaveable { mutableStateOf("") }

	LaunchedEffect(query) {
		if (query.isNotBlank()) viewModel.loadProducts(search = query)
	}

	Column(
		modifier = Modifier
			.fillMaxSize()
			.padding(horizontal = MibSpace.lg, vertical = MibSpace.sm)
	) {
		InputField(
			modifier = Modifier.fillMaxWidth(),
			value = query,
			onValueChange = { query = it },
			labelText = "Rechercher un produit...",
			keyboardType = KeyboardType.Text,
			visualTransformation = VisualTransformation.None,
			leadingIcon = {
				Icon(
					imageVector = Icons.Filled.Search,
					contentDescription = null,
					tint = MaterialTheme.colorScheme.onSurfaceVariant
				)
			},
			trailingIcon = if (query.isNotBlank()) {
				{
					IconButton(onClick = { query = "" }) {
						Icon(
							imageVector = Icons.Filled.Close,
							contentDescription = "Effacer",
							tint = MaterialTheme.colorScheme.onSurfaceVariant
						)
					}
				}
			} else {
				null
			}
		)
		Spacer(Modifier.height(MibSpace.md))

		when {
			query.isBlank() -> SearchHint()
			state.isLoading -> SearchListSkeleton()
			state.error != null -> ErrorCard(
				message = state.error ?: "Erreur",
				onRetry = { viewModel.loadProducts(search = query) }
			)
			state.data.isNullOrEmpty() -> InfoCard("Aucun produit trouvé pour « $query ».")
			else -> LazyColumn(
				modifier = Modifier.fillMaxSize(),
				contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = MibSpace.lg),
				verticalArrangement = Arrangement.spacedBy(MibSpace.sm)
			) {
				items(state.data.orEmpty(), key = { it.id }) { product ->
					SearchProductRow(
						product = product,
						onClick = { navController.navigate("product/${product.slug}") }
					)
				}
			}
		}
	}
}

@Composable
private fun SearchHint() {
	Surface(
		modifier = Modifier.fillMaxWidth(),
		shape = MibShape.cardLarge,
		color = MaterialTheme.colorScheme.surface,
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
	) {
		Column(
			modifier = Modifier.padding(MibSpace.lg),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Box(
				modifier = Modifier
					.size(64.dp)
					.background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
				contentAlignment = Alignment.Center
			) {
				Icon(
					imageVector = Icons.Filled.Search,
					contentDescription = null,
					tint = MaterialTheme.colorScheme.primary,
					modifier = Modifier.size(28.dp)
				)
			}
			Spacer(Modifier.height(MibSpace.md))
			Text(
				text = "Trouvez votre produit",
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.Bold,
				color = MaterialTheme.colorScheme.onSurface
			)
			Spacer(Modifier.height(4.dp))
			Text(
				text = "Tapez le nom d'un produit pour le trouver.",
				style = MaterialTheme.typography.bodyMedium,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
				textAlign = androidx.compose.ui.text.style.TextAlign.Center
			)
		}
	}
}

@Composable
private fun SearchProductRow(product: Product, onClick: () -> Unit) {
	Card(
		modifier = Modifier
			.fillMaxWidth()
			.clickable(onClick = onClick),
		shape = MibShape.card,
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
		elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
	) {
		Row(
			modifier = Modifier.padding(MibSpace.sm),
			verticalAlignment = Alignment.CenterVertically
		) {
			AsyncImage(
				model = product.imageUrl,
				contentDescription = product.name,
				placeholder = painterResource(R.drawable.shopping_cart),
				error = painterResource(R.drawable.shopping_cart),
				contentScale = ContentScale.Crop,
				modifier = Modifier
					.size(68.dp)
					.clip(MibShape.image)
			)
			Spacer(Modifier.width(MibSpace.md))
			Column(Modifier.weight(1f)) {
				Text(
					text = product.name,
					style = MaterialTheme.typography.titleSmall,
					fontWeight = FontWeight.Bold,
					maxLines = 2,
					overflow = TextOverflow.Ellipsis,
					color = MaterialTheme.colorScheme.onSurface
				)
				if (product.companyName.isNotBlank()) {
					Spacer(Modifier.height(2.dp))
					Text(
						text = product.companyName,
						style = MaterialTheme.typography.labelSmall,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						maxLines = 1,
						overflow = TextOverflow.Ellipsis
					)
				}
				Spacer(Modifier.height(6.dp))
				Text(
					text = "${"%,.0f".format(product.price)} FC",
					style = MaterialTheme.typography.titleSmall,
					fontWeight = FontWeight.ExtraBold,
					color = MaterialTheme.colorScheme.primary
				)
			}
		}
	}
}

@Composable
private fun InfoCard(message: String) {
	Surface(
		modifier = Modifier.fillMaxWidth(),
		shape = MibShape.card,
		color = MaterialTheme.colorScheme.surface,
		border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
	) {
		Text(
			text = message,
			modifier = Modifier.padding(MibSpace.lg),
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant
		)
	}
}

@Composable
private fun ErrorCard(message: String, onRetry: () -> Unit) {
	Surface(
		modifier = Modifier.fillMaxWidth(),
		shape = MibShape.card,
		color = MaterialTheme.colorScheme.errorContainer
	) {
		Column(Modifier.padding(MibSpace.lg)) {
			Text(
				text = message,
				color = MaterialTheme.colorScheme.onErrorContainer,
				style = MaterialTheme.typography.bodyMedium
			)
			Spacer(Modifier.height(MibSpace.md))
			Button(onClick = onRetry, shape = MibShape.button) {
				Text("Réessayer")
			}
		}
	}
}

@Composable
fun ProductDetailScreen(
	slug: String,
	onAddToCart: (Product) -> Unit,
	onBuyNow: (Product) -> Unit
) {
	val viewModel: ProductViewModel = koinViewModel()
	val state by viewModel.productDetailState.collectAsState()

	LaunchedEffect(slug) {
		if (slug.isNotBlank()) viewModel.loadProduct(slug)
	}

	PageStructure {
		when {
			state.isLoading -> Box(
				modifier = Modifier
					.fillMaxSize()
					.padding(top = MibSpace.sm),
				contentAlignment = Alignment.TopCenter
			) {
				ProductDetailSkeleton()
			}
			state.error != null -> Box(
				modifier = Modifier
					.fillMaxSize()
					.padding(MibSpace.lg),
				contentAlignment = Alignment.TopCenter
			) {
				ErrorCard(
					message = state.error ?: "Erreur",
					onRetry = { viewModel.loadProduct(slug) }
				)
			}
			state.data != null -> {
				val product = state.data!!
				Column(
					modifier = Modifier
						.fillMaxSize()
						.verticalScroll(rememberScrollState())
						.padding(horizontal = MibSpace.lg, vertical = MibSpace.sm)
				) {
					Card(
						modifier = Modifier.fillMaxWidth(),
						shape = MibShape.cardLarge,
						colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
						elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
						border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
					) {
						AsyncImage(
							model = product.imageUrl,
							contentDescription = product.name,
							contentScale = ContentScale.Crop,
							placeholder = painterResource(R.drawable.shopping_cart),
							error = painterResource(R.drawable.shopping_cart),
							modifier = Modifier
								.fillMaxWidth()
								.height(300.dp)
						)
					}
					Spacer(Modifier.height(MibSpace.lg))
					if (product.companyName.isNotBlank()) {
						Surface(
							shape = MibShape.pill,
							color = MaterialTheme.colorScheme.primaryContainer,
							contentColor = MaterialTheme.colorScheme.onPrimaryContainer
						) {
							Text(
								text = product.companyName,
								modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
								style = MaterialTheme.typography.labelMedium,
								fontWeight = FontWeight.Bold
							)
						}
						Spacer(Modifier.height(MibSpace.sm))
					}
					Text(
						text = product.name,
						style = MaterialTheme.typography.headlineSmall,
						fontWeight = FontWeight.ExtraBold,
						color = MaterialTheme.colorScheme.onSurface
					)
					Spacer(Modifier.height(MibSpace.sm))
					Row(verticalAlignment = Alignment.CenterVertically) {
						Text(
							text = "${"%,.0f".format(product.price)} FC",
							style = MaterialTheme.typography.headlineMedium,
							fontWeight = FontWeight.ExtraBold,
							color = MaterialTheme.colorScheme.primary
						)
						Spacer(Modifier.weight(1f))
						ProductMetaChip("Min. ${product.minimumOrderQuantity}")
					}
					Spacer(Modifier.height(MibSpace.md))
					Row(horizontalArrangement = Arrangement.spacedBy(MibSpace.sm)) {
						ProductMetaChip(product.category.ifBlank { "Produit" })
						if (!product.unit.isNullOrBlank()) {
							ProductMetaChip(product.unit)
						}
					}
					if (product.description.isNotBlank()) {
						Spacer(Modifier.height(MibSpace.lg))
						Surface(
							modifier = Modifier.fillMaxWidth(),
							shape = MibShape.cardLarge,
							color = MaterialTheme.colorScheme.surface,
							border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
						) {
							Column(Modifier.padding(MibSpace.md)) {
								Text(
									text = "Description",
									style = MaterialTheme.typography.titleSmall,
									fontWeight = FontWeight.Bold,
									color = MaterialTheme.colorScheme.onSurface
								)
								Spacer(Modifier.height(MibSpace.sm))
								Text(
									text = product.description,
									style = MaterialTheme.typography.bodyMedium,
									color = MaterialTheme.colorScheme.onSurfaceVariant
								)
							}
						}
					}
					Spacer(Modifier.height(MibSpace.lg))
					Row(
						modifier = Modifier.fillMaxWidth(),
						horizontalArrangement = Arrangement.spacedBy(MibSpace.sm)
					) {
						OutlinedButton(
							onClick = { onAddToCart(product) },
							modifier = Modifier.weight(1f).height(52.dp),
							shape = MibShape.button
						) { Text("Add to cart · min ${product.minimumOrderQuantity.coerceAtLeast(1)}", maxLines = 1) }
						Button(
							onClick = { onBuyNow(product) },
							modifier = Modifier.weight(1f).height(52.dp),
							shape = MibShape.button
						) {
							Text("Buy now", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
						}
					}
					Spacer(Modifier.height(MibSpace.lg))
				}
			}
		}
	}
}

@Composable
private fun ProductMetaChip(text: String) {
	Surface(
		shape = MibShape.pill,
		color = MaterialTheme.colorScheme.primaryContainer,
		contentColor = MaterialTheme.colorScheme.onPrimaryContainer
	) {
		Text(
			text = text,
			modifier = Modifier.padding(horizontal = MibSpace.md, vertical = MibSpace.xs),
			style = MaterialTheme.typography.labelMedium,
			fontWeight = FontWeight.SemiBold
		)
	}
}

@Composable
fun CartBadge(
	itemCount: Int,
	onCartClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	BadgedBox(
		badge = {
			if (itemCount > 0) {
				Badge(
					containerColor = MaterialTheme.colorScheme.primary,
					contentColor = MaterialTheme.colorScheme.onPrimary
				) {
					Text(text = itemCount.toString())
				}
			}
		},
		modifier = modifier
	) {
		IconButton(onClick = onCartClick) {
			Icon(
				imageVector = Icons.Filled.ShoppingCart,
				contentDescription = "Panier",
				tint = MaterialTheme.colorScheme.onSurface
			)
		}
	}
}

@Composable
fun BottomBar(navController: NavHostController) {
	val navBackStackEntry by navController.currentBackStackEntryAsState()
	val currentRoute = navBackStackEntry?.destination?.route
	val showBottomBar = bottomNavItems.any { it.route == currentRoute }

	if (showBottomBar) {
		Surface(
			modifier = Modifier.fillMaxWidth(),
			color = MaterialTheme.colorScheme.surface,
			tonalElevation = 0.dp,
			shadowElevation = 0.dp
		) {
			Column(
				modifier = Modifier
					.fillMaxWidth()
					.navigationBarsPadding()
			) {
				// Subtle separator between the content area and the bar.
				HorizontalDivider(
					thickness = 1.dp,
					color = MaterialTheme.colorScheme.outlineVariant
				)
				Row(
					modifier = Modifier
						.fillMaxWidth()
						.height(58.dp)
						.padding(horizontal = MibSpace.xs),
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.SpaceEvenly
				) {
					bottomNavItems.forEach { item ->
						val selected = currentRoute == item.route
						Column(
							modifier = Modifier
								.weight(1f)
								.clip(MibShape.small)
								.clickable {
									if (!selected) {
										navController.navigateToBottomBarRoute(item.route)
									}
								}
								.padding(vertical = 4.dp),
							horizontalAlignment = Alignment.CenterHorizontally
						) {
							Box(
								modifier = Modifier
									.size(30.dp)
									.clip(CircleShape)
									.background(
										if (selected) MaterialTheme.colorScheme.primary
										else Color.Transparent
									),
								contentAlignment = Alignment.Center
							) {
								Icon(
									painter = painterResource(id = item.icon),
									contentDescription = item.label,
									tint = if (selected) MaterialTheme.colorScheme.onPrimary
									else MaterialTheme.colorScheme.onSurfaceVariant,
									modifier = Modifier.size(18.dp)
								)
							}
							Spacer(Modifier.height(2.dp))
							Text(
								text = item.label,
								style = MaterialTheme.typography.labelSmall,
								fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
								color = if (selected) MaterialTheme.colorScheme.primary
								else MaterialTheme.colorScheme.onSurfaceVariant,
								maxLines = 1
							)
						}
					}
				}
			}
		}
	}
}
