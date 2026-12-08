package ro.sensoriulian.expirari.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

object AppColors {
    val Bg = Color(0xFF070B14)
    val Surface = Color(0xFF0D1321)
    val SurfaceHigh = Color(0xFF151C2E)
    val SurfaceHighest = Color(0xFF1C2438)
    val Cyan = Color(0xFF22D3EE)
    val OnCyan = Color(0xFF00252D)
    val Red = Color(0xFFEF4444)
    val Amber = Color(0xFFF59E0B)
    val Green = Color(0xFF10B981)
    val Text = Color(0xFFE6EAF2)
    val TextDim = Color(0xFF8B95A8)
    val Outline = Color(0xFF2A3447)
    val NavBg = Color(0xFF0E1422)
    val BgTop = Color(0xFF172033)
    val BgBottom = Color(0xFF0A0E17)
}

private val scheme = darkColorScheme(
    primary = AppColors.Cyan,
    onPrimary = AppColors.OnCyan,
    primaryContainer = Color(0xFF0E3B47),
    onPrimaryContainer = AppColors.Cyan,
    secondary = Color(0xFF38BDF8),
    onSecondary = AppColors.OnCyan,
    secondaryContainer = Color(0xFF12304A),
    onSecondaryContainer = Color(0xFFBAE6FD),
    background = AppColors.Bg,
    onBackground = AppColors.Text,
    surface = AppColors.Surface,
    onSurface = AppColors.Text,
    surfaceVariant = AppColors.SurfaceHigh,
    onSurfaceVariant = AppColors.TextDim,
    surfaceContainerLowest = AppColors.Bg,
    surfaceContainerLow = AppColors.Surface,
    surfaceContainer = AppColors.Surface,
    surfaceContainerHigh = AppColors.SurfaceHigh,
    surfaceContainerHighest = AppColors.SurfaceHighest,
    error = AppColors.Red,
    outline = AppColors.Outline,
    outlineVariant = AppColors.Outline
)

@Composable
fun ExpirariTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = Typography()) {
        // Fundalul e gradient (transparent pentru Scaffold), așa că textul implicit trebuie să fie deschis.
        CompositionLocalProvider(LocalContentColor provides AppColors.Text, content = content)
    }
}
