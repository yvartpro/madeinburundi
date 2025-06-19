package com.example.madeinburundi.ui.app.components
//
//
//import androidx.compose.foundation.Image
//import androidx.compose.foundation.border
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.CircleShape
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.*
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.clip
//import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.layout.ContentScale
//import androidx.compose.ui.res.painterResource
//import androidx.compose.ui.unit.dp
//import com.example.madeinburundi.data.model.CartItem
//import com.example.madeinburundi.R
//
//@Composable
//fun CartListItem(
//	cartItem: CartItem,
//	onIncrease: () -> Unit,
//	onDecrease: () -> Unit,
//	onRemove: () -> Unit
//) {
//	Card {
//		Row(modifier = Modifier.padding(12.dp)) {
//			Image(
//				painter = painterResource(cartItem.product.imageRes),
//				contentDescription = null,
//				modifier = Modifier
//					.size(80.dp)
//					.clip(RoundedCornerShape(8.dp))
//					.border(1.dp, Color.LightGray, RoundedCornerShape(8.dp)),
//				contentScale = ContentScale.Crop
//			)
//			Spacer(Modifier.width(16.dp))
//			Column(Modifier.weight(1f)) {
//				Text(cartItem.product.name, style = MaterialTheme.typography.titleMedium)
//				Text("${cartItem.product.price} FBU", color = MaterialTheme.colorScheme.primary)
//
//				Row(verticalAlignment = Alignment.CenterVertically) {
//					OutlinedButton(onClick = onDecrease, modifier = Modifier.size(30.dp)) {
//						Text("-")
//					}
//					Text("${cartItem.quantity}", modifier = Modifier.padding(horizontal = 8.dp))
//					OutlinedButton(onClick = onIncrease, modifier = Modifier.size(30.dp)) {
//						Text("+")
//					}
//				}
//			}
//			IconButton(onClick = onRemove) {
//				Icon(painter = painterResource(R.drawable.remove), contentDescription = null, tint = MaterialTheme.colorScheme.error)
//			}
//		}
//	}
//}
