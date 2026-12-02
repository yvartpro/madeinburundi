package bi.mib.madeinburundi.ui.app.sections

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import bi.mib.madeinburundi.ui.theme.MibSpace

@Composable
fun ProductSection(
	title: String,
	modifier: Modifier = Modifier,
	actionLabel: String? = null,
	onActionClick: (() -> Unit)? = null,
	content: @Composable () -> Unit
) {
	Column(modifier = modifier.fillMaxWidth()) {
		Row(
			modifier = Modifier
				.fillMaxWidth()
				.padding(start = MibSpace.lg, end = MibSpace.lg, top = MibSpace.md, bottom = MibSpace.sm),
			verticalAlignment = Alignment.CenterVertically
		) {
			Text(
				text = title,
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.Bold,
				color = MaterialTheme.colorScheme.onBackground
			)
			Spacer(Modifier.weight(1f))
			if (actionLabel != null && onActionClick != null) {
				Text(
					text = actionLabel,
					style = MaterialTheme.typography.labelLarge,
					fontWeight = FontWeight.SemiBold,
					color = MaterialTheme.colorScheme.primary,
					modifier = Modifier
						.clickable(onClick = onActionClick)
						.padding(vertical = 4.dp)
				)
			}
		}
		content()
		Spacer(Modifier.height(MibSpace.md))
	}
}
