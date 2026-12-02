package bi.mib.madeinburundi.ui.app.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import bi.mib.madeinburundi.ui.theme.MibShape
import bi.mib.madeinburundi.ui.theme.MibSpace

@Composable
fun rememberShimmerBrush(): Brush {
	val transition = rememberInfiniteTransition(label = "ShimmerTransition")
	val translateAnim = transition.animateFloat(
		initialValue = 0f,
		targetValue = 1000f,
		animationSpec = infiniteRepeatable(
			animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
		),
		label = "ShimmerAnimation"
	)

	val shimmerColors = listOf(
		MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
		MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
		MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
	)

	return Brush.linearGradient(
		colors = shimmerColors,
		start = Offset.Zero,
		end = Offset(x = translateAnim.value, y = translateAnim.value)
	)
}

@Composable
fun ProductCardSkeleton(modifier: Modifier = Modifier) {
	val brush = rememberShimmerBrush()
	Card(
		modifier = modifier.fillMaxWidth(),
		shape = MibShape.card,
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
		elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
	) {
		Column(modifier = Modifier.padding(MibSpace.sm)) {
			Spacer(
				modifier = Modifier
					.fillMaxWidth()
					.aspectRatio(1f)
					.clip(MibShape.image)
					.background(brush)
			)
			Spacer(Modifier.height(MibSpace.sm))
			Spacer(
				modifier = Modifier
					.fillMaxWidth(0.85f)
					.height(14.dp)
					.clip(RoundedCornerShape(6.dp))
					.background(brush)
			)
			Spacer(Modifier.height(8.dp))
			Spacer(
				modifier = Modifier
					.fillMaxWidth(0.45f)
					.height(13.dp)
					.clip(RoundedCornerShape(6.dp))
					.background(brush)
			)
		}
	}
}

@Composable
fun ProductListSkeleton(modifier: Modifier = Modifier) {
	Column(
		modifier = modifier
			.fillMaxWidth()
			.padding(horizontal = MibSpace.lg),
		verticalArrangement = Arrangement.spacedBy(MibSpace.md)
	) {
		repeat(2) {
			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(MibSpace.md)
			) {
				ProductCardSkeleton(modifier = Modifier.weight(1f))
				ProductCardSkeleton(modifier = Modifier.weight(1f))
			}
		}
	}
}

@Composable
fun ProductDetailSkeleton(modifier: Modifier = Modifier) {
	val brush = rememberShimmerBrush()
	Column(
		modifier = modifier
			.fillMaxWidth()
			.padding(MibSpace.lg),
		verticalArrangement = Arrangement.spacedBy(MibSpace.md)
	) {
		Box(
			modifier = Modifier
				.fillMaxWidth()
				.height(300.dp)
				.clip(MibShape.cardLarge)
				.background(brush)
		)
		Spacer(
			modifier = Modifier
				.fillMaxWidth(0.3f)
				.height(14.dp)
				.clip(RoundedCornerShape(6.dp))
				.background(brush)
		)
		Spacer(
			modifier = Modifier
				.fillMaxWidth(0.8f)
				.height(24.dp)
				.clip(RoundedCornerShape(6.dp))
				.background(brush)
		)
		Spacer(
			modifier = Modifier
				.fillMaxWidth(0.4f)
				.height(20.dp)
				.clip(RoundedCornerShape(6.dp))
				.background(brush)
		)
		Spacer(
			modifier = Modifier
				.fillMaxWidth()
				.height(96.dp)
				.clip(MibShape.card)
				.background(brush)
		)
	}
}

@Composable
fun SearchItemSkeleton(modifier: Modifier = Modifier) {
	val brush = rememberShimmerBrush()
	Row(
		modifier = modifier
			.fillMaxWidth()
			.padding(vertical = 6.dp),
		verticalAlignment = Alignment.CenterVertically
	) {
		Spacer(
			modifier = Modifier
				.size(64.dp)
				.clip(MibShape.image)
				.background(brush)
		)
		Spacer(modifier = Modifier.width(MibSpace.md))
		Column(modifier = Modifier.weight(1f)) {
			Spacer(
				modifier = Modifier
					.fillMaxWidth(0.7f)
					.height(16.dp)
					.clip(RoundedCornerShape(6.dp))
					.background(brush)
			)
			Spacer(Modifier.height(8.dp))
			Spacer(
				modifier = Modifier
					.fillMaxWidth(0.4f)
					.height(14.dp)
					.clip(RoundedCornerShape(6.dp))
					.background(brush)
			)
		}
	}
}

@Composable
fun SearchListSkeleton(modifier: Modifier = Modifier) {
	Column(modifier = modifier.fillMaxWidth().padding(horizontal = MibSpace.lg)) {
		repeat(5) {
			SearchItemSkeleton()
		}
	}
}

@Composable
fun CompanyItemSkeleton(modifier: Modifier = Modifier) {
	val brush = rememberShimmerBrush()
	Card(
		modifier = modifier.fillMaxWidth(),
		shape = MibShape.card,
		elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
	) {
		Row(
			modifier = Modifier.padding(MibSpace.md).fillMaxWidth(),
			verticalAlignment = Alignment.CenterVertically
		) {
			Spacer(
				modifier = Modifier
					.size(58.dp)
					.clip(CircleShape)
					.background(brush)
			)
			Spacer(modifier = Modifier.width(MibSpace.md))
			Column(modifier = Modifier.weight(1f)) {
				Spacer(
					modifier = Modifier
						.fillMaxWidth(0.6f)
						.height(18.dp)
						.clip(RoundedCornerShape(6.dp))
						.background(brush)
				)
				Spacer(Modifier.height(8.dp))
				Spacer(
					modifier = Modifier
						.fillMaxWidth(0.9f)
						.height(14.dp)
						.clip(RoundedCornerShape(6.dp))
						.background(brush)
				)
			}
		}
	}
}

@Composable
fun CompanyListSkeleton(modifier: Modifier = Modifier) {
	Column(
		modifier = modifier
			.fillMaxWidth()
			.padding(horizontal = MibSpace.lg),
		verticalArrangement = Arrangement.spacedBy(MibSpace.md)
	) {
		repeat(4) {
			CompanyItemSkeleton()
		}
	}
}
