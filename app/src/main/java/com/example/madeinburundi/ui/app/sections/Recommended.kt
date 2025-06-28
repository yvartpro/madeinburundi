package com.example.madeinburundi.ui.app.sections

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.madeinburundi.data.ProductRepo
import com.example.madeinburundi.R


@Composable
fun Recommended(products: List<Product>) {
    var products by remember { mutableStateOf<List<com.example.madeinburundi.data.Product>>(emptyList()) }
    suspend fun getProducts() {
        products = ProductRepo.getProducts()
    }
    LaunchedEffect(Unit) {
        getProducts()
    }
    val columns = products.chunked(2)

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentPadding = PaddingValues(horizontal = 0.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(columns) { columnProducts ->
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                columnProducts.forEach { product ->
                    ProductItem(product)
                }
            }
        }
    }
}

@Composable
fun ProductItem(product: com.example.madeinburundi.data.Product) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Transparent)
            .padding(horizontal = 16.dp)
            .width(180.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.shopping_cart),
            contentDescription = product.name,
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = product.name, fontSize = 12.sp)
            Text(text = "${product.price} Units", fontSize = 12.sp,  color = Color.Gray)
            Text(text = product.company.companyName, fontSize = 12.sp, color = Color.DarkGray)
        }
    }
}
