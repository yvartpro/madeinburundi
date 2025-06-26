package com.example.madeinburundi.ui.app.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.madeinburundi.ui.app.sections.CategoryRow
import com.example.madeinburundi.ui.app.sections.ProductImageRow
import com.example.madeinburundi.ui.app.sections.ProductSection
import com.example.madeinburundi.ui.app.sections.Recommended
import com.example.madeinburundi.ui.app.sections.Product
import com.example.madeinburundi.ui.app.sections.ProductList
import com.example.madeinburundi.data.CartItem
import com.example.madeinburundi.R


val products = listOf(
	Product("prod_1","Farine d'arachides", "Sopatram","Food", 22.00, R.drawable.ibiyoba),
	Product("prod_2", "The noir", "OTB", "Beverage",10.00, R.drawable.the),
	Product("prod_3", "Savon Muganga", "Savonor","Soap",4.00, R.drawable.muganga),
	Product("prod_4", "Start gold", "Savonor","Soap" ,3.00, R.drawable.star_gold),
	Product("prod_5", "Start black", "Savonor","Soap" ,3.00, R.drawable.star_gold),
	Product("prod_6", "Kandi", "Kandi", "Beverage", 9.00, R.drawable.kandi),
	Product("prod_7", "Farine compose", "Sogwatom", "Food",5.00, R.drawable.ubuyi),
	Product("prod_8", "Savon Star black", "Savonor","Soap" , 10.00, R.drawable.star_black),
	Product("prod_9", "Aquavie soda", "Brarudi", "Beverage", 1.50, R.drawable.aquavie),
	Product("prod_10", "Kinju grand lot", "Kinju", "Beverage",15.00, R.drawable.kinju_lot),
	Product("prod_11", "Farine de ble", "SOPATRAM", "Food",10.00, R.drawable.ingano),
)

@Composable
fun HomeScreen(onAddToCart: (product: Product) -> Unit, cartItems: MutableList<CartItem>, navController: NavHostController) {
	Column(
		modifier = Modifier
			.fillMaxSize()
			.verticalScroll(rememberScrollState())
			.padding(vertical = 8.dp)
	) {
		ProductSection(title = "Catégories") {
			CategoryRow()
		}
		ProductSection(title = "Les plus récents") {
			ProductImageRow()
		}
		ProductSection(title = "Recommendés") {
			Recommended(products = products)
		}
		ProductSection(title = "Produits") {
			ProductList(products = products, onAddToCart, cartItems, navController)
		}
	}
}
