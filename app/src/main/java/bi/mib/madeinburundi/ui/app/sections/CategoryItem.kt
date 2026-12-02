package bi.mib.madeinburundi.ui.app.sections

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bi.mib.madeinburundi.ui.theme.MibShape

@Composable
fun CategoryItem(
	categoryName: String,
	isActive: Boolean,
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	val backgroundColor =
		if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
	val textColor =
		if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

	Surface(
		modifier = modifier
			.clip(MibShape.pill)
			.clickable(onClick = onClick),
		shape = RoundedCornerShape(50),
		color = backgroundColor,
		contentColor = textColor,
		border = if (isActive) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
	) {
		Text(
			text = categoryName,
			modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
			fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
			style = MaterialTheme.typography.labelLarge,
			color = textColor,
			maxLines = 1
		)
	}
}
