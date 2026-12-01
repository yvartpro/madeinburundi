package bi.mib.madeinburundi.ui.app.sections

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bi.mib.madeinburundi.ui.theme.GreenMIB

@Composable
fun CategoryItem(
	categoryName: String,
	isActive: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	val backgroundColor = if (isActive) GreenMIB else MaterialTheme.colorScheme.surfaceVariant
	val textColor = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

	Box(
		modifier = modifier
			.clip(RoundedCornerShape(50))
			.background(backgroundColor)
			.clickable(onClick = onClick)
			.padding(horizontal = 16.dp, vertical = 8.dp)
	) {
		Text(
			text = categoryName,
			fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
			style = MaterialTheme.typography.bodyMedium,
			color = textColor,
			fontSize = 14.sp
		)
	}
}



