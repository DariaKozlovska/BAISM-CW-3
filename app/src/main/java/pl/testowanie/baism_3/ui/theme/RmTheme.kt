package pl.testowanie.baism_3.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PortalGreen = Color(0xFF97CE4C)
val DeadRed = Color(0xFFFF6B6B)
val UnknownGray = Color(0xFF9AA7B5)

private val RmColors = darkColorScheme(
    primary = PortalGreen,
    onPrimary = Color(0xFF10210A),
    secondary = Color(0xFF44C9E8),
    background = Color(0xFF0E1218),
    onBackground = Color(0xFFE8EDF2),
    surface = Color(0xFF171C24),
    onSurface = Color(0xFFE8EDF2),
    surfaceVariant = Color(0xFF212833),
    onSurfaceVariant = Color(0xFF9AA7B5),
    error = DeadRed
)

@Composable
fun RmTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = RmColors, content = content)
}

fun statusColor(status: String): Color = when (status) {
    "Alive" -> PortalGreen
    "Dead" -> DeadRed
    else -> UnknownGray
}
