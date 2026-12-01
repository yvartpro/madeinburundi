package bi.mib.madeinburundi.ui.app.sections

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProductSection(
	title: String,
	modifier: Modifier = Modifier,
	content: @Composable () -> Unit
) {
	Column(modifier = modifier) {
		Text(
			text = title,
			fontWeight = FontWeight.Bold,
			fontSize = 14.sp,
			modifier = Modifier.padding(8.dp)
		)
		content()
		Spacer(Modifier.height(16.dp))
	}
}
