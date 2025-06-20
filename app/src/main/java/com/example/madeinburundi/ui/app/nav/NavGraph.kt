package com.example.madeinburundi.ui.app.nav

import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons // Make sure this is present
import androidx.compose.material.icons.filled.ShoppingCart // For CartBadge
import androidx.compose.material.icons.automirrored.filled.ArrowBack // For TopAppBar
import androidx.compose.material.icons.filled.Search // For TopAppBar
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox // For CartBadge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar // For BottomBar
import androidx.compose.material3.NavigationBarItem // For BottomBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination // For NavGraph.findStartDestination()
import androidx.navigation.NavGraph // For NavGraph.findStartDestination()
import androidx.navigation.NavHostController // For AppNavigationHost, BottomBar
import androidx.navigation.compose.NavHost // For AppNavigationHost
import androidx.navigation.compose.composable // For AppNavigationHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.setValue // <--- Add this
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.platform.LocalContext
import com.example.madeinburundi.ui.app.sections.Product // Already imported by you (as com.example.madeinburundi.ui.app.sections.Product)
import com.example.madeinburundi.R // For R.drawable.logo etc.
import com.example.madeinburundi.ui.app.components.PageStructure
import com.example.madeinburundi.ui.app.screens.AuthScreen
import com.example.madeinburundi.data.CartItem
import com.example.madeinburundi.data.CartStorage
import com.example.madeinburundi.ui.app.screens.CartScreen
import com.example.madeinburundi.ui.app.screens.CartScreenBottomBar
import com.example.madeinburundi.ui.app.screens.CheckoutSummaryDialog
import com.example.madeinburundi.ui.app.screens.CompanyScreen
import com.example.madeinburundi.ui.app.screens.HomeScreen
import com.example.madeinburundi.ui.app.screens.ProfileScreen
import com.example.madeinburundi.ui.app.screens.defaultCustomer
import com.example.madeinburundi.ui.theme.GreenMIB // Your theme color


object NavDestinations {
	const val AUTH = "auth"
	const val HOME = "home"
	const val CART = "cart"
	const val COMPANIES = "companies"
	const val PROFILE = "profile"
	const val SEARCH = "search"
	const val PRODUCT = "product/{productId}"
	const val CATEGORY = "category"
}

data class BottomNavItem(val label: String, @DrawableRes val icon: Int, val route: String)

val bottomNavItems = listOf(
	BottomNavItem("Home", R.drawable.home, NavDestinations.HOME),
	BottomNavItem("Companies", R.drawable.business, NavDestinations.COMPANIES),
	BottomNavItem("Cart", R.drawable.shopping_cart, NavDestinations.CART),
	BottomNavItem("Profile", R.drawable.person, NavDestinations.PROFILE)
)

// --- Navigation Helper Functions (Define if not already present) ---
fun NavHostController.navigateToBottomBarRoute(route: String) {
	navigate(route) {
		popUpTo(graph.findStartDestination().id) {
			saveState = true
		}
		launchSingleTop = true
		restoreState = true
	}
}

fun NavGraph.findStartDestination(): NavDestination {
	var startDestination: NavDestination = this
	while (startDestination is NavGraph) {
		startDestination = (startDestination).findNode((startDestination).startDestinationId)!!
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
	val loadedCartItems = remember { CartStorage.loadCart(context) }
	val cartState: SnapshotStateList<CartItem> = remember { mutableStateListOf<CartItem>().also { it.addAll(loadedCartItems)} }
	val onProductAddedToCart: (Product) -> Unit = { product ->
		val existingItemIndex = cartState.indexOfFirst { it.product.id == product.id }
		if (existingItemIndex != -1) {
			val currentItem = cartState[existingItemIndex]
			cartState[existingItemIndex] = currentItem.copy(quantity = currentItem.quantity + 1)
			// Toast.makeText(context, "${product.name} quantity increased.", Toast.LENGTH_SHORT).show()
		} else {
			// Create a unique ID for the CartItem, e.g., using product ID and timestamp or UUID
			val newCartItemId = "${product.id}_${System.currentTimeMillis()}"
			cartState.add(CartItem(id = newCartItemId, prodId = product.id, product = product, quantity = 1))
			// Toast.makeText(context, "${product.name} added to cart.", Toast.LENGTH_SHORT).show()
		}
		// Save after any modification
		try {
			val success = CartStorage.saveCart(context, cartState.toList())
			if (success) {
				Log.d("CartStorage", "Cart saved successfully. Items: ${cartState.size}")
				Toast.makeText(context, "Cart updated.", Toast.LENGTH_SHORT).show() // More generic message
			} else {
				Toast.makeText(context, "Error saving cart.", Toast.LENGTH_SHORT).show()
			}
		} catch (e: Exception) {
			e.printStackTrace()
			Toast.makeText(context, "Exception while saving cart.", Toast.LENGTH_SHORT).show()
		}
	}
	val cartItems = remember { mutableStateListOf<CartItem>() }
	LaunchedEffect(cartItems) {
		cartItems.clear()
		cartItems.addAll(CartStorage.loadCart(context))
	}
	//val cartItemsState = remember { mutableStateListOf<CartItem>() }
	var showCheckoutDialog by rememberSaveable { mutableStateOf(false) }
	var checkoutSummaryMessage by rememberSaveable { mutableStateOf("") }
	var isCheckingOut by rememberSaveable { mutableStateOf(false) }
	
	//val grandTotal = cartItemsState.sumOf { it.product.price * it.quantity }
	val grandTotal = remember(cartState) { cartState.sumOf { it.product.price * it.quantity } }
	
	val handleIncreaseQuantity: (String) -> Unit = { productId ->
		val index = cartItems.indexOfFirst { it.product.id == productId }
		if (index != -1) {
			val currentItem = cartItems[index]
			cartItems[index] = currentItem.copy(quantity = currentItem.quantity + 1)
			CartStorage.saveCart(context, cartItems)
		}
	}
	
	val handleDecreaseQuantity: (String) -> Unit = { productId ->
		val index = cartItems.indexOfFirst { it.product.id == productId }
		if (index != -1) {
			val currentItem = cartItems[index]
			if (currentItem.quantity > 1) {
				cartItems[index] = currentItem.copy(quantity = currentItem.quantity - 1)
				CartStorage.saveCart(context, cartItems)
			} else {
				cartItems.removeAt(index)
				CartStorage.saveCart(context, cartItems)
			}
		}
	}
	
	val handleRemoveItem: (String) -> Unit = { productId ->
		cartItems.removeIf { it.product.id == productId }
	}
	
	val handleClearCart: () -> Unit = {
		cartItems.clear()
	}
	
	val handleCheckout: () -> Unit = {
		isCheckingOut = true
		//val customerId = defaultCustomer.id // Example
		val summaryLines = mutableListOf<String>()
		summaryLines.add("Order Confirmation")
		summaryLines.add("====================")
		summaryLines.add("--------------------")
		cartItems.forEach { item ->
			summaryLines.add("Product: ${item.product.name}")
			summaryLines.add(
				"  Qty: ${item.quantity} x ${"%,.0f".format(item.product.price)} Units = ${"%,.0f".format(item.product.price * item.quantity)} FBU"
			)
		}
		summaryLines.add("--------------------")
		summaryLines.add("Grand Total Paid: ${"%,.0f".format(grandTotal)} Units")
		checkoutSummaryMessage = summaryLines.joinToString("\n")
		showCheckoutDialog = true
		isCheckingOut = false
	}
	
	/*val onProductAddedToCart: (Product) -> Unit = { product ->
		val existingItem = cartItemsState.find { it.product.id == product.id }
		if (existingItem != null) {
			handleIncreaseQuantity(existingItem.product.id)
		} else {
			cartItemsState.add(CartItem(product.id, product.id.hashCode(), product, 1))
		}
	}*/
	
	val generalScrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
	val cartScreenScrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

	Scaffold(
		modifier = Modifier.nestedScroll(
			 //if (currentRoute == NavDestinations.CART) cartScreenScrollBehavior.nestedScrollConnection else
				//generalScrollBehavior.nestedScrollConnection
			cartScreenScrollBehavior.nestedScrollConnection
		),
		topBar = {
			val isCartScreen = currentRoute == NavDestinations.CART
			val showBackArrow = currentRoute != NavDestinations.AUTH &&
							currentRoute != null &&
							currentRoute != NavDestinations.HOME
			//!bottomNavItems.any { it.route == currentRoute } &&
			
			TopAppBar(
				title = {
					when (currentRoute) {
						"cart" -> Text("Votre pannier")
						"search" -> Text("Recherche")
						"category" -> Text("Categories")
						"product" -> Text("Produit")
						else -> Image(painter = painterResource(id = R.drawable.logo), contentDescription = "Logo")
					}
				},
				scrollBehavior = generalScrollBehavior,
				navigationIcon = {
					if (showBackArrow) {
						IconButton(onClick = { navController.popBackStack() }) {
							Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
						}
					}
				},
				actions = {
					if (!isCartScreen) {
						IconButton(onClick = { navController.navigate(NavDestinations.SEARCH) }) {
							Icon(Icons.Filled.Search, contentDescription = "Search")
						}
					}
					CartBadge(
						itemCount = cartItems.sumOf { it.quantity },
						onCartClick = {
							if (currentRoute != NavDestinations.CART) {
								navController.navigate(NavDestinations.CART)
							}
						},
						modifier = modifier.padding(end = 8.dp)
					)
				},
				colors = TopAppBarDefaults.topAppBarColors(
					containerColor = if (isCartScreen) GreenMIB else MaterialTheme.colorScheme.surface,
					titleContentColor = if (isCartScreen) Color.White else MaterialTheme.colorScheme.onSurface,
					navigationIconContentColor = if (isCartScreen) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
					actionIconContentColor = if (isCartScreen) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
				)
			)
		},
		bottomBar = {
			if (currentRoute == NavDestinations.CART) {
				if (cartItems.isNotEmpty()) {
					CartScreenBottomBar(
						totalAmount = grandTotal,
						onCheckoutClick = handleCheckout,
						isLoading = isCheckingOut
					)
				}
			} else if (bottomNavItems.any { it.route == currentRoute }) {
				BottomBar(navController)
			}
		}
	) { innerPadding -> // This is the padding from the EcommerceApp's Scaffold
		AppNavigationHost(
			navController = navController,
			modifier = Modifier.padding(innerPadding), // Pass the padding to NavHost
			cartItems = cartItems,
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
				handleClearCart() // Clear cart after confirming checkout
				showCheckoutDialog = false // Dismiss the dialog
				navController.navigate(NavDestinations.HOME) {
					popUpTo(NavDestinations.CART) { inclusive = true }
					launchSingleTop = true
				}
			}
		)
	}
}

// --- AppNavigationHost ---
@RequiresApi(Build.VERSION_CODES.N)
@Composable
fun AppNavigationHost(
	navController: NavHostController,
	modifier: Modifier = Modifier,
	cartItems: List<CartItem>,
	onIncreaseQuantity: (productId: String) -> Unit,
	onDecreaseQuantity: (productId: String) -> Unit,
	onRemoveItem: (productId: String) -> Unit,
	onProductAddedToCart: (product: Product) -> Unit,
	
) {
	NavHost(
		navController = navController,
		startDestination = NavDestinations.HOME,
		modifier = modifier
	) {
		composable(NavDestinations.HOME) {
			HomeScreen(
				onAddToCart = onProductAddedToCart,
				cartItems = cartItems.toMutableList(),
				navController = navController
			)
		}
		composable(NavDestinations.COMPANIES) {
			CompanyScreen(
				onCompanySelected = {  }
				// navController = navController
			)
		}
		composable(NavDestinations.CART) {
			PageStructure{
				CartScreen(
					cartItems = cartItems,
					onIncreaseQuantity = onIncreaseQuantity,
					onDecreaseQuantity = onDecreaseQuantity,
					onRemoveItem = onRemoveItem
				)
			}
		}
		composable(NavDestinations.PROFILE) {
			ProfileScreen(
				customer = defaultCustomer, // Ensure defaultCustomer is accessible and correctly typed
				onUpdateProfile = { navController.popBackStack() },
				onLogout = {
					navController.navigate(NavDestinations.AUTH) {
						popUpTo(navController.graph.findStartDestination().id) {
							inclusive = true
						}
						launchSingleTop = true
					}
				},
				onLoginNeeded = {
					navController.navigate(NavDestinations.AUTH) {
						launchSingleTop = true
					}
				}
				// navController = navController
			)
		}
		composable(NavDestinations.AUTH) {
			AuthScreen(modifier = Modifier, onLogin = {})
		}
		composable(NavDestinations.SEARCH) {
			PageStructure {
				Column(modifier = Modifier
					.fillMaxSize()
					.padding(16.dp)) { // Example content
					Text("This is the Search Page Content area.")
					com.example.madeinburundi.data.CartScreen()
					// Add TextField for search input, list for results etc.
				}
			}
		}
		composable(NavDestinations.CATEGORY) {
			// Potentially: NavDestinations.CATEGORY + "/{categoryId}"
			// val categoryId = it.arguments?.getString("categoryId")
			PageStructure {
				Column(modifier = Modifier
					.fillMaxSize()
					.padding(16.dp)) {
					Text("Category Page Content")
					// Fetch and display products for categoryId
				}
			}
		}
		composable(NavDestinations.PRODUCT) { backStackEntry ->
			// Example: Assuming you'll pass a productId as an argument
			// To define this, your route in NavDestinations would be "product/{productId}"
			// and when navigating: navController.navigate("${NavDestinations.PRODUCT}/your_actual_id")
			val productId = backStackEntry.arguments?.getString("productId") ?: "N/A"
			
			PageStructure {
				// Content for the Product Details page
				Column(
					modifier = Modifier
						.fillMaxSize()
						.padding(16.dp) // Example padding for the content itself
				) {
					Text("Product Details Page", style = MaterialTheme.typography.headlineSmall)
					Text("Displaying details for Product ID: $productId")
					// Here you would typically:
					// 1. Use the productId to fetch product details (e.g., from a ViewModel).
					// 2. Display product image, name, description, price, etc.
					// 3. Add an "Add to Cart" button which calls `onProductAddedToCart`.
					// Example:
					// Spacer(modifier = Modifier.height(16.dp))
					// Button(onClick = {
					//    // You'd need to fetch the actual Product object based on productId
					//    // For this example, let's assume a dummy product for structure
					//    val dummyProduct = Product(id = productId, name = "Sample Product", price = 1000.0, imageUrl = "")
					//    onProductAddedToCart(dummyProduct)
					// }) {
					//    Text("Add to Cart")
					// }
				}
			}
		}
	}
}

// --- CartBadge Composable ---
@Composable
fun CartBadge(
	itemCount: Int,
	onCartClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	BadgedBox(
		badge = {
			if (itemCount > 0) {
				Badge { Text(text = itemCount.toString()) }
			}
		},
		modifier = modifier
	) {
		IconButton(onClick = onCartClick) {
			Icon(
				Icons.Filled.ShoppingCart,
				contentDescription = "Shopping Cart"
			)
		}
	}
}

// --- BottomBar Composable ---
@Composable
fun BottomBar(navController: NavHostController) {
	val navBackStackEntry by navController.currentBackStackEntryAsState()
	val currentRoute = navBackStackEntry?.destination?.route
	
	val noBottomBarRoutes = listOf(
		NavDestinations.AUTH,
		NavDestinations.CART,      // Cart now uses PageStructure, its checkout button scrolls
		NavDestinations.SEARCH,    // Uses PageStructure
		NavDestinations.CATEGORY,  // Uses PageStructure
		NavDestinations.PRODUCT
	)
	if (currentRoute in noBottomBarRoutes) {
		return
	}
	
	if (bottomNavItems.any { it.route == currentRoute}) {
		NavigationBar {
			bottomNavItems.forEach { item ->
				NavigationBarItem(
					selected = currentRoute == item.route,
					onClick = {
						if (currentRoute != item.route) {
							navController.navigateToBottomBarRoute(item.route)
						}
					},
					icon = { Icon(painter = painterResource(item.icon), contentDescription = item.label) },
					label = { Text(item.label) }
				)
			}
		}
	}
}
