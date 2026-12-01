package bi.mib.madeinburundi.ui.app.nav

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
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
import bi.mib.madeinburundi.ui.app.screens.AuthScreen
import bi.mib.madeinburundi.ui.app.screens.CartScreen
import bi.mib.madeinburundi.ui.app.screens.CheckoutSummaryDialog
import bi.mib.madeinburundi.ui.app.screens.CompanyScreen
import bi.mib.madeinburundi.ui.app.screens.HomeScreen
import bi.mib.madeinburundi.ui.app.screens.ProfileScreen
import bi.mib.madeinburundi.ui.theme.GreenMIB
import bi.mib.madeinburundi.ui.viewmodel.ProductViewModel
import coil.compose.AsyncImage
import org.koin.androidx.compose.koinViewModel

object NavDestinations {
	const val AUTH = "auth"
	const val HOME = "home"
	const val CART = "cart"
	const val COMPANIES = "companies"
	const val PROFILE = "profile"
	const val SEARCH = "search"
	const val PRODUCT = "product/{slug}"
}

data class BottomNavItem(val label: String, val icon: Int, val route: String)

val bottomNavItems = listOf(
	BottomNavItem("Acceuil", R.drawable.home, NavDestinations.HOME),
	BottomNavItem("Business", R.drawable.business, NavDestinations.COMPANIES),
	BottomNavItem("Pannier", R.drawable.shopping_cart, NavDestinations.CART),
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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcommerceApp(modifier: Modifier = Modifier) {
	val navController = rememberNavController()
	val navBackStackEntry by navController.currentBackStackEntryAsState()
	val currentRoute = navBackStackEntry?.destination?.route
	val context = LocalContext.current

	val cartState: SnapshotStateList<CartItem> = remember {
		mutableStateListOf<CartItem>().also { it.addAll(CartStorage.loadCart(context)) }
	}

	fun persistCart() {
		CartStorage.saveCart(context, cartState.toList())
	}

	val onProductAddedToCart: (Product) -> Unit = { product ->
		val index = cartState.indexOfFirst { it.product.id == product.id }
		if (index >= 0) {
			cartState[index] = cartState[index].copy(quantity = cartState[index].quantity + 1)
		} else {
			cartState.add(
				CartItem(
					id = "${product.id}_${System.currentTimeMillis()}",
					product = product,
					quantity = 1
				)
			)
		}
		persistCart()
		Toast.makeText(context, "Ajouté au panier", Toast.LENGTH_SHORT).show()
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
			if (item.quantity > 1) {
				cartState[index] = item.copy(quantity = item.quantity - 1)
			} else {
				cartState.removeAt(index)
			}
			persistCart()
		}
	}

	val handleRemoveItem: (Int) -> Unit = { productId ->
		cartState.removeAll { it.product.id == productId }
		persistCart()
	}

	val grandTotal = remember(cartState) { cartState.sumOf { it.product.price * it.quantity } }

	var showCheckoutDialog by rememberSaveable { mutableStateOf(false) }
	var checkoutSummaryMessage by rememberSaveable { mutableStateOf("") }
	var isCheckingOut by rememberSaveable { mutableStateOf(false) }

	val handleCheckout: () -> Unit = {
		isCheckingOut = true
		val lines = mutableListOf<String>()
		lines.add("Confirmation d'achat")
		lines.add("====================")
		cartState.forEach { item ->
			lines.add("Produit: ${item.product.name}")
			lines.add("  Qty: ${item.quantity} x ${"%,.0f".format(item.product.price)} FB = ${"%,.0f".format(item.product.price * item.quantity)} FB")
		}
		lines.add("--------------------")
		lines.add("Total à payer: ${"%,.0f".format(grandTotal)} FB")
		checkoutSummaryMessage = lines.joinToString("\n")
		showCheckoutDialog = true
		isCheckingOut = false
	}

	val generalScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
	val cartScreenScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

	Scaffold(
		modifier = Modifier.nestedScroll(cartScreenScrollBehavior.nestedScrollConnection),
		topBar = {
			val isCartScreen = currentRoute == NavDestinations.CART
			val showBackArrow = currentRoute != NavDestinations.AUTH &&
				currentRoute != null &&
				currentRoute != NavDestinations.HOME
			TopAppBar(
				title = {
					when {
						currentRoute == NavDestinations.CART -> Text("Votre panier")
						currentRoute == NavDestinations.SEARCH -> Text("Recherche")
						currentRoute?.startsWith("product") == true -> Text("Produit")
						else -> Image(
							painter = painterResource(id = R.drawable.logo),
							contentDescription = "Logo"
						)
					}
				},
				scrollBehavior = generalScrollBehavior,
				navigationIcon = {
					if (showBackArrow) {
						IconButton(onClick = { navController.popBackStack() }) {
							Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Color.Black)
						}
					}
				},
				actions = {
					Row(verticalAlignment = Alignment.CenterVertically) {
						if (!isCartScreen) {
							IconButton(onClick = { navController.navigate(NavDestinations.SEARCH) }) {
								Icon(Icons.Filled.Search, contentDescription = "Rechercher")
							}
						}
						CartBadge(
							itemCount = cartState.sumOf { it.quantity },
							onCartClick = {
								if (currentRoute != NavDestinations.CART) {
									navController.navigate(NavDestinations.CART)
								}
							},
							modifier = Modifier.padding(end = 8.dp)
						)
					}
				},
				colors = TopAppBarDefaults.topAppBarColors(
					containerColor = MaterialTheme.colorScheme.surfaceContainer,
					titleContentColor = MaterialTheme.colorScheme.onSurface,
					navigationIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
					actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
				)
			)
		},
		bottomBar = { BottomBar(navController = navController) }
	) { innerPadding ->
		AppNavigationHost(
			navController = navController,
			modifier = Modifier.padding(innerPadding),
			cartItems = cartState,
			grandTotal = grandTotal,
			isCheckingOut = isCheckingOut,
			onCheckoutClick = handleCheckout,
			onIncreaseQuantity = handleIncreaseQuantity,
			onDecreaseQuantity = handleDecreaseQuantity,
			onRemoveItem = handleRemoveItem,
			onProductAddedToCart = onProductAddedToCart
		)
	}

	if (showCheckoutDialog) {
		CheckoutSummaryDialog(
			checkoutMessage = checkoutSummaryMessage,
			onDismiss = { showCheckoutDialog = false },
			onConfirm = {
				CartStorage.clearCart(context)
				cartState.clear()
				showCheckoutDialog = false
				navController.navigate(NavDestinations.HOME) {
					popUpTo(NavDestinations.CART) { inclusive = true }
					launchSingleTop = true
				}
			}
		)
	}
}

@RequiresApi(Build.VERSION_CODES.N)
@Composable
fun AppNavigationHost(
	navController: NavHostController,
	modifier: Modifier,
	grandTotal: Double,
	isCheckingOut: Boolean,
	cartItems: List<CartItem>,
	onCheckoutClick: () -> Unit,
	onIncreaseQuantity: (productId: Int) -> Unit,
	onDecreaseQuantity: (productId: Int) -> Unit,
	onRemoveItem: (productId: Int) -> Unit,
	onProductAddedToCart: (product: Product) -> Unit
) {
	NavHost(
		navController = navController,
		startDestination = NavDestinations.HOME,
		modifier = modifier
	) {
		composable(NavDestinations.HOME) {
			HomeScreen(onAddToCart = onProductAddedToCart, navController = navController)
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
					isCheckoutLoading = isCheckingOut,
					onCheckoutClick = onCheckoutClick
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
				onAddToCart = onProductAddedToCart
			)
		}
	}
}

@Composable
fun SearchScreen(navController: NavHostController) {
	val viewModel: ProductViewModel = koinViewModel()
	val state by viewModel.productsState.collectAsState()
	var query by remember { mutableStateOf("") }

	LaunchedEffect(query) {
		if (query.isNotBlank()) viewModel.loadProducts(search = query)
	}

	PageStructure {
		Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
			InputField(
				value = query,
				onValueChange = { query = it },
				labelText = "Rechercher un produit...",
				keyboardType = KeyboardType.Text,
				visualTransformation = VisualTransformation.None
			)
			Spacer(modifier = Modifier.height(12.dp))
			when {
				state.isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
				state.error != null -> Text(text = state.error ?: "Erreur", color = MaterialTheme.colorScheme.error)
				state.data.isNullOrEmpty() && query.isNotBlank() -> Text("Aucun produit trouvé.")
				else -> {
					LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
						items(state.data.orEmpty(), key = { it.id }) { product ->
							Row(
								modifier = Modifier
									.fillMaxWidth()
									.clickable { navController.navigate("product/${product.slug}") }
									.padding(8.dp),
								verticalAlignment = Alignment.CenterVertically
							) {
								AsyncImage(
									model = product.imageUrl,
									contentDescription = product.name,
									placeholder = painterResource(R.drawable.shopping_cart),
									error = painterResource(R.drawable.shopping_cart),
									modifier = Modifier.size(48.dp)
								)
								Spacer(modifier = Modifier.width(12.dp))
								Column {
									Text(product.name, style = MaterialTheme.typography.titleSmall)
									Text("${"%,.0f".format(product.price)} FC", style = MaterialTheme.typography.bodySmall)
								}
							}
						}
					}
				}
			}
		}
	}
}

@Composable
fun ProductDetailScreen(
	slug: String,
	onAddToCart: (Product) -> Unit
) {
	val viewModel: ProductViewModel = koinViewModel()
	val state by viewModel.productDetailState.collectAsState()

	LaunchedEffect(slug) {
		if (slug.isNotBlank()) viewModel.loadProduct(slug)
	}

	PageStructure {
		when {
			state.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
				CircularProgressIndicator(color = GreenMIB)
			}
			state.error != null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
				Text(text = state.error ?: "Erreur", color = MaterialTheme.colorScheme.error)
			}
			state.data != null -> {
				val product = state.data!!
				Column(
					modifier = Modifier
						.fillMaxSize()
						.verticalScroll(rememberScrollState())
						.padding(20.dp),
					verticalArrangement = Arrangement.spacedBy(16.dp)
				) {
					androidx.compose.material3.Surface(
						modifier = Modifier
							.fillMaxWidth()
							.height(300.dp),
						shape = RoundedCornerShape(24.dp),
						color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
						tonalElevation = 2.dp
					) {
						Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
							AsyncImage(
								model = product.imageUrl,
								contentDescription = product.name,
								contentScale = ContentScale.Crop,
								placeholder = painterResource(R.drawable.shopping_cart),
								error = painterResource(R.drawable.shopping_cart),
								modifier = Modifier
									.fillMaxSize()
									.clip(RoundedCornerShape(24.dp))
							)
						}
					}

					Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
						Text(
							text = product.category.ifBlank { "Catégorie" },
							style = MaterialTheme.typography.labelMedium,
							color = GreenMIB,
							fontWeight = FontWeight.Bold
						)
						Text(
							text = product.name,
							style = MaterialTheme.typography.headlineMedium,
							fontWeight = FontWeight.Bold
						)
						if (product.companyName.isNotBlank()) {
							Text(
								text = "Par ${product.companyName}",
								style = MaterialTheme.typography.bodyMedium,
								color = MaterialTheme.colorScheme.onSurfaceVariant
							)
						}
					}

					Row(
						modifier = Modifier.fillMaxWidth(),
						verticalAlignment = Alignment.CenterVertically,
						horizontalArrangement = Arrangement.SpaceBetween
					) {
						Text(
							text = "${"%,.0f".format(product.price)} FC",
							style = MaterialTheme.typography.headlineSmall,
							fontWeight = FontWeight.ExtraBold,
							color = GreenMIB
						)
						Text(
							text = "Min. req: ${product.minimumOrderQuantity}",
							style = MaterialTheme.typography.bodySmall,
							color = MaterialTheme.colorScheme.onSurfaceVariant
						)
					}

					if (product.description.isNotBlank()) {
						Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
							Text(
								text = "Description",
								style = MaterialTheme.typography.titleSmall,
								fontWeight = FontWeight.Bold
							)
							Text(
								text = product.description,
								style = MaterialTheme.typography.bodyMedium,
								color = MaterialTheme.colorScheme.onSurfaceVariant
							)
						}
					}

					Spacer(modifier = Modifier.height(12.dp))

					Button(
						onClick = { onAddToCart(product) },
						modifier = Modifier
							.fillMaxWidth()
							.height(52.dp),
						shape = RoundedCornerShape(50),
						colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = GreenMIB)
					) {
						Text(
							text = "Ajouter au panier",
							style = MaterialTheme.typography.titleMedium,
							color = Color.White,
							fontWeight = FontWeight.Bold
						)
					}
				}
			}
		}
	}
}

@Composable
fun CartBadge(
	itemCount: Int,
	onCartClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	BadgedBox(
		badge = { if (itemCount > 0) Badge { Text(text = itemCount.toString()) } },
		modifier = modifier
	) {
		IconButton(onClick = onCartClick) {
			Icon(Icons.Filled.ShoppingCart, contentDescription = "Panier")
		}
	}
}

@Composable
fun BottomBar(navController: NavHostController) {
	val navBackStackEntry by navController.currentBackStackEntryAsState()
	val currentRoute = navBackStackEntry?.destination?.route
	val showBottomBar = bottomNavItems.any { it.route == currentRoute }

	if (showBottomBar) {
		NavigationBar {
			bottomNavItems.forEach { item ->
				NavigationBarItem(
					selected = currentRoute == item.route,
					onClick = {
						if (currentRoute != item.route) {
							navController.navigateToBottomBarRoute(item.route)
						}
					},
					icon = {
						Icon(
							painter = painterResource(id = item.icon),
							contentDescription = item.label
						)
					},
					label = { Text(item.label) },
					alwaysShowLabel = true,
					colors = NavigationBarItemDefaults.colors(
						selectedIconColor = GreenMIB,
						selectedTextColor = GreenMIB,
						unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
						unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
						indicatorColor = Color.Transparent
					)
				)
			}
		}
	}
}
