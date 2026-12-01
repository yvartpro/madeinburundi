package bi.mib.madeinburundi.ui.app.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import bi.mib.madeinburundi.data.Category

@Composable
fun CategoryRow(
	categories: List<Category>,
	selectedCategoryId: Int?,
	onCategorySelected: (Int?) -> Unit
) {
	LazyRow(
		horizontalArrangement = Arrangement.spacedBy(12.dp),
		contentPadding = PaddingValues(vertical = 8.dp)
	) {
		item {
			CategoryItem(
				categoryName = "Tous",
				isActive = selectedCategoryId == null,
				onClick = { onCategorySelected(null) }
			)
		}
		items(categories, key = { it.id }) { category ->
			CategoryItem(
				categoryName = category.name,
				isActive = selectedCategoryId == category.id,
				onClick = { onCategorySelected(category.id) },
				modifier = Modifier
			)
		}
	}
}
