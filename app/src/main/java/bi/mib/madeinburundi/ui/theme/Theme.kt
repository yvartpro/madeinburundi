package bi.mib.madeinburundi.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
	primary = GreenMIB,
	onPrimary = AppSurface,
	primaryContainer = GreenMIBSoft,
	onPrimaryContainer = GreenMIBDark,
	secondary = GreenMIBDark,
	onSecondary = AppSurface,
	tertiary = Pink40,
	background = AppBackground,
	onBackground = AppText,
	surface = AppSurface,
	onSurface = AppText,
	surfaceVariant = GreenMIBSoft,
	onSurfaceVariant = AppMuted,
	outline = AppBorder,
	outlineVariant = AppBorder.copy(alpha = 0.7f),
	error = Color(0xFFBA1A1A)
)

@Composable
fun MadeInBurundiTheme(
	// Brand colors are fixed; system wallpaper colors must not replace the green theme.
	dynamicColor: Boolean = false,
	content: @Composable () -> Unit
) {
	MaterialTheme(
		colorScheme = LightColorScheme,
		typography = Typography,
		content = content
	)
}
