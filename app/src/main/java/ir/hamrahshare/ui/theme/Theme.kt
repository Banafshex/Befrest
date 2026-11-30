package ir.hamrahshare.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object BefrestColors {
    val Background = Color(0xFF0A1220)
    val BackgroundMid = Color(0xFF0E1B2E)
    val Surface = Color(0xFF14213A)
    val SurfaceHigh = Color(0xFF1C2F52)
    val Primary = Color(0xFF2DD4BF)
    val PrimaryDim = Color(0xFF1A8F82)
    val Accent = Color(0xFFFBBF24)
    val Danger = Color(0xFFF87171)
    val TextMain = Color(0xFFF1F5F9)
    val TextDim = Color(0xFF9DB2CC)
    val Stroke = Color(0xFF27405F)
}

@Composable
fun BefrestTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BefrestColors.Primary,
            onPrimary = Color(0xFF04211D),
            background = BefrestColors.Background,
            onBackground = BefrestColors.TextMain,
            surface = BefrestColors.Surface,
            onSurface = BefrestColors.TextMain,
            error = BefrestColors.Danger
        ),
        content = content
    )
}
